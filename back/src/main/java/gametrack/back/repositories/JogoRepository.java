package gametrack.back.repositories;

import gametrack.back.model.FiltroCatalogo;
import gametrack.back.model.Jogo;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acesso aos dados do catálogo global de jogos.
 *
 * @see RF003
 * @see RF004
 * @see RF004.1
 * @see RF005
 * @see RF006
 * @see RNF004
 */
public interface JogoRepository {

    /**
     * Consulta os jogos do catálogo aplicando os filtros informados, limitado a 500 registros.
     *
     * @param filtro critérios da consulta; o título filtra por trecho, e o gênero, a
     *     desenvolvedora e o ano, pelo valor exato
     * @return lista de jogos compatíveis ordenada por título
     */
    List<Jogo> listarComFiltros(FiltroCatalogo filtro);

    /**
     * Insere um jogo no catálogo.
     *
     * @param jogo jogo já validado, sem identificador
     */
    void inserir(Jogo jogo);

    /**
     * Busca um jogo pelo identificador.
     *
     * @param id identificador do jogo
     * @return jogo encontrado, ou vazio se ele não existir
     */
    Optional<Jogo> buscarPorId(int id);

    /**
     * Atualiza os dados de um jogo.
     *
     * @param jogo jogo já validado, com identificador
     * @return verdadeiro se o jogo existia e foi atualizado
     */
    boolean atualizar(Jogo jogo);

    /**
     * Exclui um jogo do catálogo.
     *
     * @param id identificador do jogo
     * @return verdadeiro se o jogo existia e foi excluído
     */
    boolean excluir(int id);
}