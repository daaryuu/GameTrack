package gametrack.back.model;

/**
 * Situação do item da biblioteca. Todo item começa em {@link #BACKLOG}.
 *
 * @see RF007.3
 * @see RF009.1
 */
public enum Status {
    BACKLOG,
    SENDO_JOGADO,
    CONCLUIDO,
    ABANDONADO,
    PLATINADO
}
