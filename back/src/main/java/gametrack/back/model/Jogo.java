package gametrack.back.model;

/**
 * Representa a entidade de jogo do catálogo global no domínio do GameTrack.
 *
 * @see RF004
 */
public class Jogo {

    private Integer id;
    private String titulo;
    private String genero;
    private String desenvolvedora;
    private int ano;

    /**
     * Constrói uma instância de jogo do catálogo.
     *
     * @param id identificador único no banco
     * @param titulo título oficial do jogo
     * @param genero gênero principal do jogo
     * @param desenvolvedora estúdio ou empresa desenvolvedora
     * @param ano ano de lançamento
     */
    public Jogo(Integer id, String titulo, String genero, String desenvolvedora, int ano) {
        this.id = id;
        this.titulo = titulo;
        this.genero = genero;
        this.desenvolvedora = desenvolvedora;
        this.ano = ano;
    }

    /**
     * Retorna o identificador no banco, nulo antes da gravação.
     *
     * @return identificador no banco, nulo antes da gravação
     */
    public Integer getId() {
        return id;
    }

    /**
     * Retorna o título oficial do jogo.
     *
     * @return título oficial do jogo
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * Retorna o gênero principal do jogo.
     *
     * @return gênero principal do jogo
     */
    public String getGenero() {
        return genero;
    }

    /**
     * Retorna o estúdio ou empresa desenvolvedora.
     *
     * @return estúdio ou empresa desenvolvedora
     */
    public String getDesenvolvedora() {
        return desenvolvedora;
    }

    /**
     * Retorna o ano de lançamento.
     *
     * @return ano de lançamento
     */
    public int getAno() {
        return ano;
    }
}