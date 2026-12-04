package gametrack.front.dto;

/**
 * Item da biblioteca recebido do servidor, com os dados do jogo e as métricas do item.
 *
 * @param id identificador do item
 * @param jogo dados do jogo do catálogo
 * @param plataforma plataforma em que o usuário joga
 * @param status status atual
 * @param tempoJogadoMin total de minutos jogados
 * @param categoria categoria aplicada, ou nulo
 * @param nota nota de 1 a 5 estrelas, ou nulo antes da review
 * @param review texto da review, ou nulo antes de ela ser escrita
 * @see RF008
 * @see RF011.1
 * @see RF012
 */
public record ItemDTO(Integer id, JogoDTO jogo, Plataforma plataforma, Status status,
        int tempoJogadoMin, CategoriaDTO categoria, Integer nota, String review) {
}
