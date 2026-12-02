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
 * @see RF008
 * @see RF011.1
 */
public record ItemDTO(Integer id, JogoDTO jogo, Plataforma plataforma, Status status,
        int tempoJogadoMin, CategoriaDTO categoria) {
}
