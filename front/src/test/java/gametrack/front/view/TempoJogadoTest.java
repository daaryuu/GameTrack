package gametrack.front.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

/**
 * Testes da conversão entre as horas digitadas e os minutos guardados pelo servidor.
 *
 * @see RF008.2
 * @see RF009.2
 */
class TempoJogadoTest {

    @Test
    void deveConverterHorasEmMinutos() {
        assertEquals(OptionalInt.of(0), TempoJogado.minutosDeHoras("  "));
        assertEquals(OptionalInt.of(90), TempoJogado.minutosDeHoras("1,5"));
        assertEquals(OptionalInt.of(90), TempoJogado.minutosDeHoras(" 1.5 "));
        assertEquals(OptionalInt.of(20), TempoJogado.minutosDeHoras("0,33"));
        assertEquals(OptionalInt.of(1440), TempoJogado.minutosDeHoras("24"));
    }

    @Test
    void deveRecusarTextoNegativoOuMaisDe24Horas() {
        for (String texto : new String[] {"abc", "-1", "24,1", "1,5h", "NaN"}) {
            assertTrue(TempoJogado.minutosDeHoras(texto).isEmpty(), texto);
        }
    }

    @Test
    void deveEscreverOTempoEmHorasEMinutos() {
        assertEquals("0 min", TempoJogado.formatar(0));
        assertEquals("45 min", TempoJogado.formatar(45));
        assertEquals("3 h", TempoJogado.formatar(180));
        assertEquals("2 h 30 min", TempoJogado.formatar(150));
    }
}
