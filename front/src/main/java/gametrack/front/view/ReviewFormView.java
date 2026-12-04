package gametrack.front.view;

import gametrack.front.cliente.ItemCliente;
import gametrack.front.componentes.AreaTextoComDica;
import gametrack.front.componentes.BotaoLink;
import gametrack.front.componentes.CampoTextoComDica;
import gametrack.front.componentes.Dialogo;
import gametrack.front.componentes.PainelArredondado;
import gametrack.front.componentes.Rotulo;
import gametrack.front.componentes.Tema;
import gametrack.front.dto.ItemDTO;
import gametrack.front.dto.JogoDTO;
import gametrack.front.dto.ReviewDTO;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.OptionalInt;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/**
 * Formulário de review e nota de um item concluído ou platinado (I_ReviewForm). Recusa nota
 * fora de 1 a 5 estrelas (IE_ReviewNota) antes de enviar e, depois de salvar, mostra a
 * mensagem IS_ReviewSalva e volta aos detalhes do item. Se o item já tem review, ela vem
 * preenchida.
 *
 * @see RF012
 * @see RF012.2
 */
public class ReviewFormView extends FormularioEmCartao {

    private static final String REVIEW_SALVA = "Review salva com sucesso!";
    private static final String NOTA_INVALIDA = "Nota inválida";
    private static final String EXPLICACAO_NOTA = "A nota deve estar entre 1 e 5 estrelas.\n"
            + "Escolha uma nota nesse intervalo para salvar sua review.";
    private static final int NOTA_MINIMA = 1;
    private static final int NOTA_MAXIMA = 5;
    private static final int ALTURA_CAMPO = 40;
    private static final int ALTURA_REVIEW = 96;
    private static final float TAMANHO_DICA = 11f;

    private final ItemCliente itens;
    private final int itemId;
    private final CampoTextoComDica campoNota = new CampoTextoComDica("Digite uma nota de 1 a 5");
    private final AreaTextoComDica campoReview = new AreaTextoComDica("O que você achou do jogo?"
            + " Conte sobre a jogabilidade, a história e os seus momentos favoritos.");
    private final BotaoLink linkBiblioteca = new BotaoLink("Voltar à minha biblioteca");

    /**
     * Monta o formulário, preenchido com a review atual do item, se houver.
     *
     * @param itens acesso à biblioteca
     * @param item item concluído ou platinado que recebe a review
     */
    public ReviewFormView(ItemCliente itens, ItemDTO item) {
        super("Salvar review", "Não foi possível salvar a review");
        this.itens = itens;
        this.itemId = item.id();
        if (item.nota() != null) {
            campoNota.setText(String.valueOf(item.nota()));
        }
        campoReview.setText(item.review() == null ? "" : item.review());
        JPanel conteudo = painel(new BorderLayout(0, ESPACO));
        conteudo.add(criarCabecalho(), BorderLayout.NORTH);
        conteudo.add(criarCorpo(item.jogo()), BorderLayout.CENTER);
        conteudo.add(botoes(FlowLayout.RIGHT), BorderLayout.SOUTH);
        add(conteudo, BorderLayout.NORTH);
    }

    /**
     * Define o que acontece ao clicar em "Voltar à minha biblioteca".
     *
     * @param acao ação a executar
     */
    public void definirAoVoltarABiblioteca(Runnable acao) {
        linkBiblioteca.addActionListener(evento -> acao.run());
    }

    private JPanel criarCabecalho() {
        JPanel cabecalho = painel(null);
        cabecalho.setLayout(new BoxLayout(cabecalho, BoxLayout.Y_AXIS));
        // Sem margem interna, para o link ficar alinhado ao título.
        linkBiblioteca.setBorder(BorderFactory.createEmptyBorder());
        linkBiblioteca.setAlignmentX(Component.LEFT_ALIGNMENT);
        Rotulo titulo = new Rotulo("Review e nota", TAMANHO_TITULO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecalho.add(linkBiblioteca);
        cabecalho.add(Box.createVerticalStrut(ESPACO_PEQUENO));
        cabecalho.add(titulo);
        return cabecalho;
    }

    private JPanel criarCorpo(JogoDTO jogo) {
        JPanel corpo = painel(new BorderLayout(0, ESPACO));
        corpo.add(criarCartaoDoJogo(jogo), BorderLayout.NORTH);
        corpo.add(cartao("Sua avaliação", "* Campos obrigatórios", criarCampos()),
                BorderLayout.CENTER);
        return corpo;
    }

    private PainelArredondado criarCartaoDoJogo(JogoDTO jogo) {
        PainelArredondado cartao = new PainelArredondado(Tema.FUNDO_CARTAO, Tema.FUNDO_CARTAO);
        cartao.setLayout(new BorderLayout(0, ESPACO_PEQUENO));
        cartao.setBorder(BorderFactory.createEmptyBorder(ESPACO, ESPACO, ESPACO, ESPACO));
        cartao.add(new Rotulo(jogo.titulo(), TAMANHO_SECAO), BorderLayout.NORTH);
        cartao.add(new Rotulo(jogo.desenvolvedora() + " · " + jogo.ano() + " · "
                + jogo.genero(), Tema.TEXTO_SECUNDARIO), BorderLayout.CENTER);
        return cartao;
    }

    private JPanel criarCampos() {
        Rotulo dica = new Rotulo("1 = não gostei · 5 = excelente", Tema.TEXTO_SECUNDARIO);
        dica.setFont(Tema.fonte(Font.PLAIN, TAMANHO_DICA));
        dica.setBorder(BorderFactory.createEmptyBorder(ESPACO_PEQUENO, 0, 0, 0));
        JPanel nota = painel(new BorderLayout());
        nota.add(campo("Sua nota *", campoNota, ALTURA_CAMPO), BorderLayout.CENTER);
        nota.add(dica, BorderLayout.SOUTH);
        JPanel campos = painel(new BorderLayout());
        campos.add(nota, BorderLayout.NORTH);
        campos.add(campo("Review *", campoReview, ALTURA_REVIEW), BorderLayout.CENTER);
        return campos;
    }

    @Override
    void confirmar() {
        if (!podeConfirmar()) {
            return;
        }
        OptionalInt nota = lerNota();
        if (nota.isEmpty()) {
            Dialogo.informar(this, NOTA_INVALIDA, EXPLICACAO_NOTA);
            return;
        }
        ReviewDTO dados = new ReviewDTO(nota.getAsInt(), campoReview.getText());
        enviar(() -> {
            itens.escreverReview(itemId, dados);
            return dados;
        }, REVIEW_SALVA);
    }

    /** Lê a nota digitada; vazio se não for um número inteiro de 1 a 5 (RF012.2). */
    private OptionalInt lerNota() {
        try {
            int nota = Integer.parseInt(campoNota.getText().trim());
            return nota >= NOTA_MINIMA && nota <= NOTA_MAXIMA
                    ? OptionalInt.of(nota) : OptionalInt.empty();
        } catch (NumberFormatException e) {
            return OptionalInt.empty();
        }
    }
}
