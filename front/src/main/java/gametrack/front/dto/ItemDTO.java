package gametrack.front.dto;

/**
 * Item da biblioteca recebido do servidor, com os dados do jogo e as métricas do item.
 *
 * @param id identificador do item
 * @param jogo dados do jogo do catálogo
 * @param plataforma plataforma em que o usuário joga
 * @param status status atual
 * @param tempoJogadoMin total de minutos jogados
 * @see RF008
 */
public record ItemDTO(
        Integer id, JogoDTO jogo, Plataforma plataforma, Status status, int tempoJogadoMin) {
}
