package gametrack.back.model;

/**
 * Item da biblioteca enviado ao cliente, com os dados do jogo e as métricas do item.
 *
 * @param id identificador do item
 * @param jogo dados do jogo do catálogo
 * @param plataforma plataforma em que o usuário joga
 * @param status status atual
 * @param tempoJogadoMin total de minutos jogados
 * @see RF008.1
 * @see RF008.2
 */
public record ItemDTO(
        Integer id, JogoDTO jogo, Plataforma plataforma, Status status, int tempoJogadoMin) {

    /**
     * Converte a entidade em DTO.
     *
     * @param item item da biblioteca
     * @return DTO equivalente
     */
    public static ItemDTO deEntidade(ItemBiblioteca item) {
        return new ItemDTO(item.getId(), JogoDTO.deEntidade(item.getJogo()),
                item.getPlataforma(), item.getStatus(), item.getTempoJogadoMin());
    }
}
