package gametrack.back.model;

/**
 * Filtros da biblioteca como vieram na requisição, ainda não validados. Um filtro nulo ou
 * vazio não filtra.
 *
 * @param plataforma nome da plataforma
 * @param genero trecho do gênero do jogo
 * @param status nome do status
 * @param categoria identificador da categoria, como texto
 * @see RF008.3
 * @see RF008.4
 * @see RF008.5
 * @see RF011
 */
public record FiltroItemDTO(String plataforma, String genero, String status, String categoria) {
}
