package gametrack.front.cliente;

import gametrack.front.dto.NovaCategoriaDTO;
import gametrack.front.dto.ResumoCategoriaDTO;
import java.util.List;

/**
 * Implementação de {@link CategoriaCliente} que fala com o servidor por HTTP.
 *
 * @see RF011
 */
public class CategoriaClienteHttp implements CategoriaCliente {

    private static final String CAMINHO_CATEGORIAS = "/categorias";

    private final ConexaoHttp conexao;

    /**
     * Cria o cliente.
     *
     * @param conexao conexão com o servidor, compartilhada entre os clientes
     */
    public CategoriaClienteHttp(ConexaoHttp conexao) {
        this.conexao = conexao;
    }

    @Override
    public List<ResumoCategoriaDTO> listar(String nome) {
        String consulta = new ConsultaHttp().com("nome", nome).toString();
        return List.of(conexao.get(CAMINHO_CATEGORIAS + consulta, ResumoCategoriaDTO[].class));
    }

    @Override
    public void criar(NovaCategoriaDTO dados) {
        conexao.post(CAMINHO_CATEGORIAS, dados);
    }
}
