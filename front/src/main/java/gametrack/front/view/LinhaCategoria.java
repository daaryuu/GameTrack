package gametrack.front.view;

import gametrack.front.componentes.BotaoLink;
import gametrack.front.componentes.Rotulo;
import gametrack.front.componentes.Tema;
import gametrack.front.dto.ResumoCategoriaDTO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Linha da lista de categorias, com as colunas Categoria, Jogos e Ação. O cabeçalho usa as
 * mesmas larguras, para as colunas ficarem alinhadas.
 *
 * @see RF011
 */
final class LinhaCategoria extends JPanel {

    private static final int LARGURA_JOGOS = 140;
    private static final int LARGURA_ACAO = 110;
    private static final int PREENCHIMENTO_VERTICAL = 10;
    private static final int PREENCHIMENTO_HORIZONTAL = 14;
    private static final int ESPACO_TEXTOS = 4;
    private static final float TAMANHO_NOME = 14f;
    private static final float TAMANHO_PEQUENO = 12f;

    private LinhaCategoria(Color fundo, Colunas colunas) {
        super(new BorderLayout());
        setBackground(fundo);
        setBorder(BorderFactory.createEmptyBorder(PREENCHIMENTO_VERTICAL,
                PREENCHIMENTO_HORIZONTAL, PREENCHIMENTO_VERTICAL, PREENCHIMENTO_HORIZONTAL));
        JPanel direita = painel(null);
        direita.setLayout(new BoxLayout(direita, BoxLayout.X_AXIS));
        direita.add(fixar(colunas.jogos(), LARGURA_JOGOS));
        direita.add(fixar(colunas.acao(), LARGURA_ACAO));
        add(colunas.categoria(), BorderLayout.CENTER);
        add(direita, BorderLayout.EAST);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
        setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    /** Cria o cabeçalho da lista. */
    static LinhaCategoria cabecalho() {
        Rotulo acao = pequeno("Ação");
        acao.setHorizontalAlignment(SwingConstants.RIGHT);
        return new LinhaCategoria(Tema.CABECALHO_TABELA,
                new Colunas(pequeno("Categoria"), pequeno("Jogos"), acao));
    }

    /** Cria a linha de uma categoria; o fundo alterna entre as linhas. */
    static LinhaCategoria de(ResumoCategoriaDTO categoria, boolean clara,
            Consumer<ResumoCategoriaDTO> verJogos) {
        BotaoLink ver = new BotaoLink("Ver jogos");
        ver.addActionListener(evento -> verJogos.accept(categoria));
        JPanel acao = painel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        acao.add(ver);
        Rotulo jogos = new Rotulo(contarJogos(categoria.jogos()), Tema.TEXTO_CELULA);
        return new LinhaCategoria(clara ? Tema.LINHA_CLARA : Tema.LINHA_ESCURA,
                new Colunas(criarTextos(categoria), jogos, acao));
    }

    /** Escreve a quantidade como na lista: "Nenhum jogo", "1 jogo" ou "8 jogos". */
    static String contarJogos(int quantidade) {
        return switch (quantidade) {
            case 0 -> "Nenhum jogo";
            case 1 -> "1 jogo";
            default -> quantidade + " jogos";
        };
    }

    private static JPanel criarTextos(ResumoCategoriaDTO categoria) {
        JPanel textos = painel(null);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(new Rotulo(categoria.nome(), TAMANHO_NOME));
        if (categoria.descricao() != null) {
            textos.add(Box.createVerticalStrut(ESPACO_TEXTOS));
            textos.add(pequeno(categoria.descricao()));
        }
        return textos;
    }

    private static Rotulo pequeno(String texto) {
        Rotulo rotulo = new Rotulo(texto, Tema.TEXTO_SECUNDARIO);
        rotulo.setFont(Tema.fonte(Font.PLAIN, TAMANHO_PEQUENO));
        return rotulo;
    }

    private static JComponent fixar(JComponent componente, int largura) {
        Dimension tamanho = new Dimension(largura, componente.getPreferredSize().height);
        componente.setPreferredSize(tamanho);
        componente.setMaximumSize(tamanho);
        return componente;
    }

    private static JPanel painel(java.awt.LayoutManager layout) {
        JPanel painel = new JPanel(layout);
        painel.setOpaque(false);
        return painel;
    }

    /**
     * Conteúdo das três colunas de uma linha.
     *
     * @param categoria nome e descrição, ou o título da coluna
     * @param jogos quantidade de jogos, ou o título da coluna
     * @param acao link de ver os jogos, ou o título da coluna
     */
    private record Colunas(JComponent categoria, JComponent jogos, JComponent acao) {
    }
}
