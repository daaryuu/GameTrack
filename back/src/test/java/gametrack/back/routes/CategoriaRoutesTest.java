package gametrack.back.routes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import gametrack.back.config.Mensagens;
import gametrack.back.controllers.CategoriaController;
import gametrack.back.repositories.CategoriaRepositoryFalso;
import gametrack.back.seguranca.SessoesEmMemoria;
import gametrack.back.services.CategoriaService;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes das rotas das categorias com um servidor HTTP real, em porta livre, sessões reais e
 * repositório falso. Conferem o contrato com o front: status e formato das respostas.
 *
 * @see RF011
 * @see RNF003
 */
class CategoriaRoutesTest {

    private static final int PORTA_LIVRE = 0;

    private final SessoesEmMemoria sessoes =
            new SessoesEmMemoria(Duration.ofMinutes(30), Clock.systemUTC());
    private final CategoriaRepositoryFalso categorias = new CategoriaRepositoryFalso();
    private HttpServer servidor;
    private String dono;
    private String outroUsuario;

    @BeforeEach
    void iniciarServidor() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("localhost", PORTA_LIVRE), 0);
        new CategoriaRoutes(new CategoriaController(new CategoriaService(categorias)), sessoes)
                .registrar(servidor);
        servidor.start();
        dono = "Bearer " + sessoes.abrir(7);
        outroUsuario = "Bearer " + sessoes.abrir(8);
    }

    @AfterEach
    void pararServidor() {
        servidor.stop(0);
    }

    @Test
    void deveCriarEListarAsCategoriasDoUsuario() throws Exception {
        conferir(enviar("POST", "/categorias", "{\"nome\":\"Jogos difíceis\"}", dono),
                201, Mensagens.CATEGORIA_CRIADA_SUCESSO);
        enviar("POST", "/categorias", "{\"nome\":\"Coop\",\"descricao\":\"Com amigos\"}", dono);
        categorias.definirJogos(2, 3);

        HttpResponse<String> lista = enviar("GET", "/categorias", null, dono);
        assertEquals(200, lista.statusCode());
        assertEquals("[{\"id\":2,\"nome\":\"Coop\",\"descricao\":\"Com amigos\",\"jogos\":3},"
                + "{\"id\":1,\"nome\":\"Jogos difíceis\",\"jogos\":0}]", lista.body());
        assertEquals("[]", enviar("GET", "/categorias", null, outroUsuario).body());
    }

    @Test
    void deveBuscarCategoriasPeloNome() throws Exception {
        enviar("POST", "/categorias", "{\"nome\":\"Jogos difíceis\"}", dono);
        enviar("POST", "/categorias", "{\"nome\":\"Coop\"}", dono);

        assertEquals("[{\"id\":1,\"nome\":\"Jogos difíceis\",\"jogos\":0}]",
                enviar("GET", "/categorias?nome=dif%C3%ADceis", null, dono).body());
    }

    @Test
    void deveResponder400ParaNomeInvalidoOuRepetido() throws Exception {
        enviar("POST", "/categorias", "{\"nome\":\"Coop\"}", dono);

        conferir(enviar("POST", "/categorias", "{\"nome\":\"coop\"}", dono),
                400, Mensagens.CATEGORIA_DUPLICADA);
        conferir(enviar("POST", "/categorias", "{}", dono), 400, Mensagens.CATEGORIA_SEM_NOME);
        conferir(enviar("POST", "/categorias", "{\"nome\":", dono),
                400, Mensagens.CORPO_INVALIDO);
        assertEquals(1, categorias.categorias().size());
    }

    @Test
    void deveExigirAutenticacao() throws Exception {
        assertEquals(401, enviar("GET", "/categorias", null, null).statusCode());
        assertEquals(401, enviar("POST", "/categorias", "{\"nome\":\"Coop\"}",
                "Bearer inventado").statusCode());
        assertTrue(categorias.categorias().isEmpty());
    }

    @Test
    void deveResponder404ParaOutrosCaminhosE405ParaOutrosMetodos() throws Exception {
        conferir(enviar("GET", "/categorias/1", null, dono),
                404, Mensagens.CATEGORIA_NAO_ENCONTRADA);
        conferir(enviar("DELETE", "/categorias", null, dono),
                405, Mensagens.METODO_NAO_PERMITIDO);
    }

    private void conferir(HttpResponse<String> resposta, int status, String mensagem) {
        assertEquals(status, resposta.statusCode(), resposta.body());
        assertTrue(resposta.body().contains(mensagem), resposta.body());
    }

    private HttpResponse<String> enviar(String metodo, String caminho, String corpo,
            String credencial) throws Exception {
        HttpRequest.Builder requisicao = HttpRequest.newBuilder(uri(caminho)).method(metodo,
                corpo == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(corpo));
        if (credencial != null) {
            requisicao.header("Authorization", credencial);
        }
        return HttpClient.newHttpClient().send(requisicao.build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String caminho) {
        return URI.create("http://localhost:" + servidor.getAddress().getPort() + caminho);
    }
}
