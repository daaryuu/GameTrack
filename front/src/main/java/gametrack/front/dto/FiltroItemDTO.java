package gametrack.front.dto;

/**
 * Filtros da biblioteca. Um filtro nulo não filtra.
 *
 * @param plataforma plataforma exata
 * @param genero gênero do jogo
 * @param status status exato
 * @param categoriaId categoria exata
 * @see RF008.3
 * @see RF008.4
 * @see RF008.5
 * @see RF011
 */
public record FiltroItemDTO(
        Plataforma plataforma, String genero, Status status, Integer categoriaId) {

    /**
     * Cria o filtro que lista a biblioteca inteira.
     *
     * @return filtro sem nenhum critério
     */
    public static FiltroItemDTO semFiltro() {
        return new FiltroItemDTO(null, null, null, null);
    }
}
