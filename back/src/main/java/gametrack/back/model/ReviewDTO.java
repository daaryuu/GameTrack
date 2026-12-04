package gametrack.back.model;

/**
 * Review e nota enviadas para um item da biblioteca, ainda não validadas.
 *
 * @param nota nota de 1 a 5 estrelas
 * @param review texto da review
 * @see RF012
 */
public record ReviewDTO(Integer nota, String review) {
}
