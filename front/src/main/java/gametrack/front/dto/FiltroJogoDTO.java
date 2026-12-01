package gametrack.front.dto;

/**
 * Critérios da consulta ao catálogo, como digitados na tela. Um critério nulo ou vazio não
 * filtra.
 *
 * @param titulo trecho do título
 * @param genero trecho do gênero
 * @param desenvolvedora trecho da desenvolvedora
 * @param ano ano de lançamento, validado pelo servidor
 * @see RF004.1
 */
public record FiltroJogoDTO(String titulo, String genero, String desenvolvedora, String ano) {

    /**
     * Cria o filtro que lista todo o catálogo.
     *
     * @return filtro sem nenhum critério
     */
    public static FiltroJogoDTO semFiltro() {
        return new FiltroJogoDTO(null, null, null, null);
    }
}
