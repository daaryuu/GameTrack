package gametrack.front.view;

import gametrack.front.cliente.Clientes;
import gametrack.front.dto.ItemDTO;
import gametrack.front.dto.Perfil;
import java.awt.CardLayout;
import java.awt.Component;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Reúne as telas e controla a navegação entre elas. Começa no login, que leva ao cadastro de
 * conta e, depois da autenticação, à biblioteca (RF002). Da biblioteca se vai ao catálogo e
 * aos formulários de item e às categorias, que levam ao formulário de categoria e de volta à
 * biblioteca, já filtrada, e aos detalhes de cada jogo, que levam ao formulário de review; do
 * catálogo, o administrador chega aos formulários de jogo. Se o usuário clicar em "Sair" ou
 * a sessão expirar, volta ao login.
 *
 * @see RF001
 * @see RF002
 * @see RF003
 * @see RF005
 * @see RF007
 * @see RF009
 * @see RF011
 * @see RF012
 * @see RNF007
 */
public class PrincipalView extends JPanel {

    private static final String LOGIN = "login";
    private static final String CADASTRO = "cadastro";
    private static final String CATALOGO = "catalogo";
    private static final String BIBLIOTECA = "biblioteca";
    private static final String CATEGORIAS = "categorias";
    private static final String EDICAO = "edicao";
    private static final String DETALHE = "detalhe";
    private static final String JOGO_CADASTRADO = "Jogo cadastrado com sucesso!";
    private static final String JOGO_ALTERADO = "Jogo alterado com sucesso!";
    private static final String CONTA_CADASTRADA = "Conta cadastrada com sucesso!";
    private static final String SESSAO_EXPIRADA = "Sua sessão expirou. Entre novamente.";
    private static final String SAIU = "Você saiu da sua conta.";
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
        Telas telas = new Telas(new CatalogoListaView(clientes.jogos(), perfil),
                new BibliotecaListaView(clientes.itens(), clientes.categorias()),
                new CategoriaListaView(clientes.categorias()));
        configurarCatalogo(telas, expirar);
        configurarBiblioteca(telas, expirar);
        configurarCategorias(telas, expirar);
        Runnable sair = () -> sair(atual);
        telas.catalogo().definirAoSair(sair);
        telas.biblioteca().definirAoSair(sair);
        add(telas.catalogo(), CATALOGO);
        add(telas.biblioteca(), BIBLIOTECA);
        add(telas.categorias(), CATEGORIAS);
        layout.show(this, BIBLIOTECA);
    }

    private void configurarCatalogo(Telas telas, Runnable expirar) {
        CatalogoListaView catalogo = telas.catalogo();
        catalogo.definirAoExpirarSessao(expirar);
        catalogo.definirAoAbrirBiblioteca(() -> {
            telas.biblioteca().recarregar();
            layout.show(this, BIBLIOTECA);
        });
        catalogo.definirAoAdicionar(() -> abrirEdicao(JogoFormView.paraCadastro(
                clientes.jogos()), new Retorno(CATALOGO,
                () -> catalogo.recarregar(JOGO_CADASTRADO), expirar)));
        catalogo.definirAoAlterar(jogo -> abrirEdicao(JogoFormView.paraAlteracao(
                clientes.jogos(), jogo.id()), new Retorno(CATALOGO,
                () -> catalogo.recarregar(JOGO_ALTERADO), expirar)));
    }

    private void configurarBiblioteca(Telas telas, Runnable expirar) {
        BibliotecaListaView biblioteca = telas.biblioteca();
        Retorno aBiblioteca = new Retorno(BIBLIOTECA, biblioteca::recarregar, expirar);
        biblioteca.definirAoExpirarSessao(expirar);
        biblioteca.definirAoAbrirCatalogo(() -> {
            telas.catalogo().recarregar(SEM_MENSAGEM);
            layout.show(this, CATALOGO);
        });
        biblioteca.definirAoAbrirCategorias(() -> {
            telas.categorias().recarregar();
            layout.show(this, CATEGORIAS);
        });
        biblioteca.definirAoAdicionar(() -> abrirEdicao(
                new ItemFormView(clientes.itens(), clientes.jogos()), aBiblioteca));
        biblioteca.definirAoAlterar(item -> abrirEdicao(new ItemAlteracaoView(
                clientes.itens(), clientes.categorias(), item.id()), aBiblioteca));
        biblioteca.definirAoVerDetalhes(item -> abrirDetalhe(telas, item, expirar));
    }

    private void abrirDetalhe(Telas telas, ItemDTO item, Runnable expirar) {
        ItemDetalheView detalhe = new ItemDetalheView(clientes.itens(), item.id());
        Runnable voltar = () -> {
            fechar(detalhe, BIBLIOTECA);
            telas.biblioteca().recarregar();
        };
        detalhe.definirAoVoltar(voltar);
        detalhe.definirAoExpirarSessao(expirar);
        detalhe.definirAoEscreverReview(
                dados -> abrirReview(detalhe, dados, new Saida(voltar, expirar)));
        add(detalhe, DETALHE);
        layout.show(this, DETALHE);
    }

    private void abrirReview(ItemDetalheView detalhe, ItemDTO item, Saida saida) {
        ReviewFormView formulario = new ReviewFormView(clientes.itens(), item);
        formulario.definirAoVoltarABiblioteca(() -> {
            // A volta mostra a biblioteca e tira os detalhes; o formulário sai em seguida.
            saida.voltar().run();
            remove(formulario);
        });
        abrirEdicao(formulario, new Retorno(DETALHE, detalhe::recarregar, saida.expirar()));
    }

    private void configurarCategorias(Telas telas, Runnable expirar) {
        CategoriaListaView categorias = telas.categorias();
        categorias.definirAoExpirarSessao(expirar);
        categorias.definirAoAbrirBiblioteca(() -> {
            telas.biblioteca().recarregar();
            layout.show(this, BIBLIOTECA);
        });
        categorias.definirAoVerJogos(categoria -> {
            telas.biblioteca().mostrarCategoria(categoria.id());
            layout.show(this, BIBLIOTECA);
        });
        categorias.definirAoCriar(() -> abrirEdicao(new CategoriaFormView(
                clientes.categorias()), new Retorno(CATEGORIAS, categorias::recarregar, expirar)));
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
        voltarAoLogin();
        login.exibirErro(SESSAO_EXPIRADA);
    }

    private void sair(Object sessaoQueSaiu) {
        if (sessaoQueSaiu != sessao) {
            return;
        }
        // Ignora os avisos que ainda chegarem desta sessão, como o de expirar.
        sessao = null;
        // O login só volta depois da resposta, para um novo login não usar o token antigo.
        new Tarefa<>(() -> {
            clientes.sessoes().encerrar();
            return sessaoQueSaiu;
        }, saiu -> concluirSaida(), falha -> concluirSaida()).execute();
    }

    private void concluirSaida() {
        voltarAoLogin();
        login.exibirSucesso(SAIU);
    }

    private void voltarAoLogin() {
        sessao = null;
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

    /**
     * Telas de uma sessão, que navegam umas para as outras.
     *
     * @param catalogo catálogo de jogos
     * @param biblioteca biblioteca do usuário
     * @param categorias categorias do usuário
     */
    private record Telas(CatalogoListaView catalogo, BibliotecaListaView biblioteca,
            CategoriaListaView categorias) {
    }

    /**
     * Saídas dos detalhes de um item, também usadas pelo formulário de review.
     *
     * @param voltar volta à biblioteca, tirando os detalhes
     * @param expirar o que fazer se a sessão expirar
     */
    private record Saida(Runnable voltar, Runnable expirar) {
    }
}
