package gametrack.front.cliente;

import gametrack.front.dto.AlteracaoItemDTO;
import gametrack.front.dto.FiltroItemDTO;
import gametrack.front.dto.ItemDTO;
import gametrack.front.dto.NovoItemDTO;
import gametrack.front.dto.ReviewDTO;
import java.util.List;

/**
 * Operações da biblioteca do usuário autenticado oferecidas pelo servidor.
 *
 * @see RF007
 * @see RF008
 * @see RF009
 * @see RF010
 * @see RF011.1
 * @see RF012
 */
public interface ItemCliente {

    /**
     * Lista os itens da biblioteca que atendem ao filtro.
     *
     * @param filtro filtros de plataforma, gênero, status e categoria
     * @return itens encontrados, ordenados pelo título do jogo
     * @throws ErroServidorException se o servidor recusar a consulta ou falhar
     */
    List<ItemDTO> listar(FiltroItemDTO filtro);

    /**
     * Busca um item da biblioteca.
     *
     * @param id identificador do item
     * @return dados atuais do item
     * @throws ErroServidorException se o item não existir ou o servidor falhar
     */
    ItemDTO buscarPorId(int id);

    /**
     * Cadastra um jogo do catálogo na biblioteca, com o status BackLog.
     *
     * @param dados jogo e plataforma
     * @throws ErroServidorException se os dados forem recusados ou o servidor falhar
     */
    void cadastrar(NovoItemDTO dados);

    /**
     * Altera o status do item e soma os minutos da sessão ao tempo jogado.
     *
     * @param id identificador do item
     * @param dados novo status e minutos da sessão
     * @throws ErroServidorException se os dados forem recusados ou o servidor falhar
     */
    void alterar(int id, AlteracaoItemDTO dados);

    /**
     * Aplica uma categoria do usuário ao item, ou tira a categoria do item.
     *
     * @param id identificador do item
     * @param categoriaId categoria escolhida, ou nulo para tirar a categoria
     * @throws ErroServidorException se o item ou a categoria não existirem, ou o servidor
     *     falhar
     * @see RF011.1
     */
    void aplicarCategoria(int id, Integer categoriaId);

    /**
     * Grava a review e a nota de um item concluído ou platinado, substituindo as anteriores.
     *
     * @param id identificador do item
     * @param dados nota de 1 a 5 estrelas e texto da review
     * @throws ErroServidorException se o item não estiver concluído, os dados forem recusados
     *     ou o servidor falhar
     * @see RF012
     */
    void escreverReview(int id, ReviewDTO dados);

    /**
     * Exclui um item da biblioteca. O jogo continua no catálogo.
     *
     * @param id identificador do item
     * @throws ErroServidorException se o item não existir ou o servidor falhar
     */
    void excluir(int id);
}
