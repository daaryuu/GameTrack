package gametrack.front.cliente;

import gametrack.front.dto.AlteracaoItemDTO;
import gametrack.front.dto.AplicacaoCategoriaDTO;
import gametrack.front.dto.FiltroItemDTO;
import gametrack.front.dto.ItemDTO;
import gametrack.front.dto.NovoItemDTO;
import gametrack.front.dto.ReviewDTO;
import java.util.List;

/**
 * Implementação de {@link ItemCliente} que fala com o servidor por HTTP.
 *
 * @see RF007
 * @see RF008
 * @see RF009
 * @see RF010
 * @see RF011.1
 * @see RF012
 */
public class ItemClienteHttp implements ItemCliente {

    private static final String CAMINHO_ITENS = "/itens";
    private static final String SUFIXO_CATEGORIA = "/categoria";
    private static final String SUFIXO_REVIEW = "/review";

    private final ConexaoHttp conexao;

    /**
     * Cria o cliente.
     *
     * @param conexao conexão com o servidor, compartilhada entre os clientes
     */
    public ItemClienteHttp(ConexaoHttp conexao) {
        this.conexao = conexao;
    }

    @Override
    public List<ItemDTO> listar(FiltroItemDTO filtro) {
        String consulta = new ConsultaHttp()
                .com("plataforma", filtro.plataforma())
                .com("genero", filtro.genero())
                .com("status", filtro.status())
                .com("categoria", filtro.categoriaId())
                .toString();
        return List.of(conexao.get(CAMINHO_ITENS + consulta, ItemDTO[].class));
    }

    @Override
    public ItemDTO buscarPorId(int id) {
        return conexao.get(caminhoDoItem(id), ItemDTO.class);
    }

    @Override
    public void cadastrar(NovoItemDTO dados) {
        conexao.post(CAMINHO_ITENS, dados);
    }

    @Override
    public void alterar(int id, AlteracaoItemDTO dados) {
        conexao.put(caminhoDoItem(id), dados);
    }

    @Override
    public void aplicarCategoria(int id, Integer categoriaId) {
        // Sem categoria, o corpo vai como {}, que o servidor entende como tirar a categoria.
        conexao.put(caminhoDoItem(id) + SUFIXO_CATEGORIA, new AplicacaoCategoriaDTO(categoriaId));
    }

    @Override
    public void escreverReview(int id, ReviewDTO dados) {
        conexao.put(caminhoDoItem(id) + SUFIXO_REVIEW, dados);
    }

    @Override
    public void excluir(int id) {
        conexao.delete(caminhoDoItem(id));
    }

    private String caminhoDoItem(int id) {
        return CAMINHO_ITENS + "/" + id;
    }
}
