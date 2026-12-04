package gametrack.front.view;

import gametrack.front.componentes.BotaoArredondado;
import gametrack.front.componentes.PainelArredondado;
import gametrack.front.componentes.Rotulo;
import gametrack.front.componentes.Tema;
import gametrack.front.dto.ItemDTO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/**
 * Linha da lista da biblioteca: título, plataforma e gênero do jogo, o status e as ações do
 * item.
 *
 * @see RF008.1
 */
class LinhaItem extends JPanel {

    private static final int ALTURA = 56;
    private static final int ESPACO = 8;
    private static final int PREENCHIMENTO_SELO = 4;
    private static final float TAMANHO_TITULO = 14f;
    private static final float TAMANHO_SELO = 11f;
    private static final float TAMANHO_BOTAO = 12f;
    private static final int PREENCHIMENTO_BOTAO_VERTICAL = 6;
    private static final int PREENCHIMENTO_BOTAO_HORIZONTAL = 10;

    LinhaItem(ItemDTO item, Acoes acoes) {
        super(new BorderLayout());
        setOpaque(false);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, ALTURA));
        add(criarTextos(item), BorderLayout.CENTER);
        add(criarAcoes(item, acoes), BorderLayout.EAST);
    }

    private JPanel criarTextos(ItemDTO item) {
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(Box.createVerticalGlue());
        textos.add(new Rotulo(item.jogo().titulo(), TAMANHO_TITULO));
        textos.add(Box.createVerticalStrut(PREENCHIMENTO_SELO));
        textos.add(new Rotulo(item.plataforma().rotulo() + " · " + item.jogo().genero(),
                Tema.TEXTO_SECUNDARIO));
        textos.add(Box.createVerticalGlue());
        return textos;
    }

    private JPanel criarAcoes(ItemDTO item, Acoes acoes) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT, ESPACO, ESPACO));
        painel.setOpaque(false);
        painel.add(criarSelo(item.status().rotulo()));
        BotaoArredondado detalhes = botao("Detalhes", Tema.FUNDO_BOTAO_SECUNDARIO,
                () -> acoes.detalhes().accept(item));
        detalhes.setForeground(Tema.LINK);
        painel.add(detalhes);
        painel.add(botao("Alterar jogo", Tema.FUNDO_BOTAO_SECUNDARIO, () -> acoes.alterar()
                .accept(item)));
        painel.add(botao("X", Tema.PERIGO, () -> acoes.excluir().accept(item)));
        return painel;
    }

    /** Cria o selo com o status do item, também usado nos detalhes. */
    static PainelArredondado criarSelo(String texto) {
        PainelArredondado selo = new PainelArredondado(Tema.FUNDO_CARTAO, Tema.BORDA);
        Rotulo rotulo = new Rotulo(texto, Tema.TEXTO_CELULA);
        rotulo.setFont(Tema.fonte(Font.PLAIN, TAMANHO_SELO));
        selo.setBorder(BorderFactory.createEmptyBorder(PREENCHIMENTO_SELO, ESPACO,
                PREENCHIMENTO_SELO, ESPACO));
        selo.add(rotulo, BorderLayout.CENTER);
        return selo;
    }

    private BotaoArredondado botao(String texto, Color cor, Runnable acao) {
        BotaoArredondado botao = new BotaoArredondado(texto, cor);
        botao.setFont(Tema.fonte(Font.PLAIN, TAMANHO_BOTAO));
        botao.setBorder(BorderFactory.createEmptyBorder(
                PREENCHIMENTO_BOTAO_VERTICAL, PREENCHIMENTO_BOTAO_HORIZONTAL,
                PREENCHIMENTO_BOTAO_VERTICAL, PREENCHIMENTO_BOTAO_HORIZONTAL));
        botao.addActionListener(evento -> acao.run());
        return botao;
    }

    /**
     * Ações de cada linha.
     *
     * @param detalhes mostra os dados do item
     * @param alterar abre a alteração do item
     * @param excluir exclui o item, depois de confirmar
     */
    record Acoes(Consumer<ItemDTO> detalhes, Consumer<ItemDTO> alterar,
            Consumer<ItemDTO> excluir) {
    }
}
