package gametrack.back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gametrack.back.config.Mensagens;
import gametrack.back.model.Categoria;
import gametrack.back.model.CategoriaDTO;
import gametrack.back.model.NovaCategoriaDTO;
import gametrack.back.repositories.CategoriaRepositoryFalso;
import gametrack.back.repositories.RegistroDuplicadoException;
import gametrack.back.seguranca.AutenticacaoException;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * Testes unitários das regras das categorias personalizadas.
 *
 * @see RF011
 */
class CategoriaServiceTest {

    private static final int DONO = 7;
    private static final int OUTRO_USUARIO = 8;

    private final CategoriaRepositoryFalso categorias = new CategoriaRepositoryFalso();
    private final CategoriaService service = new CategoriaService(categorias);

    @Test
    void deveCriarACategoriaSemEspacosNasPontas() {
        service.criar(DONO, new NovaCategoriaDTO("  Jogos difíceis  "));

        assertEquals(List.of(new Categoria(1, DONO, "Jogos difíceis")),
                categorias.categorias());
    }

    @Test
    void deveListarSoAsCategoriasDoUsuarioEmOrdemAlfabetica() {
        service.criar(DONO, new NovaCategoriaDTO("Zerar em 2027"));
        service.criar(OUTRO_USUARIO, new NovaCategoriaDTO("Coop"));
        service.criar(DONO, new NovaCategoriaDTO("com amigos"));

        assertEquals(List.of(new CategoriaDTO(3, "com amigos"),
                new CategoriaDTO(1, "Zerar em 2027")), service.listar(DONO));
    }

    @Test
    void deveExigirNomeValido() {
        conferirRecusa(() -> service.criar(DONO, null), Mensagens.CATEGORIA_SEM_NOME);
        conferirRecusa(() -> service.criar(DONO, new NovaCategoriaDTO(null)),
                Mensagens.CATEGORIA_SEM_NOME);
        conferirRecusa(() -> service.criar(DONO, new NovaCategoriaDTO("   ")),
                Mensagens.CATEGORIA_SEM_NOME);
        conferirRecusa(() -> service.criar(DONO, new NovaCategoriaDTO("x".repeat(41))),
                Mensagens.CATEGORIA_NOME_LONGO);
        service.criar(DONO, new NovaCategoriaDTO("x".repeat(40)));
        assertEquals(1, categorias.categorias().size());
    }

    @Test
    void deveRecusarNomeRepetidoSoParaOMesmoUsuario() {
        service.criar(DONO, new NovaCategoriaDTO("Coop"));

        conferirRecusa(() -> service.criar(DONO, new NovaCategoriaDTO(" COOP ")),
                Mensagens.CATEGORIA_DUPLICADA);
        service.criar(OUTRO_USUARIO, new NovaCategoriaDTO("Coop"));
        assertEquals(2, categorias.categorias().size());
    }

    @Test
    void deveTratarNomeGravadoAoMesmoTempoComoRepetido() {
        CategoriaService concorrente = new CategoriaService(new CategoriaRepositoryFalso() {
            @Override
            public void inserir(Categoria categoria) {
                throw new RegistroDuplicadoException(new SQLException("chave duplicada"));
            }
        });

        conferirRecusa(() -> concorrente.criar(DONO, new NovaCategoriaDTO("Coop")),
                Mensagens.CATEGORIA_DUPLICADA);
    }

    @Test
    void deveExigirUsuarioAutenticado() {
        assertThrows(AutenticacaoException.class, () -> service.listar(null));
        assertThrows(AutenticacaoException.class,
                () -> service.criar(0, new NovaCategoriaDTO("Coop")));
        assertTrue(categorias.categorias().isEmpty());
    }

    private void conferirRecusa(Executable acao, String mensagem) {
        NegocioException erro = assertThrows(NegocioException.class, acao);
        assertEquals(mensagem, erro.getMessage());
    }
}
