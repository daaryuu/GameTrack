package gametrack.back;

import com.sun.net.httpserver.HttpServer;
import gametrack.back.config.Configuracao;
import gametrack.back.config.Mensagens;
import gametrack.back.controllers.CategoriaController;
import gametrack.back.controllers.ItemController;
import gametrack.back.controllers.JogoController;
import gametrack.back.controllers.SessaoController;
import gametrack.back.controllers.UsuarioController;
import gametrack.back.repositories.CategoriaRepositoryJdbc;
import gametrack.back.repositories.ItemRepositoryJdbc;
import gametrack.back.repositories.JogoRepositoryJdbc;
import gametrack.back.repositories.UsuarioRepository;
import gametrack.back.repositories.UsuarioRepositoryJdbc;
import gametrack.back.routes.CategoriaRoutes;
import gametrack.back.routes.ItemRoutes;
import gametrack.back.routes.JogoRoutes;
import gametrack.back.routes.SessaoRoutes;
import gametrack.back.routes.UsuarioRoutes;
import gametrack.back.seguranca.BcryptCriptografiaSenha;
import gametrack.back.seguranca.SessoesEmMemoria;
import gametrack.back.seguranca.VerificadorAutenticacao;
import gametrack.back.services.AutenticacaoService;
import gametrack.back.services.CategoriaService;
import gametrack.back.services.ItemService;
import gametrack.back.services.JogoService;
import gametrack.back.services.UsuarioService;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Clock;
import java.util.logging.Logger;

/**
 * Ponto de entrada do servidor do GameTrack. Lê o {@code config.properties}, conecta ao
 * MySQL, monta as camadas (repository, service, controller e rotas) e começa a escutar.
 *
 * @see RF001
 * @see RF002
 * @see RF003
 * @see RF004
 * @see RF007
 * @see RF008
 * @see RF009
 * @see RF010
 * @see RF011
 */
public final class Servidor {

    private static final Logger LOGGER = Logger.getLogger(Servidor.class.getName());
    private static final int FILA_PADRAO = 0;

    private Servidor() {
    }

    /**
     * Inicia o servidor.
     *
     * @param args não utilizado
     * @throws IOException se a porta não puder ser aberta
     * @throws SQLException se não for possível conectar ao banco
     */
    public static void main(String[] args) throws IOException, SQLException {
        Configuracao configuracao = Configuracao.carregar();
        Connection conexao = abrirConexao(configuracao);
        HttpServer servidor = HttpServer.create(
                new InetSocketAddress(configuracao.portaServidor()), FILA_PADRAO);
        SessoesEmMemoria sessoes = new SessoesEmMemoria(
                configuracao.expiracaoDaSessao(), Clock.systemUTC());
        UsuarioService usuarioService = new UsuarioService(
                new UsuarioRepositoryJdbc(conexao), new BcryptCriptografiaSenha());
        usuarioService.garantirAdministrador(configuracao::senhaAdministrador);
        montarRotasDeJogo(conexao, sessoes).registrar(servidor);
        montarRotasDaBiblioteca(conexao, sessoes).registrar(servidor);
        montarRotasDeCategoria(conexao, sessoes).registrar(servidor);
        new UsuarioRoutes(new UsuarioController(usuarioService)).registrar(servidor);
        montarRotasDeSessao(conexao, sessoes).registrar(servidor);
        // Executor padrão: uma requisição por vez, o que protege a conexão JDBC compartilhada.
        servidor.setExecutor(null);
        servidor.start();
        LOGGER.info("Servidor do GameTrack escutando na porta " + configuracao.portaServidor());
    }

    private static Connection abrirConexao(Configuracao configuracao) throws SQLException {
        DriverManager.setLoginTimeout(Mensagens.TIMEOUT_BANCO_SEGUNDOS);
        return DriverManager.getConnection(
                configuracao.urlBanco(), configuracao.usuarioBanco(), configuracao.senhaBanco());
    }

    private static JogoRoutes montarRotasDeJogo(
            Connection conexao, VerificadorAutenticacao verificador) {
        JogoService service = new JogoService(
                new JogoRepositoryJdbc(conexao), new UsuarioRepositoryJdbc(conexao),
                new ItemRepositoryJdbc(conexao));
        return new JogoRoutes(new JogoController(service), verificador);
    }

    private static ItemRoutes montarRotasDaBiblioteca(
            Connection conexao, VerificadorAutenticacao verificador) {
        ItemService service = new ItemService(new ItemRepositoryJdbc(conexao),
                new JogoRepositoryJdbc(conexao), new CategoriaRepositoryJdbc(conexao));
        return new ItemRoutes(new ItemController(service), verificador);
    }

    private static CategoriaRoutes montarRotasDeCategoria(
            Connection conexao, VerificadorAutenticacao verificador) {
        CategoriaService service = new CategoriaService(new CategoriaRepositoryJdbc(conexao));
        return new CategoriaRoutes(new CategoriaController(service), verificador);
    }

    private static SessaoRoutes montarRotasDeSessao(
            Connection conexao, SessoesEmMemoria sessoes) {
        UsuarioRepository repositorio = new UsuarioRepositoryJdbc(conexao);
        AutenticacaoService service = new AutenticacaoService(
                repositorio, new BcryptCriptografiaSenha(), sessoes);
        return new SessaoRoutes(new SessaoController(service));
    }
}
