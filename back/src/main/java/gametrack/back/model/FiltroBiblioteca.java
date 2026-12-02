package gametrack.back.model;

/**
 * Critérios já validados da consulta à biblioteca de um usuário. Um critério nulo não filtra.
 *
 * @param plataforma plataforma exata
 * @param genero trecho do gênero do jogo
 * @param status status exato
 * @param categoriaId categoria exata
 * @see RF008
 * @see RF011
 */
public record FiltroBiblioteca(
        Plataforma plataforma, String genero, Status status, Integer categoriaId) {
}
