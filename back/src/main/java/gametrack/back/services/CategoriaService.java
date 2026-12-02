package gametrack.back.services;

import gametrack.back.config.Mensagens;
import gametrack.back.model.Categoria;
import gametrack.back.model.NovaCategoriaDTO;
import gametrack.back.model.ResumoCategoriaDTO;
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
     * Lista as categorias do usuário, em ordem alfabética, com a quantidade de jogos de cada.
     *
     * @param usuarioId identificador do usuário autenticado na sessão
     * @param nome trecho do nome procurado; nulo ou vazio lista todas
     * @return categorias do usuário
     * @throws AutenticacaoException se não houver usuário autenticado
     */
    public List<ResumoCategoriaDTO> listar(Integer usuarioId, String nome) {
        return categoriaRepository.listarPorUsuario(UsuarioAutenticado.exigir(usuarioId), nome)
                .stream().map(ResumoCategoriaDTO::deResumo).toList();
    }

    /**
     * Cria uma categoria para o usuário.
     *
     * @param usuarioId identificador do usuário autenticado na sessão
     * @param dados nome e descrição opcional da categoria
     * @throws AutenticacaoException se não houver usuário autenticado
     * @throws NegocioException se o nome faltar, se o nome ou a descrição forem longos
     *     demais, ou se o nome já existir
     */
    public void criar(Integer usuarioId, NovaCategoriaDTO dados) {
        int dono = UsuarioAutenticado.exigir(usuarioId);
        String nome = validarNome(dados);
        String descricao = validarDescricao(dados.descricao());
        if (categoriaRepository.existeNome(dono, nome)) {
            throw new NegocioException(Mensagens.CATEGORIA_DUPLICADA);
        }
        try {
            categoriaRepository.inserir(new Categoria(null, dono, nome, descricao));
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

    /** A descrição é opcional: em branco, ela é gravada como nula. */
    private String validarDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            return null;
        }
        String texto = descricao.trim();
        if (texto.length() > Mensagens.TAMANHO_MAXIMO_DESCRICAO_CATEGORIA) {
            throw new NegocioException(Mensagens.CATEGORIA_DESCRICAO_LONGA);
        }
        return texto;
    }
}
