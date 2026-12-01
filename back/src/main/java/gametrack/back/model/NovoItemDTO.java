package gametrack.back.model;

/**
 * Dados enviados para cadastrar um item na biblioteca, ainda não validados.
 *
 * @param jogoId jogo do catálogo escolhido
 * @param plataforma nome da plataforma, como {@code "PC"}
 * @see RF007
 */
public record NovoItemDTO(Integer jogoId, String plataforma) {
}
