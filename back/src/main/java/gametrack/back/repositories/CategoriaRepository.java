package gametrack.back.repositories;

import gametrack.back.model.Categoria;
import gametrack.back.model.ResumoCategoria;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acesso às categorias personalizadas dos usuários.
 *
 * @see RF011
 * @see RF011.1
 */
public interface CategoriaRepository {

    /**
     * Lista as categorias de um usuário com a quantidade de itens de cada uma, ordenadas pelo
     * nome, limitado a 500.
     *
     * @param usuarioId dono das categorias
     * @param nome trecho do nome, sem diferenciar maiúsculas; nulo ou vazio não filtra
     * @return categorias encontradas
     */
    List<ResumoCategoria> listarPorUsuario(int usuarioId, String nome);

    /**
     * Busca uma categoria, de qualquer usuário.
     *
     * @param id identificador da categoria
     * @return categoria encontrada, ou vazio se ela não existir
     */
    Optional<Categoria> buscarPorId(int id);

    /**
     * Verifica se o usuário já tem uma categoria com o nome, sem diferenciar maiúsculas.
     *
     * @param usuarioId dono da categoria
     * @param nome nome procurado
     * @return verdadeiro se a categoria já existir
     */
    boolean existeNome(int usuarioId, String nome);

    /**
     * Insere uma categoria.
     *
     * @param categoria categoria já validada, sem identificador
     * @throws RegistroDuplicadoException se o usuário já tiver uma categoria com o nome
     */
    void inserir(Categoria categoria);
}
