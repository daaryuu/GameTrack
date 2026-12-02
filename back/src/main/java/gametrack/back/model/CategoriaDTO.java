package gametrack.back.model;

/**
 * Categoria enviada ao cliente.
 *
 * @param id identificador da categoria
 * @param nome nome da categoria
 * @see RF011
 */
public record CategoriaDTO(Integer id, String nome) {

    /**
     * Converte a entidade em DTO.
     *
     * @param categoria categoria do usuário, ou nulo
     * @return DTO equivalente, ou nulo se não houver categoria
     */
    public static CategoriaDTO deEntidade(Categoria categoria) {
        return categoria == null ? null : new CategoriaDTO(categoria.id(), categoria.nome());
    }
}
