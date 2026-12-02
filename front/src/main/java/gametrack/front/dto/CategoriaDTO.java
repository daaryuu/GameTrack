package gametrack.front.dto;

/**
 * Categoria aplicada a um item da biblioteca.
 *
 * @param id identificador da categoria
 * @param nome nome da categoria
 * @param descricao descrição, ou nulo
 * @see RF011.1
 */
public record CategoriaDTO(Integer id, String nome, String descricao) {
}
