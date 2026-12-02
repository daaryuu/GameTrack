package gametrack.front.dto;

/**
 * Categoria escolhida para um item da biblioteca.
 *
 * @param categoriaId categoria do usuário, ou nulo para tirar a categoria do item
 * @see RF011.1
 */
public record AplicacaoCategoriaDTO(Integer categoriaId) {
}
