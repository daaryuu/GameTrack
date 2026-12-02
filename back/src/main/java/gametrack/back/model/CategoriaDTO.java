package gametrack.back.model;

/**
 * Categoria enviada ao cliente junto com um item da biblioteca.
 *
 * @param id identificador da categoria
 * @param nome nome da categoria
 * @param descricao descrição, ou nulo; o JSON omite o campo nesse caso
 * @see RF011.1
 */
public record CategoriaDTO(Integer id, String nome, String descricao) {

    /**
     * Converte a entidade em DTO.
     *
     * @param categoria categoria do usuário, ou nulo
     * @return DTO equivalente, ou nulo se não houver categoria
     */
    public static CategoriaDTO deEntidade(Categoria categoria) {
        return categoria == null
                ? null
                : new CategoriaDTO(categoria.id(), categoria.nome(), categoria.descricao());
    }
}
