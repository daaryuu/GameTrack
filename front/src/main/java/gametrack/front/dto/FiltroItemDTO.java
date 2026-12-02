package gametrack.front.dto;

/**
 * Filtros da biblioteca. Um filtro nulo não filtra.
 *
 * @param plataforma plataforma exata
 * @param genero gênero do jogo
 * @param status status exato
 * @see RF008.3
 * @see RF008.4
 * @see RF008.5
 */
public record FiltroItemDTO(Plataforma plataforma, String genero, Status status) {

    /**
     * Cria o filtro que lista a biblioteca inteira.
     *
     * @return filtro sem nenhum critério
     */
    public static FiltroItemDTO semFiltro() {
        return new FiltroItemDTO(null, null, null);
    }
}
