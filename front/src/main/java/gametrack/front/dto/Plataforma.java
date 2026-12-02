package gametrack.front.dto;

/**
 * Plataforma em que o usuário joga o item da biblioteca.
 *
 * @see RF007.2
 */
public enum Plataforma {
    PC("PC"),
    NINTENDO("Nintendo"),
    PLAYSTATION("PlayStation");

    private final String rotulo;

    Plataforma(String rotulo) {
        this.rotulo = rotulo;
    }

    /**
     * Retorna o nome exibido nas telas.
     *
     * @return nome da plataforma para o usuário
     */
    public String rotulo() {
        return rotulo;
    }
}
