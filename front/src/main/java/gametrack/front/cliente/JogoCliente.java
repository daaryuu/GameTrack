package gametrack.front.cliente;

import gametrack.front.dto.FiltroJogoDTO;
import gametrack.front.dto.JogoDTO;
import java.util.List;

/**
 * Operações do catálogo de jogos oferecidas pelo servidor. As de cadastro, alteração e
 * exclusão são aceitas só para o administrador.
 *
 * @see RF003
 * @see RF004
 * @see RF005
 * @see RF006
 */
public interface JogoCliente {

    /**
     * Lista os jogos do catálogo que atendem ao filtro.
     *
     * @param filtro critérios da consulta; os vazios não filtram
     * @return jogos encontrados, ordenados por título
     * @throws ErroServidorException se o servidor recusar a consulta ou falhar
     */
    List<JogoDTO> listar(FiltroJogoDTO filtro);

    /**
     * Busca um jogo do catálogo.
     *
     * @param id identificador do jogo
     * @return dados atuais do jogo
     * @throws ErroServidorException se o jogo não existir ou o servidor falhar
     */
    JogoDTO buscarPorId(int id);

    /**
     * Cadastra um jogo no catálogo.
     *
     * @param jogo dados do jogo, sem identificador
     * @throws ErroServidorException se os dados forem recusados ou o servidor falhar
     */
    void cadastrar(JogoDTO jogo);

    /**
     * Altera os dados de um jogo do catálogo.
     *
     * @param jogo novos dados do jogo, com o identificador
     * @throws ErroServidorException se os dados forem recusados ou o servidor falhar
     */
    void alterar(JogoDTO jogo);

    /**
     * Exclui um jogo do catálogo.
     *
     * @param id identificador do jogo
     * @throws ErroServidorException se a exclusão for recusada ou o servidor falhar
     */
    void excluir(int id);
}
