package gametrack.back.model;

/**
 * Categoria escolhida para um item da biblioteca.
 *
 * @param categoriaId categoria do usuário; nulo tira a categoria do item
 * @see RF011.1
 */
public record AplicacaoCategoriaDTO(Integer categoriaId) {
}
