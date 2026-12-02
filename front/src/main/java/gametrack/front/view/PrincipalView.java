package gametrack.front.view;

import gametrack.front.cliente.Clientes;
import gametrack.front.dto.Perfil;
import java.awt.CardLayout;
import java.awt.Component;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Reúne as telas e controla a navegação entre elas. Começa no login, que leva ao cadastro de
 * conta e, depois da autenticação, à biblioteca (RF002). Da biblioteca se vai ao catálogo e
 * aos formulários de item; do catálogo, o administrador chega aos formulários de jogo. Se a
 * sessão expirar, volta ao login.
 *
 * @see RF001
 * @see RF002
 * @see RF003
 * @see RF005
 * @see RF007
 * @see RF009
 * @see RNF007
 */
public class PrincipalView extends JPanel {

    private static final String LOGIN = "login";
    private static final String CADASTRO = "cadastro";
    private static final String CATALOGO = "catalogo";
    private static final String BIBLIOTECA = "biblioteca";
    private static final String EDICAO = "edicao";
    private static final String JOGO_CADASTRADO = "Jogo cadastrado com sucesso!";
    private static final String JOGO_ALTERADO = "Jogo alterado com sucesso!";
    private static final String CONTA_CADASTRADA = "Conta cadastrada com sucesso!";
    private static final String SESSAO_EXPIRADA = "Sua sessão expirou. Entre novamente.";
    private static final String SEM_MENSAGEM = " ";

    private final CardLayout layout = new CardLayout();
    private final Clientes clientes;
    private final LoginView login;
    private final CadastroContaView cadastro;
    // Identifica a sessão atual, para que avisos atrasados de uma sessão antiga sejam ignorados.
    private Object sessao;

    /**
     * Monta as telas e exibe o login.
     *
     * @param clientes acesso ao servidor ou aos dados em memória
     */
    public PrincipalView(Clientes clientes) {
        this.clientes = clientes;
        this.login = new LoginView(clientes.sessoes());
        this.cadastro = criarCadastro();
        setLayout(layout);
        add(login, LOGIN);
        add(cadastro, CADASTRO);
        login.definirAoCadastrar(() -> layout.show(this, CADASTRO));
        login.definirAoEntrar(this::abrirSessao);
    }

    private CadastroContaView criarCadastro() {
        CadastroContaView tela = new CadastroContaView(clientes.usuarios());
        tela.definirAoVoltar(() -> layout.show(this, LOGIN));
        tela.definirAoCadastrar(() -> {
            login.exibirSucesso(CONTA_CADASTRADA);
            layout.show(this, LOGIN);
        });
        return tela;
    }

    private void abrirSessao(Perfil perfil) {
        Object atual = new Object();
        sessao = atual;
        Runnable expirar = () -> encerrar(atual);
        // As telas são criadas só agora porque carregam os dados ao serem criadas.
        CatalogoListaView catalogo = new CatalogoListaView(clientes.jogos(), perfil);
        BibliotecaListaView biblioteca = new BibliotecaListaView(clientes.itens());
        configurarCatalogo(catalogo, biblioteca, expirar);
        configurarBiblioteca(biblioteca, catalogo, expirar);
        add(catalogo, CATALOGO);
        add(biblioteca, BIBLIOTECA);
        layout.show(this, BIBLIOTECA);
    }

    private void configurarCatalogo(
            CatalogoListaView catalogo, BibliotecaListaView biblioteca, Runnable expirar) {
        catalogo.definirAoExpirarSessao(expirar);
        catalogo.definirAoAbrirBiblioteca(() -> {
            biblioteca.recarregar();
            layout.show(this, BIBLIOTECA);
        });
        catalogo.definirAoAdicionar(() -> abrirEdicao(JogoFormView.paraCadastro(
                clientes.jogos()), new Retorno(CATALOGO,
                () -> catalogo.recarregar(JOGO_CADASTRADO), expirar)));
        catalogo.definirAoAlterar(jogo -> abrirEdicao(JogoFormView.paraAlteracao(
                clientes.jogos(), jogo.id()), new Retorno(CATALOGO,
                () -> catalogo.recarregar(JOGO_ALTERADO), expirar)));
    }

    private void configurarBiblioteca(
            BibliotecaListaView biblioteca, CatalogoListaView catalogo, Runnable expirar) {
        Retorno aBiblioteca = new Retorno(BIBLIOTECA, biblioteca::recarregar, expirar);
        biblioteca.definirAoExpirarSessao(expirar);
        biblioteca.definirAoAbrirCatalogo(() -> {
            catalogo.recarregar(SEM_MENSAGEM);
            layout.show(this, CATALOGO);
        });
        biblioteca.definirAoAdicionar(() -> abrirEdicao(
                new ItemFormView(clientes.itens(), clientes.jogos()), aBiblioteca));
        biblioteca.definirAoAlterar(item -> abrirEdicao(
                new ItemAlteracaoView(clientes.itens(), item.id()), aBiblioteca));
    }

    private <T extends JComponent & TelaDeEdicao> void abrirEdicao(T tela, Retorno retorno) {
        tela.definirAoCancelar(() -> fechar(tela, retorno.destino()));
        tela.definirAoSalvar(() -> {
            fechar(tela, retorno.destino());
            retorno.aoSalvar().run();
        });
        tela.definirAoExpirarSessao(() -> {
            fechar(tela, retorno.destino());
            retorno.aoExpirar().run();
        });
        add(tela, EDICAO);
        layout.show(this, EDICAO);
    }

    private void fechar(JComponent tela, String destino) {
        // Remover a tela visível faria o CardLayout exibir o login por um instante e limpá-lo.
        layout.show(this, destino);
        remove(tela);
    }

    private void encerrar(Object sessaoQueExpirou) {
        if (sessaoQueExpirou != sessao) {
            return;
        }
        sessao = null;
        login.exibirErro(SESSAO_EXPIRADA);
        layout.show(this, LOGIN);
        for (Component tela : getComponents()) {
            if (tela != login && tela != cadastro) {
                remove(tela);
            }
        }
    }

    /**
     * Para onde voltar ao sair de um formulário.
     *
     * @param destino tela exibida ao sair
     * @param aoSalvar o que fazer depois de gravar, como recarregar a lista
     * @param aoExpirar o que fazer se a sessão expirar
     */
    private record Retorno(String destino, Runnable aoSalvar, Runnable aoExpirar) {
    }
}
