package gametrack.front;

import gametrack.front.cliente.CategoriaClienteFalso;
import gametrack.front.cliente.CategoriaClienteHttp;
import gametrack.front.cliente.Clientes;
import gametrack.front.cliente.ConexaoHttp;
import gametrack.front.cliente.ItemClienteFalso;
import gametrack.front.cliente.ItemClienteHttp;
import gametrack.front.cliente.JogoClienteFalso;
import gametrack.front.cliente.JogoClienteHttp;
import gametrack.front.cliente.SessaoClienteHttp;
import gametrack.front.cliente.UsuarioClienteFalso;
import gametrack.front.cliente.UsuarioClienteHttp;
import gametrack.front.view.PrincipalView;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Ponto de entrada da interface do GameTrack. Abre na tela de login.
 * Sem argumentos, usa contas, jogos e biblioteca em memória. Com o endereço do servidor como
 * primeiro argumento (por exemplo, http://localhost:8080), fala com o servidor de verdade.
 *
 * @see RF002
 */
public final class Aplicacao {

    private static final String TITULO_JANELA = "GameTrack";
    private static final int LARGURA_JANELA = 880;
    private static final int ALTURA_JANELA = 700;
    private static final int LARGURA_MINIMA = 720;
    private static final int ALTURA_MINIMA = 520;

    private Aplicacao() {
    }

    /**
     * Abre a janela na tela de login.
     *
     * @param args opcionalmente, o endereço do servidor
     */
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> criarJanela(args).setVisible(true));
    }

    /**
     * Monta a janela do aplicativo, na tela de login, ainda sem exibi-la. Os testes de
     * validação usam este método para abrir o aplicativo como o usuário o abre.
     *
     * @param args opcionalmente, o endereço do servidor
     * @return janela pronta para ser exibida
     */
    public static JFrame criarJanela(String[] args) {
        return montarJanela(
                args.length > 0 ? criarTelasHttp(args[0]) : criarTelasEmMemoria());
    }

    private static PrincipalView criarTelasHttp(String urlBase) {
        ConexaoHttp conexao = new ConexaoHttp(urlBase);
        return new PrincipalView(new Clientes(new UsuarioClienteHttp(conexao),
                new SessaoClienteHttp(conexao), new JogoClienteHttp(conexao),
                new ItemClienteHttp(conexao), new CategoriaClienteHttp(conexao)));
    }

    private static PrincipalView criarTelasEmMemoria() {
        UsuarioClienteFalso contas = new UsuarioClienteFalso();
        JogoClienteFalso catalogo = new JogoClienteFalso();
        CategoriaClienteFalso categorias = new CategoriaClienteFalso();
        ItemClienteFalso biblioteca = new ItemClienteFalso(catalogo, categorias);
        catalogo.definirVerificacaoDeUso(biblioteca::usaJogo);
        categorias.definirContagem(biblioteca::contarNaCategoria);
        return new PrincipalView(
                new Clientes(contas, contas, catalogo, biblioteca, categorias));
    }

    private static JFrame montarJanela(PrincipalView telas) {
        JFrame janela = new JFrame(TITULO_JANELA);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setContentPane(telas);
        janela.setSize(LARGURA_JANELA, ALTURA_JANELA);
        janela.setMinimumSize(new Dimension(LARGURA_MINIMA, ALTURA_MINIMA));
        janela.setLocationRelativeTo(null);
        return janela;
    }
}
