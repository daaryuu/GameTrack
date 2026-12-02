package gametrack.back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gametrack.back.config.Mensagens;
import gametrack.back.model.Categoria;
import gametrack.back.model.NovaCategoriaDTO;
import gametrack.back.model.ResumoCategoriaDTO;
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
        service.criar(DONO, new NovaCategoriaDTO("  Jogos difíceis  ", "  Para testar  "));
        service.criar(DONO, new NovaCategoriaDTO("Coop", "   "));

        assertEquals(List.of(new Categoria(1, DONO, "Jogos difíceis", "Para testar"),
                new Categoria(2, DONO, "Coop", null)), categorias.categorias());
    }

    @Test
    void deveListarSoAsCategoriasDoUsuarioEmOrdemAlfabeticaComOsJogos() {
        service.criar(DONO, new NovaCategoriaDTO("Zerar em 2027", null));
        service.criar(OUTRO_USUARIO, new NovaCategoriaDTO("Coop", null));
        service.criar(DONO, new NovaCategoriaDTO("com amigos", "Diversão"));
        categorias.definirJogos(1, 4);

        assertEquals(List.of(new ResumoCategoriaDTO(3, "com amigos", "Diversão", 0),
                new ResumoCategoriaDTO(1, "Zerar em 2027", null, 4)), service.listar(DONO, null));
        assertEquals(List.of(new ResumoCategoriaDTO(1, "Zerar em 2027", null, 4)),
                service.listar(DONO, " ZERAR "));
    }

    @Test
    void deveExigirNomeEDescricaoValidos() {
        conferirRecusa(() -> service.criar(DONO, null), Mensagens.CATEGORIA_SEM_NOME);
        conferirRecusa(() -> service.criar(DONO, new NovaCategoriaDTO(null, "Texto")),
                Mensagens.CATEGORIA_SEM_NOME);
        conferirRecusa(() -> service.criar(DONO, new NovaCategoriaDTO("   ", null)),
                Mensagens.CATEGORIA_SEM_NOME);
        conferirRecusa(() -> service.criar(DONO, new NovaCategoriaDTO("x".repeat(41), null)),
                Mensagens.CATEGORIA_NOME_LONGO);
        conferirRecusa(() -> service.criar(DONO, new NovaCategoriaDTO("Coop", "x".repeat(201))),
                Mensagens.CATEGORIA_DESCRICAO_LONGA);
        service.criar(DONO, new NovaCategoriaDTO("x".repeat(40), "x".repeat(200)));
        assertEquals(1, categorias.categorias().size());
    }

    @Test
    void deveRecusarNomeRepetidoSoParaOMesmoUsuario() {
        service.criar(DONO, new NovaCategoriaDTO("Coop", null));

        conferirRecusa(() -> service.criar(DONO, new NovaCategoriaDTO(" COOP ", null)),
                Mensagens.CATEGORIA_DUPLICADA);
        service.criar(OUTRO_USUARIO, new NovaCategoriaDTO("Coop", null));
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

        conferirRecusa(() -> concorrente.criar(DONO, new NovaCategoriaDTO("Coop", null)),
                Mensagens.CATEGORIA_DUPLICADA);
    }

    @Test
    void deveExigirUsuarioAutenticado() {
        assertThrows(AutenticacaoException.class, () -> service.listar(null, null));
        assertThrows(AutenticacaoException.class,
                () -> service.criar(0, new NovaCategoriaDTO("Coop", null)));
        assertTrue(categorias.categorias().isEmpty());
    }

    private void conferirRecusa(Executable acao, String mensagem) {
        NegocioException erro = assertThrows(NegocioException.class, acao);
        assertEquals(mensagem, erro.getMessage());
    }
}
