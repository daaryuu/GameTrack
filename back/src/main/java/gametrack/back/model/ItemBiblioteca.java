package gametrack.back.model;

/**
 * Item da biblioteca: liga um usuário a um jogo do catálogo e guarda a plataforma, o status,
 * o tempo jogado, a categoria, a nota e a review.
 *
 * @see RF007
 * @see RF008
 * @see RF009
 * @see RF011.1
 * @see RF012
 */
public class ItemBiblioteca {

    private final Integer id;
    private final int usuarioId;
    private final Jogo jogo;
    private Plataforma plataforma;
    private Status status = Status.BACKLOG;
    private int tempoJogadoMin;
    private Categoria categoria;
    private Integer nota;
    private String review;

    /**
     * Constrói o item, com status {@link Status#BACKLOG} e nenhum minuto jogado.
     *
     * @param id identificador no banco, nulo antes da gravação
     * @param usuarioId dono do item
     * @param jogo jogo do catálogo
     */
    public ItemBiblioteca(Integer id, int usuarioId, Jogo jogo) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.jogo = jogo;
    }

    /**
     * Retorna o identificador do item.
     *
     * @return identificador no banco, nulo antes da gravação
     */
    public Integer getId() {
        return id;
    }

    /**
     * Retorna o dono do item.
     *
     * @return identificador do usuário
     */
    public int getUsuarioId() {
        return usuarioId;
    }

    /**
     * Retorna o jogo do catálogo.
     *
     * @return jogo do item
     */
    public Jogo getJogo() {
        return jogo;
    }

    /**
     * Retorna a plataforma.
     *
     * @return plataforma em que o usuário joga
     */
    public Plataforma getPlataforma() {
        return plataforma;
    }

    /**
     * Define a plataforma.
     *
     * @param plataforma plataforma em que o usuário joga
     */
    public void setPlataforma(Plataforma plataforma) {
        this.plataforma = plataforma;
    }

    /**
     * Retorna o status.
     *
     * @return status atual
     */
    public Status getStatus() {
        return status;
    }

    /**
     * Define o status.
     *
     * @param status novo status
     */
    public void setStatus(Status status) {
        this.status = status;
    }

    /**
     * Retorna o tempo jogado.
     *
     * @return total de minutos jogados
     */
    public int getTempoJogadoMin() {
        return tempoJogadoMin;
    }

    /**
     * Define o tempo jogado.
     *
     * @param tempoJogadoMin total de minutos jogados
     */
    public void setTempoJogadoMin(int tempoJogadoMin) {
        this.tempoJogadoMin = tempoJogadoMin;
    }

    /**
     * Retorna a categoria aplicada ao item.
     *
     * @return categoria do dono, ou nulo se o item não tiver categoria
     */
    public Categoria getCategoria() {
        return categoria;
    }

    /**
     * Define a categoria do item.
     *
     * @param categoria categoria do dono, ou nulo para tirar a categoria
     * @see RF011.1
     */
    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    /**
     * Retorna a nota do item.
     *
     * @return nota de 1 a 5 estrelas, ou nulo antes da review
     */
    public Integer getNota() {
        return nota;
    }

    /**
     * Define a nota do item.
     *
     * @param nota nota de 1 a 5 estrelas
     * @see RF012.2
     */
    public void setNota(Integer nota) {
        this.nota = nota;
    }

    /**
     * Retorna a review do item.
     *
     * @return texto da review, ou nulo antes de ela ser escrita
     */
    public String getReview() {
        return review;
    }

    /**
     * Define a review do item.
     *
     * @param review texto da review
     * @see RF012
     */
    public void setReview(String review) {
        this.review = review;
    }
}
