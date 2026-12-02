package gametrack.front.dto;

/**
 * Dados para criar uma categoria.
 *
 * @param nome nome da categoria
 * @param descricao descrição opcional, ou nulo
 * @see RF011
 */
public record NovaCategoriaDTO(String nome, String descricao) {
}
