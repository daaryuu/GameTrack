package gametrack.back.routes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import gametrack.back.config.Mensagens;
import gametrack.back.controllers.ItemController;
import gametrack.back.model.Categoria;
import gametrack.back.model.Jogo;
import gametrack.back.repositories.CategoriaRepositoryFalso;
import gametrack.back.repositories.ItemRepositoryFalso;
import gametrack.back.repositories.JogoRepositoryFalso;
import gametrack.back.seguranca.SessoesEmMemoria;
import gametrack.back.services.ItemService;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes das rotas da biblioteca com um servidor HTTP real, em porta livre, sessões reais e
 * repositórios falsos. Conferem o contrato com o front: status e formato das respostas.
 *
 * @see RF007
 * @see RF008
 * @see RF009
 * @see RF010
 * @see RF011.1
 * @see RF012
 * @see RNF003
 */
class ItemRoutesTest {

    private static final int PORTA_LIVRE = 0;
    private static final Jogo HADES = new Jogo(3, "Hades", "Roguelike", "Supergiant", 2020);
    private static final String ITEM_VALIDO = "{\"jogoId\":3,\"plataforma\":\"PC\"}";

    private final SessoesEmMemoria sessoes =
            new SessoesEmMemoria(Duration.ofMinutes(30), Clock.systemUTC());
    private final ItemRepositoryFalso itens = new ItemRepositoryFalso();
    private final CategoriaRepositoryFalso categorias = new CategoriaRepositoryFalso();
    private HttpServer servidor;
    private String dono;
    private String outroUsuario;

    @BeforeEach
    void iniciarServidor() throws IOException {
        JogoRepositoryFalso jogos = new JogoRepositoryFalso(filtro -> List.of());
        jogos.definirGravado(HADES);
        servidor = HttpServer.create(new InetSocketAddress("localhost", PORTA_LIVRE), 0);
        new ItemRoutes(new ItemController(new ItemService(itens, jogos, categorias)), sessoes)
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
    void deveCadastrarEListarOItemComOsDadosDoJogo() throws Exception {
        HttpResponse<String> cadastro = enviar("POST", "/itens", ITEM_VALIDO, dono);

        assertEquals(201, cadastro.statusCode());
        assertTrue(cadastro.body().contains(Mensagens.ITEM_CADASTRADO_SUCESSO));
        HttpResponse<String> lista = enviar("GET", "/itens?plataforma=PC&status=BACKLOG",
                null, dono);
        assertEquals(200, lista.statusCode());
        assertTrue(lista.body().startsWith("[{\"id\":1,\"jogo\":{\"id\":3,\"titulo\":\"Hades\""),
                lista.body());
        assertTrue(lista.body().contains("\"plataforma\":\"PC\",\"status\":\"BACKLOG\","
                + "\"tempoJogadoMin\":0"), lista.body());
        assertEquals("[]", enviar("GET", "/itens", null, outroUsuario).body());
    }

    @Test
    void deveResponder400ParaDadosInvalidos() throws Exception {
        conferir(enviar("POST", "/itens", "{\"plataforma\":\"PC\"}", dono),
                400, Mensagens.ITEM_SEM_JOGO);
        conferir(enviar("POST", "/itens", "{\"jogoId\":3}", dono),
                400, Mensagens.ITEM_SEM_PLATAFORMA);
        conferir(enviar("POST", "/itens", "{\"jogoId\":", dono), 400, Mensagens.CORPO_INVALIDO);
        conferir(enviar("GET", "/itens?status=ZERADO", null, dono),
                400, Mensagens.STATUS_INVALIDO);
        enviar("POST", "/itens", ITEM_VALIDO, dono);
        conferir(enviar("POST", "/itens", ITEM_VALIDO, dono), 400, Mensagens.ITEM_DUPLICADO);
    }

    @Test
    void deveResponder404ParaJogoForaDoCatalogo() throws Exception {
        conferir(enviar("POST", "/itens", "{\"jogoId\":99,\"plataforma\":\"PC\"}", dono),
                404, Mensagens.JOGO_NAO_ENCONTRADO);
    }

    @Test
    void deveBuscarAlterarEExcluirOItem() throws Exception {
        enviar("POST", "/itens", ITEM_VALIDO, dono);

        conferir(enviar("PUT", "/itens/1", "{\"status\":\"SENDO_JOGADO\",\"minutos\":45}", dono),
                200, Mensagens.ITEM_ALTERADO_SUCESSO);
        HttpResponse<String> item = enviar("GET", "/itens/1", null, dono);
        assertEquals(200, item.statusCode());
        assertTrue(item.body().contains("\"status\":\"SENDO_JOGADO\",\"tempoJogadoMin\":45"),
                item.body());
        conferir(enviar("PUT", "/itens/1", "{}", dono), 400, Mensagens.ALTERACAO_VAZIA);
        conferir(enviar("DELETE", "/itens/1", null, dono), 200, Mensagens.ITEM_EXCLUIDO_SUCESSO);
        conferir(enviar("GET", "/itens/1", null, dono), 404, Mensagens.ITEM_NAO_ENCONTRADO);
    }

    @Test
    void deveEsconderOItemDeOutroUsuario() throws Exception {
        enviar("POST", "/itens", ITEM_VALIDO, dono);

        assertEquals(404, enviar("GET", "/itens/1", null, outroUsuario).statusCode());
        assertEquals(404, enviar("PUT", "/itens/1", "{\"minutos\":5}", outroUsuario)
                .statusCode());
        assertEquals(404, enviar("DELETE", "/itens/1", null, outroUsuario).statusCode());
        assertEquals(1, itens.itens().size());
        assertEquals(0, itens.itens().get(0).getTempoJogadoMin());
    }

    @Test
    void deveAplicarETirarACategoriaDoItem() throws Exception {
        enviar("POST", "/itens", ITEM_VALIDO, dono);
        categorias.inserir(new Categoria(null, 7, "Coop", null));

        conferir(enviar("PUT", "/itens/1/categoria", "{\"categoriaId\":1}", dono),
                200, Mensagens.CATEGORIA_APLICADA_SUCESSO);
        assertTrue(enviar("GET", "/itens/1", null, dono).body()
                .endsWith("\"tempoJogadoMin\":0,\"categoria\":{\"id\":1,\"nome\":\"Coop\"}}"));
        assertEquals(1, contarItens("/itens?categoria=1"));
        assertEquals(0, contarItens("/itens?categoria=2"));
        conferir(enviar("GET", "/itens?categoria=abc", null, dono),
                400, Mensagens.CATEGORIA_FILTRO_INVALIDA);
        conferir(enviar("PUT", "/itens/1/categoria", "{\"categoriaId\":null}", dono),
                200, Mensagens.CATEGORIA_REMOVIDA_SUCESSO);
        assertTrue(enviar("GET", "/itens/1", null, dono).body().endsWith("\"tempoJogadoMin\":0}"));
    }

    @Test
    void deveRecusarCategoriaInvalidaNoItem() throws Exception {
        enviar("POST", "/itens", ITEM_VALIDO, dono);

        conferir(enviar("PUT", "/itens/1/categoria", "{\"categoriaId\":9}", dono),
                404, Mensagens.CATEGORIA_NAO_ENCONTRADA);
        conferir(enviar("PUT", "/itens/1/categoria", "", dono), 400, Mensagens.CORPO_INVALIDO);
        conferir(enviar("PUT", "/itens/1/categoria", "{\"categoriaId\":\"x\"}", dono),
                400, Mensagens.CORPO_INVALIDO);
        for (String caminho : List.of("/itens/categoria", "/itens/abc/categoria",
                "/itens/2/categoria")) {
            conferir(enviar("PUT", caminho, "{}", dono), 404, Mensagens.ITEM_NAO_ENCONTRADO);
        }
        assertEquals(405, enviar("GET", "/itens/1/categoria", null, dono).statusCode());
        assertEquals(401, enviar("PUT", "/itens/1/categoria", "{}", null).statusCode());
    }

    @Test
    void deveEscreverAReviewDoItemConcluido() throws Exception {
        enviar("POST", "/itens", ITEM_VALIDO, dono);
        String review = "{\"nota\":4,\"review\":\"Combate ágil.\"}";

        conferir(enviar("PUT", "/itens/1/review", review, dono),
                400, Mensagens.REVIEW_ITEM_NAO_CONCLUIDO);
        enviar("PUT", "/itens/1", "{\"status\":\"CONCLUIDO\"}", dono);
        conferir(enviar("PUT", "/itens/1/review", "{\"nota\":6,\"review\":\"x\"}", dono),
                400, Mensagens.REVIEW_NOTA_INVALIDA);
        conferir(enviar("PUT", "/itens/1/review", review, dono),
                200, Mensagens.REVIEW_SALVA_SUCESSO);
        assertTrue(enviar("GET", "/itens/1", null, dono).body()
                .endsWith("\"nota\":4,\"review\":\"Combate ágil.\"}"));
        assertEquals(404, enviar("PUT", "/itens/1/review", review, outroUsuario).statusCode());
        assertEquals(404, enviar("PUT", "/itens/review", review, dono).statusCode());
        assertEquals(405, enviar("GET", "/itens/1/review", null, dono).statusCode());
        assertEquals(401, enviar("PUT", "/itens/1/review", review, null).statusCode());
    }

    @Test
    void deveExigirAutenticacaoEmTodasAsRotas() throws Exception {
        assertEquals(401, enviar("GET", "/itens", null, null).statusCode());
        assertEquals(401, enviar("POST", "/itens", ITEM_VALIDO, "Bearer inventado").statusCode());
        assertEquals(401, enviar("GET", "/itens/1", null, null).statusCode());
        assertEquals(401, enviar("PUT", "/itens/1", "{\"minutos\":5}", null).statusCode());
        assertEquals(401, enviar("DELETE", "/itens/1", null, null).statusCode());
        assertTrue(itens.itens().isEmpty());
    }

    @Test
    void deveResponder404ParaIdInvalidoE405ParaOutrosMetodos() throws Exception {
        for (String caminho : List.of("/itens/abc", "/itens/", "/itens/1/x")) {
            assertEquals(404, enviar("GET", caminho, null, dono).statusCode(), caminho);
        }
        assertEquals(405, enviar("DELETE", "/itens", null, dono).statusCode());
        assertEquals(405, enviar("POST", "/itens/1", ITEM_VALIDO, dono).statusCode());
    }

    /** Conta os itens da lista pelo identificador de cada um, que aparece uma vez por item. */
    private int contarItens(String caminho) throws Exception {
        String corpo = enviar("GET", caminho, null, dono).body();
        return corpo.split("\"plataforma\"", -1).length - 1;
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
