package gametrack.front.dto;

/**
 * Categoria da lista de categorias do usuário, com a quantidade de jogos que a usam.
 *
 * @param id identificador da categoria
 * @param nome nome da categoria
 * @param descricao descrição, ou nulo
 * @param jogos quantidade de itens da biblioteca com a categoria
 * @see RF011
 */
public record ResumoCategoriaDTO(Integer id, String nome, String descricao, int jogos) {
}
