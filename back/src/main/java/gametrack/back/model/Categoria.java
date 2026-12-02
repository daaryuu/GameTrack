package gametrack.back.model;

/**
 * Categoria personalizada que um usuário cria para organizar os itens da sua biblioteca.
 *
 * @param id identificador no banco, nulo antes da gravação
 * @param usuarioId dono da categoria
 * @param nome nome escolhido pelo usuário
 * @param descricao descrição opcional, ou nulo
 * @see RF011
 */
public record Categoria(Integer id, int usuarioId, String nome, String descricao) {
}
