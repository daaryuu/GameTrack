package gametrack.front.dto;

/**
 * Review e nota de um item concluído ou platinado da biblioteca.
 *
 * @param nota nota de 1 a 5 estrelas
 * @param review texto da review
 * @see RF012
 */
public record ReviewDTO(Integer nota, String review) {
}
