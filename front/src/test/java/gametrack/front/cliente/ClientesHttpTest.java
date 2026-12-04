package gametrack.front.cliente;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import gametrack.front.dto.AlteracaoItemDTO;
import gametrack.front.dto.CadastroUsuarioDTO;
import gametrack.front.dto.CategoriaDTO;
import gametrack.front.dto.CredenciaisDTO;
import gametrack.front.dto.FiltroItemDTO;
import gametrack.front.dto.FiltroJogoDTO;
import gametrack.front.dto.ItemDTO;
import gametrack.front.dto.JogoDTO;
import gametrack.front.dto.NovaCategoriaDTO;
import gametrack.front.dto.NovoItemDTO;
import gametrack.front.dto.Perfil;
import gametrack.front.dto.Plataforma;
import gametrack.front.dto.ResumoCategoriaDTO;
import gametrack.front.dto.ReviewDTO;
import gametrack.front.dto.Status;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes dos clientes HTTP com um servidor falso em porta livre, que guarda a requisição
 * recebida e devolve a resposta preparada.
 *
 * @see RF001
 * @see RF002
 * @see RF004
 * @see RF007
 * @see RF008
 * @see RF009
 * @see RF010
 */
class ClientesHttpTest {

    private static final CadastroUsuarioDTO CADASTRO =
            new CadastroUsuarioDTO("joão", "senha1234");
    private static final CredenciaisDTO CREDENCIAIS =
            new CredenciaisDTO("joão", "senha1234");
    private static final JogoDTO PORTAL =
            new JogoDTO(5, "Portal 2", "Quebra-cabeça", "Valve", 2011);

    private HttpServer servidor;
    private UsuarioCliente usuarios;
    private SessaoCliente sessoes;
    private JogoCliente jogos;
    private ItemCliente itens;
    private CategoriaCliente categorias;
    private volatile String credencialRecebida;
    private int status = 200;
    private String resposta = "";
    private volatile String requisicaoRecebida;
    private volatile String corpoRecebido;
    private volatile String tipoRecebido;

    @BeforeEach
    void iniciarServidor() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        servidor.createContext("/", this::responder);
        servidor.start();
        String url = "http://localhost:" + servidor.getAddress().getPort();
        ConexaoHttp conexao = new ConexaoHttp(url);
        usuarios = new UsuarioClienteHttp(conexao);
        sessoes = new SessaoClienteHttp(conexao);
        jogos = new JogoClienteHttp(conexao);
        itens = new ItemClienteHttp(conexao);
        categorias = new CategoriaClienteHttp(conexao);
    }

    @AfterEach
    void pararServidor() {
        servidor.stop(0);
    }

    @Test
    void deveEnviarOCadastroDeConta() {
        preparar(201, "{\"mensagem\":\"Conta cadastrada com sucesso!\"}");

        assertDoesNotThrow(() -> usuarios.cadastrar(CADASTRO));

        assertEquals("POST /usuarios", requisicaoRecebida);
        assertEquals("application/json; charset=UTF-8", tipoRecebido);
        assertEquals(CADASTRO, new Gson().fromJson(corpoRecebido, CadastroUsuarioDTO.class));
    }

    @Test
    void deveEnviarAsCredenciaisEUsarOTokenNasProximasRequisicoes() {
        preparar(201, "{\"token\":\"abc123\"}");

        sessoes.autenticar(CREDENCIAIS);

        assertEquals("POST /sessoes", requisicaoRecebida);
        assertEquals(CREDENCIAIS, new Gson().fromJson(corpoRecebido, CredenciaisDTO.class));
        assertNull(credencialRecebida);
        preparar(200, "[]");
        jogos.listar(FiltroJogoDTO.semFiltro());
        assertEquals("Bearer abc123", credencialRecebida);
    }

    @Test
    void deveEncerrarASessaoEPararDeEnviarOToken() {
        preparar(201, "{\"token\":\"abc123\"}");
        sessoes.autenticar(CREDENCIAIS);
        preparar(200, "{\"mensagem\":\"Sessão encerrada.\"}");

        sessoes.encerrar();

        assertEquals("DELETE /sessoes", requisicaoRecebida);
        assertEquals("Bearer abc123", credencialRecebida);
        preparar(200, "[]");
        jogos.listar(FiltroJogoDTO.semFiltro());
        assertNull(credencialRecebida);
    }

    @Test
    void deveSairMesmoSemResposta() {
        preparar(201, "{\"token\":\"abc123\"}");
        sessoes.autenticar(CREDENCIAIS);
        servidor.stop(0);

        assertDoesNotThrow(sessoes::encerrar);
    }

    @Test
    void deveDevolverOPerfilDaContaOuODeMenorAcesso() {
        preparar(201, "{\"token\":\"abc\",\"perfil\":\"ADMINISTRADOR\"}");
        assertEquals(Perfil.ADMINISTRADOR, sessoes.autenticar(CREDENCIAIS));

        preparar(201, "{\"token\":\"abc\",\"perfil\":\"DESCONHECIDO\"}");
        assertEquals(Perfil.USUARIO, sessoes.autenticar(CREDENCIAIS));
    }

    @Test
    void naoDeveEnviarTokenQuandoOLoginForRecusado() {
        preparar(401, "{\"mensagem\":\"Apelido ou senha incorretos!\"}");

        ErroServidorException erro = assertThrows(
                ErroServidorException.class, () -> sessoes.autenticar(CREDENCIAIS));

        assertEquals("Apelido ou senha incorretos!", erro.getMessage());
        preparar(200, "[]");
        jogos.listar(FiltroJogoDTO.semFiltro());
        assertNull(credencialRecebida);
    }

    @Test
    void deveDistinguirAFaltaDeAutenticacaoDosOutrosErros() {
        preparar(401, "{\"mensagem\":\"Usuário não autenticado.\"}");

        NaoAutenticadoException erro = assertThrows(NaoAutenticadoException.class,
                () -> jogos.listar(FiltroJogoDTO.semFiltro()));

        assertEquals("Usuário não autenticado.", erro.getMessage());
    }

    @Test
    void deveDistinguirOJogoEmUsoDosOutrosErros() {
        String mensagem = "Jogo em uso em bibliotecas e não pode ser excluído!";
        preparar(409, "{\"mensagem\":\"" + mensagem + "\"}");

        ConflitoException erro = assertThrows(ConflitoException.class, () -> jogos.excluir(5));

        assertEquals(mensagem, erro.getMessage());
    }

    @Test
    void deveRecusarLoginSemToken() {
        for (String corpo : List.of("", "{}", "{\"token\":\"\"}")) {
            preparar(201, corpo);

            assertThrows(ErroServidorException.class, () -> sessoes.autenticar(CREDENCIAIS));
        }
    }

    @Test
    void deveRepassarAMensagemDeErroDoServidor() {
        preparar(400, "{\"mensagem\":\"Apelido já utilizado!\"}");

        conferirErro("Apelido já utilizado!");
    }

    @Test
    void deveUsarMensagemPadraoQuandoOErroNaoTemJson() {
        preparar(500, "<html>erro</html>");
        conferirErro("Erro inesperado no servidor!");

        preparar(500, "");
        conferirErro("Erro inesperado no servidor!");
    }

    @Test
    void deveInformarQuandoNaoHaConexao() {
        servidor.stop(0);

        conferirErro("Não foi possível conectar ao servidor!");
    }

    @Test
    void deveListarJogosComFiltro() {
        preparar(200, new Gson().toJson(List.of(PORTAL)));

        assertEquals(List.of(PORTAL),
                jogos.listar(new FiltroJogoDTO("portal 2", null, " ", "2011")));
        assertEquals("GET /jogos?titulo=portal+2&ano=2011", requisicaoRecebida);
    }

    @Test
    void deveEnviarCadaOperacaoDoCatalogo() {
        preparar(200, new Gson().toJson(PORTAL));

        assertEquals(PORTAL, jogos.buscarPorId(5));
        assertEquals("GET /jogos/5", requisicaoRecebida);
        jogos.cadastrar(PORTAL);
        assertEquals("POST /jogos", requisicaoRecebida);
        jogos.alterar(PORTAL);
        assertEquals("PUT /jogos/5", requisicaoRecebida);
        assertEquals(PORTAL, new Gson().fromJson(corpoRecebido, JogoDTO.class));
        jogos.excluir(5);
        assertEquals("DELETE /jogos/5", requisicaoRecebida);
    }

    @Test
    void deveListarItensComOsFiltrosDaBiblioteca() {
        preparar(200, "[{\"id\":1,\"jogo\":{\"id\":5,\"titulo\":\"Portal 2\","
                + "\"genero\":\"Quebra-cabeça\","
                + "\"desenvolvedora\":\"Valve\",\"ano\":2011},\"plataforma\":\"PC\","
                + "\"status\":\"SENDO_JOGADO\",\"tempoJogadoMin\":90,"
                + "\"categoria\":{\"id\":2,\"nome\":\"Coop\"},"
                + "\"nota\":4,\"review\":\"Ótimo.\"}]");

        List<ItemDTO> lista = itens.listar(
                new FiltroItemDTO(Plataforma.PC, "Ação", Status.SENDO_JOGADO, 2));

        assertEquals("GET /itens?plataforma=PC&genero=A%C3%A7%C3%A3o&status=SENDO_JOGADO"
                + "&categoria=2", requisicaoRecebida);
        assertEquals(new ItemDTO(1, PORTAL, Plataforma.PC, Status.SENDO_JOGADO, 90,
                new CategoriaDTO(2, "Coop", null), 4, "Ótimo."), lista.get(0));
        itens.listar(FiltroItemDTO.semFiltro());
        assertEquals("GET /itens", requisicaoRecebida);
    }

    @Test
    void deveEnviarCadaOperacaoDaBiblioteca() {
        preparar(200, "{\"mensagem\":\"ok\"}");

        itens.cadastrar(new NovoItemDTO(5, Plataforma.NINTENDO));
        assertEquals("POST /itens", requisicaoRecebida);
        assertEquals("{\"jogoId\":5,\"plataforma\":\"NINTENDO\"}", corpoRecebido);
        itens.alterar(1, new AlteracaoItemDTO(Status.CONCLUIDO, 30));
        assertEquals("PUT /itens/1", requisicaoRecebida);
        assertEquals("{\"status\":\"CONCLUIDO\",\"minutos\":30}", corpoRecebido);
        itens.aplicarCategoria(1, 3);
        assertEquals("PUT /itens/1/categoria", requisicaoRecebida);
        assertEquals("{\"categoriaId\":3}", corpoRecebido);
        itens.aplicarCategoria(1, null);
        assertEquals("{}", corpoRecebido);
        itens.escreverReview(1, new ReviewDTO(5, "Ótimo."));
        assertEquals("PUT /itens/1/review", requisicaoRecebida);
        assertEquals("{\"nota\":5,\"review\":\"Ótimo.\"}", corpoRecebido);
        itens.excluir(1);
        assertEquals("DELETE /itens/1", requisicaoRecebida);
    }

    @Test
    void deveListarECriarCategorias() {
        preparar(200, "[{\"id\":2,\"nome\":\"Coop\",\"descricao\":\"Com amigos\","
                + "\"jogos\":3},{\"id\":1,\"nome\":\"Difíceis\",\"jogos\":0}]");

        assertEquals(List.of(new ResumoCategoriaDTO(2, "Coop", "Com amigos", 3),
                new ResumoCategoriaDTO(1, "Difíceis", null, 0)), categorias.listar(null));
        assertEquals("GET /categorias", requisicaoRecebida);
        categorias.listar(" difí ");
        assertEquals("GET /categorias?nome=dif%C3%AD", requisicaoRecebida);
        preparar(201, "{\"mensagem\":\"Categoria criada com sucesso!\"}");
        categorias.criar(new NovaCategoriaDTO("Coop", null));
        assertEquals("POST /categorias", requisicaoRecebida);
        assertEquals("{\"nome\":\"Coop\"}", corpoRecebido);
    }

    private void preparar(int novoStatus, String novaResposta) {
        status = novoStatus;
        resposta = novaResposta;
    }

    private void conferirErro(String mensagem) {
        ErroServidorException erro = assertThrows(
                ErroServidorException.class, () -> usuarios.cadastrar(CADASTRO));
        assertEquals(mensagem, erro.getMessage());
    }

    private void responder(HttpExchange troca) throws IOException {
        requisicaoRecebida = troca.getRequestMethod() + " " + troca.getRequestURI();
        credencialRecebida = troca.getRequestHeaders().getFirst("Authorization");
        tipoRecebido = troca.getRequestHeaders().getFirst("Content-Type");
        corpoRecebido = new String(
                troca.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        byte[] bytes = resposta.getBytes(StandardCharsets.UTF_8);
        troca.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        troca.getResponseBody().write(bytes);
        troca.close();
    }
}
