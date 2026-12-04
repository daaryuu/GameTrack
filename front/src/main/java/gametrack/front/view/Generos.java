package gametrack.front.view;

import java.text.Collator;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Gêneros de jogo oferecidos nas telas: no cadastro de jogo e no filtro do catálogo. O banco
 * aceita qualquer gênero, então as listas também incluem os que já estiverem gravados.
 *
 * @see RF003
 * @see RF004
 */
final class Generos {

    /** Gêneros sugeridos, oferecidos mesmo quando nenhum jogo do catálogo os usa. */
    static final List<String> PADRAO = List.of(
            "Ação", "Aventura", "Corrida", "Esporte", "Estratégia", "FPS", "Luta",
            "Metroidvania", "Plataforma", "Quebra-cabeça", "Roguelike", "RPG", "Simulação",
            "Sobrevivência", "Terror");

    /** Ordem alfabética do português, em que "Ação" vem antes de "Aventura". */
    private static final Collator ORDEM = Collator.getInstance(Locale.of("pt", "BR"));

    private Generos() {
    }

    /**
     * Junta os gêneros sugeridos aos informados, sem repetir, em ordem alfabética.
     *
     * @param outros gêneros a acrescentar, como os dos jogos já cadastrados
     * @return lista de gêneros para uma caixa de opções
     */
    static List<String> com(Collection<String> outros) {
        return Stream.concat(PADRAO.stream(), outros.stream())
                .distinct()
                .sorted(ORDEM)
                .toList();
    }
}
