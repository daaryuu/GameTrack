package gametrack.back.model;

/**
 * Critérios já validados da consulta à biblioteca de um usuário. Um critério nulo não filtra.
 *
 * @param plataforma plataforma exata
 * @param genero trecho do gênero do jogo
 * @param status status exato
 * @see RF008
 */
public record FiltroBiblioteca(Plataforma plataforma, String genero, Status status) {
}
