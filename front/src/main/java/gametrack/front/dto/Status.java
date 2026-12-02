package gametrack.front.dto;

/**
 * Situação do item da biblioteca. Todo item novo começa em {@link #BACKLOG}.
 *
 * @see RF007.3
 * @see RF009.1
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
}
