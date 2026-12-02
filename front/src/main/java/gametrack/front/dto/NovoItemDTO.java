package gametrack.front.dto;

/**
 * Dados para cadastrar um item na biblioteca.
 *
 * @param jogoId jogo do catálogo escolhido
 * @param plataforma plataforma escolhida
 * @see RF007
 */
public record NovoItemDTO(Integer jogoId, Plataforma plataforma) {
}
