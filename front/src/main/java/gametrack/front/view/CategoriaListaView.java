package gametrack.front.view;

import gametrack.front.cliente.CategoriaCliente;
import gametrack.front.cliente.ErroServidorException;
import gametrack.front.cliente.NaoAutenticadoException;
import gametrack.front.componentes.BarraRolagemEscura;
import gametrack.front.componentes.BotaoArredondado;
import gametrack.front.componentes.CampoTextoComDica;
import gametrack.front.componentes.Dialogo;
import gametrack.front.componentes.PainelArredondado;
import gametrack.front.componentes.Rotulo;
import gametrack.front.componentes.Tema;
import gametrack.front.dto.ResumoCategoriaDTO;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/**
 * Tela I_Categorias: lista as categorias do usuário com a quantidade de jogos de cada uma,
 * busca pelo nome e dá acesso à criação de categoria e aos jogos de cada uma.
 *
 * @see RF011
 */
public class CategoriaListaView extends JPanel {

    private static final String NENHUMA_CRIADA = "Você ainda não criou nenhuma categoria.";
    private static final String NENHUMA_ENCONTRADA = "Nenhuma categoria encontrada.";
    private static final String ERRO_AO_CARREGAR = "Não foi possível carregar as categorias";
    private static final int MARGEM = 24;
    private static final int ESPACO = 16;
    private static final int ESPACO_PEQUENO = 8;
    private static final float TAMANHO_TITULO = 26f;
    private static final float TAMANHO_SECAO = 14f;

    private final CategoriaCliente categorias;
    private final CampoTextoComDica campoBusca =
            new CampoTextoComDica("Digite o nome da categoria");
    private final BotaoArredondado botaoBuscar =
            new BotaoArredondado("Buscar", Tema.FUNDO_BOTAO_SECUNDARIO);
    private final BotaoArredondado botaoBiblioteca =
            new BotaoArredondado("Minha biblioteca", Tema.FUNDO_BOTAO_SECUNDARIO);
    private final BotaoArredondado botaoNova = new BotaoArredondado("Nova categoria", Tema.LILAS);
    private final Rotulo contagem = new Rotulo(" ", TAMANHO_SECAO);
    private final JPanel lista = new JPanel();
    private Consumer<ResumoCategoriaDTO> aoVerJogos = categoria -> { };
    private Runnable aoExpirarSessao = () -> { };

    /**
     * Cria a tela e já carrega todas as categorias do usuário.
     *
     * @param categorias acesso às categorias, no servidor ou em memória
     */
    public CategoriaListaView(CategoriaCliente categorias) {
        super(new BorderLayout(0, ESPACO));
        this.categorias = categorias;
        setBackground(Tema.FUNDO_JANELA);
        setBorder(BorderFactory.createEmptyBorder(MARGEM, MARGEM, MARGEM, MARGEM));
        botaoNova.setForeground(Tema.TEXTO_ESCURO);
        botaoBuscar.addActionListener(evento -> buscar());
        campoBusca.addActionListener(evento -> buscar());
        add(criarTopo(), BorderLayout.NORTH);
        add(criarCorpo(), BorderLayout.CENTER);
        recarregar();
    }

    /**
     * Define o que acontece ao clicar em "Minha biblioteca".
     *
     * @param acao ação a executar
     */
    public void definirAoAbrirBiblioteca(Runnable acao) {
        botaoBiblioteca.addActionListener(evento -> acao.run());
    }

    /**
     * Define o que acontece ao clicar em "Nova categoria".
     *
     * @param acao ação a executar
     */
    public void definirAoCriar(Runnable acao) {
        botaoNova.addActionListener(evento -> acao.run());
    }

    /**
     * Define o que acontece ao clicar em "Ver jogos" de uma categoria.
     *
     * @param acao recebe a categoria da linha clicada
     */
    public void definirAoVerJogos(Consumer<ResumoCategoriaDTO> acao) {
        this.aoVerJogos = acao;
    }

    /**
     * Define o que acontece quando o servidor não reconhece mais a sessão (RNF007).
     *
     * @param acao ação a executar, como voltar ao login
     */
    public void definirAoExpirarSessao(Runnable acao) {
        this.aoExpirarSessao = acao;
    }

    /** Limpa a busca e carrega de novo todas as categorias. */
    public void recarregar() {
        campoBusca.setText("");
        buscar();
    }

    private JPanel criarTopo() {
        JPanel botoes = painel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        botoes.add(botaoBiblioteca);
        botoes.add(Box.createHorizontalStrut(ESPACO_PEQUENO));
        botoes.add(botaoNova);
        JPanel cabecalho = painel(new BorderLayout());
        cabecalho.add(new Rotulo("Minhas categorias", TAMANHO_TITULO), BorderLayout.WEST);
        cabecalho.add(botoes, BorderLayout.EAST);
        JPanel topo = painel(new BorderLayout(0, ESPACO));
        topo.add(cabecalho, BorderLayout.NORTH);
        topo.add(criarBusca(), BorderLayout.CENTER);
        return topo;
    }

    private PainelArredondado criarBusca() {
        JPanel linha = painel(new BorderLayout(ESPACO_PEQUENO, 0));
        linha.add(campoBusca, BorderLayout.CENTER);
        linha.add(botaoBuscar, BorderLayout.EAST);
        Rotulo rotulo = new Rotulo("Buscar categoria", Tema.TEXTO_CELULA);
        rotulo.setLabelFor(campoBusca);
        PainelArredondado cartao = new PainelArredondado(Tema.FUNDO_CARTAO, Tema.FUNDO_CARTAO);
        cartao.setLayout(new BorderLayout(0, ESPACO_PEQUENO));
        cartao.setBorder(BorderFactory.createEmptyBorder(ESPACO, ESPACO, ESPACO, ESPACO));
        cartao.add(rotulo, BorderLayout.NORTH);
        cartao.add(linha, BorderLayout.CENTER);
        return cartao;
    }

    private JPanel criarCorpo() {
        lista.setBackground(Tema.LINHA_ESCURA);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        JPanel conteudo = painel(new BorderLayout());
        conteudo.add(lista, BorderLayout.NORTH);
        PainelArredondado tabela = new PainelArredondado(Tema.LINHA_ESCURA, Tema.BORDA);
        tabela.add(BarraRolagemEscura.criarPainel(conteudo, Tema.LINHA_ESCURA),
                BorderLayout.CENTER);
        JPanel corpo = painel(new BorderLayout(0, ESPACO));
        corpo.add(contagem, BorderLayout.NORTH);
        corpo.add(tabela, BorderLayout.CENTER);
        return corpo;
    }

    private void buscar() {
        String nome = campoBusca.getText().trim();
        botaoBuscar.setEnabled(false);
        new Tarefa<>(() -> categorias.listar(nome), encontradas -> {
            botaoBuscar.setEnabled(true);
            exibir(encontradas, nome.isEmpty());
        }, causa -> {
            botaoBuscar.setEnabled(true);
            tratarErro(causa);
        }).execute();
    }

    private void exibir(List<ResumoCategoriaDTO> encontradas, boolean todas) {
        lista.removeAll();
        lista.add(LinhaCategoria.cabecalho());
        for (int posicao = 0; posicao < encontradas.size(); posicao++) {
            lista.add(LinhaCategoria.de(encontradas.get(posicao), posicao % 2 == 1, aoVerJogos));
        }
        if (encontradas.isEmpty()) {
            Rotulo vazio = new Rotulo(todas ? NENHUMA_CRIADA : NENHUMA_ENCONTRADA, Tema.TEXTO);
            vazio.setBorder(BorderFactory.createEmptyBorder(ESPACO, ESPACO, ESPACO, ESPACO));
            vazio.setAlignmentX(Component.LEFT_ALIGNMENT);
            lista.add(vazio);
        }
        contagem.setText(descreverContagem(encontradas.size(), todas));
        lista.revalidate();
        lista.repaint();
    }

    private static String descreverContagem(int quantidade, boolean todas) {
        String categorias = quantidade == 1 ? "1 categoria" : quantidade + " categorias";
        if (todas) {
            return categorias + (quantidade == 1 ? " criada por você" : " criadas por você");
        }
        return categorias + (quantidade == 1 ? " encontrada" : " encontradas");
    }

    private void tratarErro(Throwable causa) {
        if (causa instanceof NaoAutenticadoException) {
            aoExpirarSessao.run();
        } else {
            Dialogo.informar(this, ERRO_AO_CARREGAR,
                    causa instanceof ErroServidorException ? causa.getMessage() : null);
        }
    }

    private static JPanel painel(java.awt.LayoutManager layout) {
        JPanel painel = new JPanel(layout);
        painel.setOpaque(false);
        return painel;
    }
}
