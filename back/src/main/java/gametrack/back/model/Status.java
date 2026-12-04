package gametrack.back.model;

/**
 * Situação do item da biblioteca. Todo item começa em {@link #BACKLOG}.
 *
 * @see RF007.3
 * @see RF009.1
 * @see RF012.1
 */
public enum Status {
    BACKLOG,
    SENDO_JOGADO,
    CONCLUIDO,
    ABANDONADO,
    PLATINADO;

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
