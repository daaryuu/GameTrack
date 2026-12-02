package gametrack.back.services;

import gametrack.back.config.Mensagens;
import gametrack.back.model.Categoria;
import gametrack.back.model.CategoriaDTO;
import gametrack.back.model.NovaCategoriaDTO;
import gametrack.back.repositories.CategoriaRepository;
import gametrack.back.repositories.RegistroDuplicadoException;
import gametrack.back.seguranca.AutenticacaoException;
import java.util.List;

/**
 * Implementa as regras das categorias personalizadas. Cada usuário só vê as próprias
 * categorias, e os nomes não se repetem para o mesmo usuário.
 *
 * @see RF011
 */
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    /**
     * Constrói o serviço injetando o repositório.
     *
     * @param categoriaRepository repositório das categorias
     */
    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    /**
     * Lista as categorias do usuário, em ordem alfabética.
     *
     * @param usuarioId identificador do usuário autenticado na sessão
     * @return categorias do usuário
     * @throws AutenticacaoException se não houver usuário autenticado
     */
    public List<CategoriaDTO> listar(Integer usuarioId) {
        return categoriaRepository.listarPorUsuario(UsuarioAutenticado.exigir(usuarioId))
                .stream().map(CategoriaDTO::deEntidade).toList();
    }

    /**
     * Cria uma categoria para o usuário.
     *
     * @param usuarioId identificador do usuário autenticado na sessão
     * @param dados nome da categoria
     * @throws AutenticacaoException se não houver usuário autenticado
     * @throws NegocioException se o nome faltar, for longo demais ou já existir
     */
    public void criar(Integer usuarioId, NovaCategoriaDTO dados) {
        int dono = UsuarioAutenticado.exigir(usuarioId);
        String nome = validarNome(dados);
        if (categoriaRepository.existeNome(dono, nome)) {
            throw new NegocioException(Mensagens.CATEGORIA_DUPLICADA);
        }
        try {
            categoriaRepository.inserir(new Categoria(null, dono, nome));
        } catch (RegistroDuplicadoException e) {
            // Outra requisição pode ter criado o mesmo nome depois da verificação.
            throw new NegocioException(Mensagens.CATEGORIA_DUPLICADA);
        }
    }

    private String validarNome(NovaCategoriaDTO dados) {
        if (dados == null || dados.nome() == null || dados.nome().isBlank()) {
            throw new NegocioException(Mensagens.CATEGORIA_SEM_NOME);
        }
        String nome = dados.nome().trim();
        if (nome.length() > Mensagens.TAMANHO_MAXIMO_NOME_CATEGORIA) {
            throw new NegocioException(Mensagens.CATEGORIA_NOME_LONGO);
        }
        return nome;
    }
}
