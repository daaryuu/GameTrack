package gametrack.front.dto;

/**
 * Dados de um jogo do catálogo trocados com o servidor.
 *
 * @param id identificador do jogo, nulo no cadastro
 * @param titulo título do jogo
 * @param genero gênero principal
 * @param desenvolvedora estúdio ou empresa desenvolvedora
 * @param ano ano de lançamento
 * @see RF003
 * @see RF004
 * @see RF005
 */
public record JogoDTO(Integer id, String titulo, String genero, String desenvolvedora, int ano) {
}
