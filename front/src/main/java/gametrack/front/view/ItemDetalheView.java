package gametrack.front.view;

import gametrack.front.cliente.ErroServidorException;
import gametrack.front.cliente.ItemCliente;
import gametrack.front.cliente.NaoAutenticadoException;
import gametrack.front.componentes.BotaoArredondado;
import gametrack.front.componentes.BotaoLink;
import gametrack.front.componentes.Dialogo;
import gametrack.front.componentes.PainelArredondado;
import gametrack.front.componentes.Rotulo;
import gametrack.front.componentes.Tema;
import gametrack.front.dto.ItemDTO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/**
 * Tela I_ItemDetalhe: mostra os dados do jogo e do item, com a categoria, a nota e a review,
 * e leva ao formulário de review. Só um item concluído ou platinado pode receber review
 * (RF012.1); para os outros, a tela mostra a mensagem IE_ReviewStatus.
 *
 * @see RF008.1
 * @see RF012
 * @see RF012.1
 */
public class ItemDetalheView extends JPanel {

    private static final String SEM_CATEGORIA = "Sem categoria";
    private static final String SEM_REVIEW = "Você ainda não escreveu uma review.";
    private static final String ERRO_AO_CARREGAR = "Não foi possível carregar o jogo";
    private static final String NAO_CONCLUIDO = "Jogo ainda não concluído";
    private static final String EXPLICACAO_NAO_CONCLUIDO = "Você só pode escrever uma review"
            + " após concluir o jogo. Se já terminou, atualize o status para “Concluído”"
            + " ou “Platinado” na sua biblioteca.";
    private static final int MARGEM = 24;
    private static final int ESPACO = 16;
    private static final int ESPACO_PEQUENO = 4;
    private static final int ESPACO_BOTOES = 8;
    private static final int PREENCHIMENTO_NOTA = 6;
    private static final int PREENCHIMENTO_NOTA_LATERAL = 12;
    private static final int LINHAS_DADOS = 3;
    private static final int COLUNAS_DADOS = 2;
    private static final float TAMANHO_TITULO = 26f;
    private static final float TAMANHO_SECAO = 15f;
    private static final float TAMANHO_PEQUENO = 12f;
    private static final float TAMANHO_REVIEW = 13f;

    private final ItemCliente itens;
    private final int itemId;
    private final JPanel corpo = painel(new BorderLayout(0, ESPACO));
    private final BotaoLink linkBiblioteca = new BotaoLink("Minha biblioteca");
    private final BotaoArredondado botaoReview =
            new BotaoArredondado("Escrever review", Tema.ROXO);
    private final BotaoArredondado botaoVoltar =
            new BotaoArredondado("Voltar", Tema.FUNDO_BOTAO_SECUNDARIO);
    private ItemDTO item;
    private Consumer<ItemDTO> aoEscreverReview = escolhido -> { };
    private Runnable aoExpirarSessao = () -> { };

    /**
     * Monta a tela e carrega os dados atuais do item.
     *
     * @param itens acesso à biblioteca
     * @param itemId identificador do item
     */
    public ItemDetalheView(ItemCliente itens, int itemId) {
        super(new BorderLayout(0, ESPACO));
        this.itens = itens;
        this.itemId = itemId;
        setBackground(Tema.FUNDO_JANELA);
        setBorder(BorderFactory.createEmptyBorder(MARGEM, MARGEM, MARGEM, MARGEM));
        botaoReview.addActionListener(evento -> escreverReview());
        JPanel conteudo = painel(new BorderLayout(0, ESPACO_PEQUENO));
        conteudo.add(criarTrilha(), BorderLayout.NORTH);
        conteudo.add(corpo, BorderLayout.CENTER);
        add(conteudo, BorderLayout.NORTH);
        JPanel botoes = painel(new BorderLayout(ESPACO_BOTOES, 0));
        botoes.add(botaoVoltar, BorderLayout.WEST);
        botoes.add(botaoReview, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
        recarregar();
    }

    /**
     * Define o que acontece ao clicar em "Voltar" ou em "Minha biblioteca", no alto da tela.
     *
     * @param acao ação a executar
     */
    public void definirAoVoltar(Runnable acao) {
        linkBiblioteca.addActionListener(evento -> acao.run());
        botaoVoltar.addActionListener(evento -> acao.run());
    }

    /**
     * Define o que acontece ao clicar em "Escrever review" num item concluído ou platinado.
     *
     * @param acao recebe os dados atuais do item
     */
    public void definirAoEscreverReview(Consumer<ItemDTO> acao) {
        this.aoEscreverReview = acao;
    }

    /**
     * Define o que acontece quando o servidor não reconhece mais a sessão (RNF007).
     *
     * @param acao ação a executar, como voltar ao login
     */
    public void definirAoExpirarSessao(Runnable acao) {
        this.aoExpirarSessao = acao;
    }

    /** Busca de novo os dados do item, como depois de salvar a review. */
    public void recarregar() {
        botaoReview.setEnabled(false);
        new Tarefa<>(() -> itens.buscarPorId(itemId), this::exibir, this::tratarErro).execute();
    }

    private JPanel criarTrilha() {
        linkBiblioteca.setBorder(BorderFactory.createEmptyBorder());
        linkBiblioteca.setFont(Tema.fonte(Font.PLAIN, TAMANHO_PEQUENO));
        JPanel trilha = painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        trilha.add(linkBiblioteca);
        trilha.add(pequeno(" · Detalhes do jogo"));
        return trilha;
    }

    private void exibir(ItemDTO carregado) {
        this.item = carregado;
        corpo.removeAll();
        corpo.add(new Rotulo(carregado.jogo().titulo(), TAMANHO_TITULO), BorderLayout.NORTH);
        corpo.add(criarDados(carregado), BorderLayout.CENTER);
        corpo.add(criarReview(carregado), BorderLayout.SOUTH);
        botaoReview.setEnabled(true);
        corpo.revalidate();
        corpo.repaint();
    }

    private JPanel criarDados(ItemDTO dados) {
        JPanel grade = painel(new GridLayout(LINHAS_DADOS, COLUNAS_DADOS, ESPACO, ESPACO));
        grade.add(dado("Plataforma", texto(dados.plataforma().rotulo())));
        grade.add(dado("Gênero", texto(dados.jogo().genero())));
        grade.add(dado("Status", LinhaItem.criarSelo(dados.status().rotulo())));
        grade.add(dado("Categoria", texto(dados.categoria() == null
                ? SEM_CATEGORIA : dados.categoria().nome())));
        grade.add(dado("Tempo jogado", texto(TempoJogado.formatar(dados.tempoJogadoMin()))));
        return grade;
    }

    private JPanel criarReview(ItemDTO dados) {
        JPanel titulo = painel(new BorderLayout());
        titulo.add(new Rotulo("Nota e review", TAMANHO_SECAO), BorderLayout.WEST);
        if (dados.nota() != null) {
            titulo.add(criarNota(dados.nota()), BorderLayout.EAST);
        }
        JPanel secao = painel(new BorderLayout(0, ESPACO));
        secao.setBorder(BorderFactory.createEmptyBorder(ESPACO, 0, 0, 0));
        secao.add(titulo, BorderLayout.NORTH);
        secao.add(criarCaixaDaReview(dados.review()), BorderLayout.CENTER);
        return secao;
    }

    private static PainelArredondado criarCaixaDaReview(String review) {
        JTextArea texto = new JTextArea(review == null ? SEM_REVIEW : review);
        texto.setEditable(false);
        texto.setFocusable(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setOpaque(false);
        texto.setForeground(Tema.TEXTO_CELULA);
        texto.setFont(Tema.fonte(Font.PLAIN, TAMANHO_REVIEW));
        PainelArredondado caixa = new PainelArredondado(Tema.FUNDO_CARTAO, Tema.BORDA);
        caixa.setBorder(BorderFactory.createEmptyBorder(ESPACO, ESPACO, ESPACO, ESPACO));
        caixa.add(texto, BorderLayout.CENTER);
        return caixa;
    }

    private static PainelArredondado criarNota(int nota) {
        PainelArredondado selo = new PainelArredondado(Tema.FUNDO_BOTAO_SECUNDARIO,
                Tema.FUNDO_BOTAO_SECUNDARIO);
        selo.setBorder(BorderFactory.createEmptyBorder(
                PREENCHIMENTO_NOTA, PREENCHIMENTO_NOTA_LATERAL,
                PREENCHIMENTO_NOTA, PREENCHIMENTO_NOTA_LATERAL));
        Rotulo texto = new Rotulo(nota + " / 5", Tema.TEXTO_CELULA);
        texto.setFont(Tema.fonte(Font.BOLD, TAMANHO_PEQUENO));
        selo.add(texto, BorderLayout.CENTER);
        return selo;
    }

    private void escreverReview() {
        if (!item.status().permiteReview()) {
            Dialogo.informar(this, NAO_CONCLUIDO, EXPLICACAO_NAO_CONCLUIDO);
            return;
        }
        aoEscreverReview.accept(item);
    }

    private void tratarErro(Throwable causa) {
        if (causa instanceof NaoAutenticadoException) {
            aoExpirarSessao.run();
        } else {
            Dialogo.informar(this, ERRO_AO_CARREGAR,
                    causa instanceof ErroServidorException ? causa.getMessage() : null);
        }
    }

    private static JPanel dado(String rotulo, JComponent valor) {
        JPanel linha = painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linha.add(valor);
        JPanel dado = painel(new BorderLayout(0, ESPACO_PEQUENO));
        dado.add(pequeno(rotulo), BorderLayout.NORTH);
        dado.add(linha, BorderLayout.CENTER);
        return dado;
    }

    private static Rotulo texto(String valor) {
        return new Rotulo(valor, Tema.TEXTO);
    }

    private static Rotulo pequeno(String valor) {
        Rotulo rotulo = new Rotulo(valor, Tema.TEXTO_SECUNDARIO);
        rotulo.setFont(Tema.fonte(Font.PLAIN, TAMANHO_PEQUENO));
        return rotulo;
    }

    private static JPanel painel(java.awt.LayoutManager layout) {
        JPanel painel = new JPanel(layout);
        painel.setOpaque(false);
        return painel;
    }
}
