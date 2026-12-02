package gametrack.front.cliente;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.StringJoiner;

/**
 * Monta a parte de consulta de um endereço, como {@code ?titulo=hades&ano=2020}. Os valores
 * vazios ficam de fora, e os demais são codificados para o endereço.
 */
final class ConsultaHttp {

    private final StringJoiner parametros = new StringJoiner("&", "?", "");

    ConsultaHttp() {
        parametros.setEmptyValue("");
    }

    ConsultaHttp com(String nome, Object valor) {
        String texto = valor == null ? "" : String.valueOf(valor).trim();
        if (!texto.isEmpty()) {
            parametros.add(nome + "=" + URLEncoder.encode(texto, StandardCharsets.UTF_8));
        }
        return this;
    }

    @Override
    public String toString() {
        return parametros.toString();
    }
}
