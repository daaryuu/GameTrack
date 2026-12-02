package gametrack.front.view;

import gametrack.front.cliente.CategoriaCliente;
import gametrack.front.cliente.ErroServidorException;
import gametrack.front.cliente.NaoAutenticadoException;
import gametrack.front.componentes.AreaTextoComDica;
import gametrack.front.componentes.BotaoArredondado;
import gametrack.front.componentes.CampoTextoComDica;
import gametrack.front.componentes.Dialogo;
import gametrack.front.componentes.PainelArredondado;
import gametrack.front.componentes.Rotulo;
import gametrack.front.componentes.Tema;
import gametrack.front.dto.NovaCategoriaDTO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Formulário de criação de categoria (I_CategoriaForm). Depois de criar, mostra a mensagem de
 * sucesso (IS_CategoriaCriada) e volta à lista de categorias.
 *
 * @see RF011
 */
public class CategoriaFormView extends JPanel implements TelaDeEdicao {

    private static final String CATEGORIA_CRIADA = "Categoria criada com sucesso!";
    private static final String ERRO_AO_CRIAR = "Não foi possível criar a categoria";
    private static final String MENSAGEM_ERRO = "Erro inesperado!";
    private static final int MARGEM = 24;
    private static final int ESPACO = 16;
    private static final int ESPACO_PEQUENO = 8;
    private static final int ALTURA_CAMPO = 40;
    private static final int ALTURA_DESCRICAO = 72;
    private static final int LARGURA_INICIAL = 100;
    private static final float TAMANHO_TITULO = 24f;
    private static final float TAMANHO_SECAO = 15f;

    private final CategoriaCliente categorias;
    private final CampoTextoComDica campoNome =
            new CampoTextoComDica("Ex.: Para jogar com amigos");
    private final AreaTextoComDica campoDescricao =
            new AreaTextoComDica("Conte quais jogos você quer reunir nesta categoria.");
    private final BotaoArredondado botaoCancelar =
            new BotaoArredondado("Cancelar", Tema.FUNDO_BOTAO_SECUNDARIO);
    private final BotaoArredondado botaoCriar =
            new BotaoArredondado("Criar categoria", Tema.LILAS);
    private Runnable aoSalvar = () -> { };
    private Runnable aoExpirarSessao = () -> { };

    /**
     * Monta o formulário vazio.
     *
     * @param categorias acesso às categorias, no servidor ou em memória
     */
    public CategoriaFormView(CategoriaCliente categorias) {
        super(new BorderLayout());
        this.categorias = categorias;
        setBackground(Tema.FUNDO_JANELA);
        setBorder(BorderFactory.createEmptyBorder(MARGEM, MARGEM, MARGEM, MARGEM));
        botaoCriar.setForeground(Tema.TEXTO_ESCURO);
        botaoCriar.addActionListener(evento -> criar());
        campoNome.addActionListener(evento -> criar());
        add(criarConteudo(), BorderLayout.NORTH);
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

    private JPanel criarConteudo() {
        JPanel conteudo = new JPanel(new BorderLayout(0, ESPACO));
        conteudo.setOpaque(false);
        conteudo.add(new Rotulo("Criar categoria", TAMANHO_TITULO), BorderLayout.NORTH);
        conteudo.add(criarCartao(), BorderLayout.CENTER);
        conteudo.add(criarBotoes(), BorderLayout.SOUTH);
        return conteudo;
    }

    private PainelArredondado criarCartao() {
        PainelArredondado cartao = new PainelArredondado(Tema.FUNDO_CARTAO, Tema.BORDA);
        cartao.setBorder(BorderFactory.createEmptyBorder(ESPACO, ESPACO, ESPACO, ESPACO));
        JPanel titulo = new JPanel(new BorderLayout());
        titulo.setOpaque(false);
        titulo.add(new Rotulo("Informações da categoria", TAMANHO_SECAO), BorderLayout.WEST);
        titulo.add(new Rotulo("* Campo obrigatório", Tema.TEXTO_SECUNDARIO), BorderLayout.EAST);
        JPanel campos = new JPanel();
        campos.setOpaque(false);
        campos.setLayout(new BoxLayout(campos, BoxLayout.Y_AXIS));
        campos.add(criarCampo("Nome da categoria *", campoNome, ALTURA_CAMPO));
        campos.add(criarCampo("Descrição (opcional)", campoDescricao, ALTURA_DESCRICAO));
        cartao.add(titulo, BorderLayout.NORTH);
        cartao.add(campos, BorderLayout.CENTER);
        return cartao;
    }

    private JPanel criarCampo(String texto, JComponent campo, int altura) {
        JPanel painel = new JPanel(new BorderLayout(0, ESPACO_PEQUENO));
        painel.setOpaque(false);
        painel.setBorder(BorderFactory.createEmptyBorder(ESPACO, 0, 0, 0));
        Rotulo rotulo = new Rotulo(texto, Tema.TEXTO_CELULA);
        rotulo.setLabelFor(campo);
        campo.setPreferredSize(new Dimension(LARGURA_INICIAL, altura));
        painel.add(rotulo, BorderLayout.NORTH);
        painel.add(campo, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarBotoes() {
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botoes.setOpaque(false);
        botoes.add(botaoCancelar);
        botoes.add(Box.createHorizontalStrut(ESPACO_PEQUENO));
        botoes.add(botaoCriar);
        return botoes;
    }

    private void criar() {
        if (!botaoCriar.isEnabled()) {
            return;
        }
        NovaCategoriaDTO dados = new NovaCategoriaDTO(campoNome.getText(),
                campoDescricao.getText());
        habilitarBotoes(false);
        new Tarefa<>(() -> {
            categorias.criar(dados);
            return dados;
        }, criada -> {
            habilitarBotoes(true);
            Dialogo.informar(this, CATEGORIA_CRIADA);
            aoSalvar.run();
        }, this::tratarErro).execute();
    }

    private void habilitarBotoes(boolean habilitar) {
        botaoCriar.setEnabled(habilitar);
        botaoCancelar.setEnabled(habilitar);
    }

    private void tratarErro(Throwable causa) {
        habilitarBotoes(true);
        if (causa instanceof NaoAutenticadoException) {
            aoExpirarSessao.run();
        } else {
            Dialogo.informar(this, ERRO_AO_CRIAR, causa instanceof ErroServidorException
                    ? causa.getMessage() : MENSAGEM_ERRO);
        }
    }
}
