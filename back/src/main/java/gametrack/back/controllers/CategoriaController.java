package gametrack.back.controllers;

import gametrack.back.config.Mensagens;

import gametrack.back.model.NovaCategoriaDTO;
import gametrack.back.model.ResumoCategoriaDTO;
import gametrack.back.services.CategoriaService;
import java.util.List;

/**
 * Recebe solicitações relacionadas às categorias do usuário e delega ao serviço.
 *
 * @see RF011
 */
public class CategoriaController {

    private final CategoriaService categoriaService;

    /**
     * Constrói o controlador injetando o serviço das categorias.
     *
     * @param categoriaService serviço com as regras das categorias
     */
    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    /**
     * Consulta as categorias do usuário, com a quantidade de jogos de cada uma.
     *
     * @param usuarioId identificador do usuário autenticado
     * @param nome trecho do nome procurado; nulo ou vazio lista todas
     * @return categorias do usuário
     */
    public List<ResumoCategoriaDTO> listarCategorias(Integer usuarioId, String nome) {
        return categoriaService.listar(usuarioId, nome);
    }

    /**
     * Processa a solicitação de criação de uma categoria.
     *
     * @param usuarioId identificador do usuário autenticado
     * @param dados nome e descrição enviados pelo cliente
     * @return mensagem de sucesso
     */
    public String criarCategoria(Integer usuarioId, NovaCategoriaDTO dados) {
        categoriaService.criar(usuarioId, dados);
        return Mensagens.CATEGORIA_CRIADA_SUCESSO;
    }
}
