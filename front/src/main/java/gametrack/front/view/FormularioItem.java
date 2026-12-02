package gametrack.front.view;

import gametrack.front.cliente.ErroServidorException;
import gametrack.front.cliente.NaoAutenticadoException;
import gametrack.front.componentes.BotaoArredondado;
import gametrack.front.componentes.Dialogo;
import gametrack.front.componentes.Rotulo;
import gametrack.front.componentes.Tema;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Estrutura comum aos formulários da biblioteca: título, subtítulo, campos rotulados e os
 * botões de cancelar e confirmar, numa coluna centralizada. Também executa as operações no
 * servidor e trata os erros delas.
 *
 * @see RF007
 * @see RF009
 */
class FormularioItem extends JPanel implements TelaDeEdicao {

    private static final String MENSAGEM_ERRO = "Erro inesperado!";
    private static final int LARGURA = 380;
    private static final int ALTURA_CAMPO = 41;
    private static final int ESPACO = 16;
    private static final int ESPACO_PEQUENO = 8;
    private static final float TAMANHO_TITULO = 26f;

    private final JPanel coluna = new JPanel();
    private final BotaoArredondado botaoCancelar =
            new BotaoArredondado("Cancelar", Tema.FUNDO_BOTAO_SECUNDARIO);
    private final BotaoArredondado botaoConfirmar;
    private final String tituloDoErro;
    private boolean prontoParaConfirmar = true;
    private Runnable aoSalvar = () -> { };
    private Runnable aoExpirarSessao = () -> { };

    FormularioItem(Textos textos) {
        super(new GridBagLayout());
        this.botaoConfirmar = new BotaoArredondado(textos.confirmar(), Tema.ROXO);
        this.tituloDoErro = textos.tituloDoErro();
        setBackground(Tema.FUNDO_LOGIN);
        coluna.setOpaque(false);
        coluna.setLayout(new BoxLayout(coluna, BoxLayout.Y_AXIS));
        coluna.add(new Rotulo(textos.titulo(), TAMANHO_TITULO));
        coluna.add(Box.createVerticalStrut(ESPACO_PEQUENO));
        coluna.add(new Rotulo(textos.subtitulo(), Tema.TEXTO_SECUNDARIO));
        add(coluna);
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

    void adicionar(JComponent componente) {
        coluna.add(Box.createVerticalStrut(ESPACO));
        componente.setAlignmentX(Component.LEFT_ALIGNMENT);
        componente.setMaximumSize(new Dimension(LARGURA, componente.getPreferredSize().height));
        coluna.add(componente);
    }

    void adicionarCampo(String rotulo, JComponent campo) {
        JPanel painel = new JPanel(new BorderLayout(0, ESPACO_PEQUENO));
        painel.setOpaque(false);
        Rotulo texto = new Rotulo(rotulo, Tema.TEXTO_CELULA);
        texto.setLabelFor(campo);
        campo.setPreferredSize(new Dimension(LARGURA, ALTURA_CAMPO));
        painel.add(texto, BorderLayout.NORTH);
        painel.add(campo, BorderLayout.CENTER);
        adicionar(painel);
    }

    /** Acrescenta os botões; deve ser chamado depois dos campos. */
    void adicionarBotoes(Runnable confirmar) {
        botaoConfirmar.addActionListener(evento -> confirmar.run());
        JPanel botoes = new JPanel(new BorderLayout(ESPACO_PEQUENO, 0));
        botoes.setOpaque(false);
        botoes.add(botaoCancelar, BorderLayout.WEST);
        botoes.add(botaoConfirmar, BorderLayout.CENTER);
        botoes.setPreferredSize(new Dimension(LARGURA, ALTURA_CAMPO));
        adicionar(botoes);
    }

    /** Impede confirmar até os dados necessários chegarem, como os do item a alterar. */
    void aguardarDados() {
        prontoParaConfirmar = false;
        botaoConfirmar.setEnabled(false);
    }

    void liberarConfirmacao() {
        prontoParaConfirmar = true;
        botaoConfirmar.setEnabled(true);
    }

    /** Executa a operação no servidor com os botões desabilitados até a resposta. */
    <T> void executar(Supplier<T> operacao, Consumer<T> aoConcluir) {
        habilitarBotoes(false);
        new Tarefa<>(operacao, resultado -> {
            habilitarBotoes(true);
            aoConcluir.accept(resultado);
        }, causa -> {
            habilitarBotoes(true);
            tratarErro(causa);
        }).execute();
    }

    void informarErro(String explicacao) {
        Dialogo.informar(this, tituloDoErro, explicacao);
    }

    /** Mostra a mensagem de sucesso e volta à tela anterior. */
    void concluir(String titulo, String explicacao) {
        Dialogo.informar(this, titulo, explicacao);
        aoSalvar.run();
    }

    private void habilitarBotoes(boolean habilitar) {
        botaoConfirmar.setEnabled(habilitar && prontoParaConfirmar);
        botaoCancelar.setEnabled(habilitar);
    }

    private void tratarErro(Throwable causa) {
        if (causa instanceof NaoAutenticadoException) {
            aoExpirarSessao.run();
        } else {
            informarErro(causa instanceof ErroServidorException
                    ? causa.getMessage() : MENSAGEM_ERRO);
        }
    }

    /**
     * Textos que mudam entre os formulários.
     *
     * @param titulo título da tela
     * @param subtitulo explicação abaixo do título
     * @param confirmar texto do botão que grava
     * @param tituloDoErro título da janela de erro
     */
    record Textos(String titulo, String subtitulo, String confirmar, String tituloDoErro) {
    }
}
