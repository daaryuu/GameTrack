package gametrack.front.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários da lista de gêneros oferecida no cadastro de jogo e no filtro do catálogo.
 *
 * @see RF004
 */
class GenerosTest {

    @Test
    void deveOferecerOsGenerosSugeridosMesmoSemJogos() {
        List<String> generos = Generos.com(List.of());

        assertEquals(Generos.PADRAO.size(), generos.size());
        assertTrue(generos.contains("Aventura"));
    }

    @Test
    void deveJuntarOsGenerosGravadosSemRepetirEmOrdemAlfabetica() {
        List<String> generos = Generos.com(List.of("RPG", "Visual Novel", "Ação"));

        assertEquals(Generos.PADRAO.size() + 1, generos.size());
        assertEquals(List.of("Ação", "Aventura", "Corrida"), generos.subList(0, 3));
        assertEquals("Visual Novel", generos.get(generos.size() - 1));
    }
}
