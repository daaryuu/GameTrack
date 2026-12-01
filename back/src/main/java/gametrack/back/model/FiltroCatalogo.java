package gametrack.back.model;

/**
 * Critérios já validados da consulta ao catálogo. Um critério nulo não filtra.
 *
 * @param titulo trecho do título
 * @param genero trecho do gênero
 * @param desenvolvedora trecho da desenvolvedora
 * @param ano ano exato de lançamento
 * @see RF004.1
 */
public record FiltroCatalogo(String titulo, String genero, String desenvolvedora, Integer ano) {
}
