package gametrack.front.dto;

/**
 * Situação do item da biblioteca. Todo item novo começa em {@link #BACKLOG}.
 *
 * @see RF007.3
 * @see RF009.1
 * @see RF012.1
 */
public enum Status {
    BACKLOG("BackLog"),
    SENDO_JOGADO("Sendo Jogado"),
    CONCLUIDO("Concluído"),
    ABANDONADO("Abandonado"),
    PLATINADO("Platinado");

    private final String rotulo;

    Status(String rotulo) {
        this.rotulo = rotulo;
    }

    /**
     * Retorna o nome exibido nas telas.
     *
     * @return nome do status para o usuário
     */
    public String rotulo() {
        return rotulo;
    }

    /**
     * Diz se um item com este status pode receber review: só os jogos já terminados, ou
     * seja, concluídos ou platinados.
     *
     * @return verdadeiro para {@link #CONCLUIDO} e {@link #PLATINADO}
     * @see RF012.1
     */
    public boolean permiteReview() {
        return this == CONCLUIDO || this == PLATINADO;
    }
}
