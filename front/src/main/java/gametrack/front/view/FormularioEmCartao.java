package gametrack.front.view;

import gametrack.front.cliente.ErroServidorException;
import gametrack.front.cliente.NaoAutenticadoException;
import gametrack.front.componentes.BotaoArredondado;
import gametrack.front.componentes.Dialogo;
import gametrack.front.componentes.PainelArredondado;
import gametrack.front.componentes.Rotulo;
import gametrack.front.componentes.Tema;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Estrutura comum aos formulários largos, com os campos num cartão: botões de cancelar e de
 * confirmar, campos rotulados e o envio ao servidor com os botões desabilitados até a
 * resposta. Cada formulário monta o próprio conteúdo com essas peças.
 *
 * @see RF011
 * @see RF012
 */
abstract class FormularioEmCartao extends JPanel implements TelaDeEdicao {

    static final int ESPACO = 16;
    static final int ESPACO_PEQUENO = 8;
    static final float TAMANHO_TITULO = 24f;
    static final float TAMANHO_SECAO = 15f;
    private static final String MENSAGEM_ERRO = "Erro inesperado!";
    private static final int MARGEM = 24;
    private static final int LARGURA_INICIAL = 100;

    private final BotaoArredondado botaoCancelar =
            new BotaoArredondado("Cancelar", Tema.FUNDO_BOTAO_SECUNDARIO);
    private final BotaoArredondado botaoConfirmar;
    private final String tituloDoErro;
    private Runnable aoSalvar = () -> { };
    private Runnable aoExpirarSessao = () -> { };

    /**
     * Prepara o fundo e os botões.
     *
     * @param confirmar texto do botão que grava
     * @param tituloDoErro título da janela de erro do servidor
     */
    FormularioEmCartao(String confirmar, String tituloDoErro) {
        super(new BorderLayout());
        this.tituloDoErro = tituloDoErro;
        this.botaoConfirmar = new BotaoArredondado(confirmar, Tema.LILAS);
        botaoConfirmar.setForeground(Tema.TEXTO_ESCURO);
        botaoConfirmar.addActionListener(evento -> confirmar());
        setBackground(Tema.FUNDO_JANELA);
        setBorder(BorderFactory.createEmptyBorder(MARGEM, MARGEM, MARGEM, MARGEM));
    }

    @Override
    public void definirAoSalvar(Runnable acao) {
        this.aoSalvar = acao;
    }

    @Override
    public void definirAoCancelar(Runnable acao) {
        botaoCancelar.addActionListener(evento -> acao.run());
    }

    @Override
    public void definirAoExpirarSessao(Runnable acao) {
        this.aoExpirarSessao = acao;
    }

    /** Valida os campos e envia os dados; chamado pelo botão de confirmar. */
    abstract void confirmar();

    /** Cria o cartão com título, aviso à direita e conteúdo. */
    static PainelArredondado cartao(String titulo, String aviso, JComponent conteudo) {
        PainelArredondado cartao = new PainelArredondado(Tema.FUNDO_CARTAO, Tema.BORDA);
        cartao.setBorder(BorderFactory.createEmptyBorder(ESPACO, ESPACO, ESPACO, ESPACO));
        JPanel linha = painel(new BorderLayout());
        linha.add(new Rotulo(titulo, TAMANHO_SECAO), BorderLayout.WEST);
        linha.add(new Rotulo(aviso, Tema.TEXTO_SECUNDARIO), BorderLayout.EAST);
        cartao.add(linha, BorderLayout.NORTH);
        cartao.add(conteudo, BorderLayout.CENTER);
        return cartao;
    }

    /** Cria um campo com o rótulo acima, já com a altura informada. */
    static JPanel campo(String texto, JComponent campo, int altura) {
        JPanel painel = painel(new BorderLayout(0, ESPACO_PEQUENO));
        painel.setBorder(BorderFactory.createEmptyBorder(ESPACO, 0, 0, 0));
        Rotulo rotulo = new Rotulo(texto, Tema.TEXTO_CELULA);
        rotulo.setLabelFor(campo);
        campo.setPreferredSize(new Dimension(LARGURA_INICIAL, altura));
        painel.add(rotulo, BorderLayout.NORTH);
        painel.add(campo, BorderLayout.CENTER);
        return painel;
    }

    /** Cria a linha com Cancelar e o botão de confirmar, alinhada como no protótipo. */
    JPanel botoes(int alinhamento) {
        JPanel botoes = painel(new FlowLayout(alinhamento, 0, 0));
        botoes.add(botaoCancelar);
        botoes.add(Box.createHorizontalStrut(ESPACO_PEQUENO));
        botoes.add(botaoConfirmar);
        return botoes;
    }

    /**
     * Executa a operação no servidor com os botões desabilitados. Se der certo, mostra a
     * mensagem de sucesso e volta à tela anterior.
     */
    <T> void enviar(Supplier<T> operacao, String sucesso) {
        habilitarBotoes(false);
        new Tarefa<>(operacao, resultado -> {
            habilitarBotoes(true);
            Dialogo.informar(this, sucesso);
            aoSalvar.run();
        }, this::tratarErro).execute();
    }

    static JPanel painel(java.awt.LayoutManager layout) {
        JPanel painel = new JPanel(layout);
        painel.setOpaque(false);
        return painel;
    }

    private void habilitarBotoes(boolean habilitar) {
        botaoConfirmar.setEnabled(habilitar);
        botaoCancelar.setEnabled(habilitar);
    }

    private void tratarErro(Throwable causa) {
        habilitarBotoes(true);
        if (causa instanceof NaoAutenticadoException) {
            aoExpirarSessao.run();
        } else {
            Dialogo.informar(this, tituloDoErro, causa instanceof ErroServidorException
                    ? causa.getMessage() : MENSAGEM_ERRO);
        }
    }

    /** Ignora cliques repetidos enquanto a operação anterior não termina. */
    boolean podeConfirmar() {
        return botaoConfirmar.isEnabled();
    }
}
