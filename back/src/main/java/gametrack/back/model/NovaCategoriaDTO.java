package gametrack.back.model;

/**
 * Dados enviados para criar uma categoria, ainda não validados.
 *
 * @param nome nome da categoria
 * @param descricao descrição opcional
 * @see RF011
 */
public record NovaCategoriaDTO(String nome, String descricao) {
}
