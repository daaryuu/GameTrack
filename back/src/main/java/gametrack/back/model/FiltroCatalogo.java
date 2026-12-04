package gametrack.back.model;

/**
 * Critérios já validados da consulta ao catálogo. Um critério nulo não filtra.
 *
 * @param titulo trecho do título
 * @param genero gênero exato
 * @param desenvolvedora desenvolvedora exata
 * @param ano ano exato de lançamento
 * @see RF004.1
 */
public record FiltroCatalogo(String titulo, String genero, String desenvolvedora, Integer ano) {
}
