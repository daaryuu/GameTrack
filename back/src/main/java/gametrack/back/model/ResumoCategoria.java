package gametrack.back.model;

/**
 * Categoria com a quantidade de itens da biblioteca que a usam, para a lista de categorias.
 *
 * @param categoria categoria do usuário
 * @param jogos quantidade de itens com a categoria
 * @see RF011
 */
public record ResumoCategoria(Categoria categoria, int jogos) {
}
