package gametrack.back.routes;

import com.sun.net.httpserver.HttpExchange;
import gametrack.back.services.NaoEncontradoException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Lê os dados que vêm no endereço e nos cabeçalhos das requisições.
 */
final class ParametrosHttp {

    private static final String CABECALHO_AUTH = "Authorization";

    private ParametrosHttp() {
    }

    static String credencial(HttpExchange troca) {
        return troca.getRequestHeaders().getFirst(CABECALHO_AUTH);
    }

    static Map<String, String> consulta(URI uri) {
        Map<String, String> mapa = new HashMap<>();
        String consultaBruta = uri.getRawQuery();
        if (consultaBruta == null || consultaBruta.isBlank()) {
            return mapa;
        }
        for (String par : consultaBruta.split("&")) {
            String[] partes = par.split("=", 2);
            String valor = partes.length > 1 ? partes[1] : "";
            mapa.put(decodificar(partes[0]), decodificar(valor));
        }
        return mapa;
    }

    /**
     * Lê o identificador do fim do caminho, como o {@code 5} de {@code /jogos/5}. Um
     * identificador que não é número não pode existir, então a resposta é a de não
     * encontrado.
     */
    static int idNoCaminho(HttpExchange troca, String prefixo, String naoEncontrado) {
        return idNoTrecho(troca.getRequestURI().getPath().substring(prefixo.length()),
                naoEncontrado);
    }

    /** Converte o trecho do caminho em identificador, como em {@link #idNoCaminho}. */
    static int idNoTrecho(String trecho, String naoEncontrado) {
        try {
            return Integer.parseInt(trecho);
        } catch (NumberFormatException e) {
            throw new NaoEncontradoException(naoEncontrado);
        }
    }

    private static String decodificar(String texto) {
        return URLDecoder.decode(texto, StandardCharsets.UTF_8);
    }
}
