package gametrack.front.view;

import java.util.OptionalInt;

/**
 * Converte o tempo jogado entre o que o usuário lê e digita, em horas, e o que o servidor
 * guarda, em minutos.
 *
 * @see RF008.2
 * @see RF009.2
 */
final class TempoJogado {

    private static final int MINUTOS_POR_HORA = 60;
    private static final int HORAS_MAXIMAS_SESSAO = 24;

    private TempoJogado() {
    }

    /**
     * Converte as horas digitadas, como {@code 1,5} ou {@code 2}, em minutos. O campo vazio
     * vale zero, ou seja, nenhum tempo novo.
     *
     * @return minutos, ou vazio se o texto não for um número de 0 a 24
     */
    static OptionalInt minutosDeHoras(String texto) {
        String limpo = texto.trim().replace(',', '.');
        if (limpo.isEmpty()) {
            return OptionalInt.of(0);
        }
        try {
            double horas = Double.parseDouble(limpo);
            boolean valido = horas >= 0 && horas <= HORAS_MAXIMAS_SESSAO;
            return valido
                    ? OptionalInt.of((int) Math.round(horas * MINUTOS_POR_HORA))
                    : OptionalInt.empty();
        } catch (NumberFormatException e) {
            return OptionalInt.empty();
        }
    }

    /** Escreve os minutos como {@code 2 h 30 min}, {@code 45 min} ou {@code 3 h}. */
    static String formatar(int minutos) {
        int horas = minutos / MINUTOS_POR_HORA;
        int resto = minutos % MINUTOS_POR_HORA;
        if (horas == 0) {
            return resto + " min";
        }
        return resto == 0 ? horas + " h" : horas + " h " + resto + " min";
    }
}
