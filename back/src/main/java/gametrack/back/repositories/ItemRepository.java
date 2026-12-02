package gametrack.back.repositories;

import gametrack.back.model.FiltroBiblioteca;
import gametrack.back.model.ItemBiblioteca;
import gametrack.back.model.Plataforma;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acesso aos itens das bibliotecas. Os itens trazem os dados do jogo.
 *
 * @see RF007
 * @see RF008
 * @see RF009
 * @see RF010
 */
public interface ItemRepository {

    /**
     * Lista os itens de um usuário, ordenados pelo título do jogo, limitado a 500.
     *
     * @param usuarioId dono dos itens
     * @param filtro critérios da consulta; os nulos não filtram
     * @return itens encontrados
     */
    List<ItemBiblioteca> listarPorUsuario(int usuarioId, FiltroBiblioteca filtro);

    /**
     * Busca um item, de qualquer usuário.
     *
     * @param id identificador do item
     * @return item encontrado, ou vazio se ele não existir
     */
    Optional<ItemBiblioteca> buscarPorId(int id);

    /**
     * Verifica se o usuário já tem o jogo na plataforma.
     *
     * @param usuarioId dono do item
     * @param jogoId jogo do catálogo
     * @param plataforma plataforma
     * @return verdadeiro se o item já existir
     */
    boolean existe(int usuarioId, int jogoId, Plataforma plataforma);

    /**
     * Verifica se o jogo está na biblioteca de algum usuário.
     *
     * @param jogoId jogo do catálogo
     * @return verdadeiro se houver ao menos um item com o jogo
     * @see RF006.1
     */
    boolean existePorJogo(int jogoId);

    /**
     * Insere um item.
     *
     * @param item item já validado, sem identificador
     */
    void inserir(ItemBiblioteca item);

    /**
     * Grava o status, o tempo jogado e a categoria do item.
     *
     * @param item item já validado, com identificador
     * @return verdadeiro se o item existia
     */
    boolean atualizar(ItemBiblioteca item);

    /**
     * Exclui um item. O jogo continua no catálogo (RF010.1).
     *
     * @param id identificador do item
     * @return verdadeiro se o item existia
     */
    boolean excluir(int id);
}
