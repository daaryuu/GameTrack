package gametrack.back.model;

/**
 * Categoria enviada ao cliente na lista de categorias.
 *
 * @param id identificador da categoria
 * @param nome nome da categoria
 * @param descricao descrição, ou nulo; o JSON omite o campo nesse caso
 * @param jogos quantidade de itens da biblioteca com a categoria
 * @see RF011
 */
public record ResumoCategoriaDTO(Integer id, String nome, String descricao, int jogos) {

    /**
     * Converte o resumo em DTO.
     *
     * @param resumo categoria com a quantidade de itens
     * @return DTO equivalente
     */
    public static ResumoCategoriaDTO deResumo(ResumoCategoria resumo) {
        Categoria categoria = resumo.categoria();
        return new ResumoCategoriaDTO(categoria.id(), categoria.nome(), categoria.descricao(),
                resumo.jogos());
    }
}
