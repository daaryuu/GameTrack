package gametrack.front.cliente;

import gametrack.front.dto.NovaCategoriaDTO;
import gametrack.front.dto.ResumoCategoriaDTO;
import java.util.List;

/**
 * Operações das categorias do usuário autenticado oferecidas pelo servidor.
 *
 * @see RF011
 */
public interface CategoriaCliente {

    /**
     * Lista as categorias do usuário, em ordem alfabética, com a quantidade de jogos de cada.
     *
     * @param nome trecho do nome procurado; nulo ou vazio lista todas
     * @return categorias encontradas
     * @throws ErroServidorException se o servidor recusar a consulta ou falhar
     */
    List<ResumoCategoriaDTO> listar(String nome);

    /**
     * Cria uma categoria.
     *
     * @param dados nome e descrição opcional
     * @throws ErroServidorException se os dados forem recusados ou o servidor falhar
     */
    void criar(NovaCategoriaDTO dados);
}
