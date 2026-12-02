package gametrack.front.componentes;

import gametrack.front.dto.JogoDTO;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Campo de texto que sugere jogos do catálogo enquanto o usuário digita. Só vale o jogo
 * escolhido na lista, para que todo item da biblioteca tenha um jogo do catálogo (RF007.1).
 * As setas percorrem as sugestões, e Enter escolhe a marcada.
 *
 * @see RF007.1
 */
public class CampoBuscaJogo extends CampoTextoComDica {

    private static final int MAXIMO_SUGESTOES = 8;
    private static final int ALTURA_SUGESTAO = 30;
    private static final float TAMANHO_FONTE = 13f;

    private final DefaultListModel<JogoDTO> sugestoes = new DefaultListModel<>();
    private final JList<JogoDTO> lista = new JList<>(sugestoes);
    private final JPopupMenu janela = new JPopupMenu();
    private List<JogoDTO> catalogo = List.of();
    private JogoDTO escolhido;
    private boolean preenchendo;

    /**
     * Cria o campo, ainda sem jogos para sugerir.
     *
     * @param dica texto de ajuda exibido quando o campo está vazio
     */
    public CampoBuscaJogo(String dica) {
        super(dica);
        configurarLista();
        getDocument().addDocumentListener(new AoDigitar());
        addKeyListener(new Navegacao());
    }

    /**
     * Define os jogos que podem ser sugeridos.
     *
     * @param jogos jogos do catálogo
     */
    public void definirCatalogo(List<JogoDTO> jogos) {
        this.catalogo = List.copyOf(jogos);
    }

    /**
     * Retorna o jogo escolhido na lista.
     *
     * @return jogo escolhido, ou nulo se o texto não corresponde a uma escolha
     */
    public JogoDTO jogoEscolhido() {
        return escolhido;
    }

    private void configurarLista() {
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setBackground(Tema.FUNDO_CARTAO);
        lista.setForeground(Tema.TEXTO);
        lista.setSelectionBackground(Tema.SELECAO);
        lista.setSelectionForeground(Tema.TEXTO);
        lista.setFont(Tema.fonte(Font.PLAIN, TAMANHO_FONTE));
        lista.setFixedCellHeight(ALTURA_SUGESTAO);
        lista.setCellRenderer((lst, jogo, indice, marcado, foco) ->
                rotuloDaSugestao(jogo, marcado));
        lista.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                escolher(lista.getSelectedValue());
            }
        });
        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        janela.setBorder(BorderFactory.createLineBorder(Tema.BORDA));
        janela.setFocusable(false);
        janela.add(rolagem);
    }

    private Rotulo rotuloDaSugestao(JogoDTO jogo, boolean marcado) {
        Rotulo rotulo = new Rotulo(jogo.titulo() + " · " + jogo.ano(), Tema.TEXTO);
        rotulo.setFont(lista.getFont());
        rotulo.setOpaque(true);
        rotulo.setBackground(marcado ? Tema.SELECAO : Tema.FUNDO_CARTAO);
        rotulo.setBorder(BorderFactory.createEmptyBorder(0, ALTURA_SUGESTAO / 2, 0, 0));
        return rotulo;
    }

    private void atualizarSugestoes() {
        escolhido = null;
        String busca = getText().trim().toLowerCase(Locale.ROOT);
        sugestoes.clear();
        if (!busca.isEmpty()) {
            catalogo.stream()
                    .filter(jogo -> jogo.titulo().toLowerCase(Locale.ROOT).contains(busca))
                    .limit(MAXIMO_SUGESTOES)
                    .forEach(sugestoes::addElement);
        }
        exibirSugestoes();
    }

    private void exibirSugestoes() {
        if (sugestoes.isEmpty() || !isShowing()) {
            janela.setVisible(false);
            return;
        }
        lista.setSelectedIndex(0);
        janela.setPopupSize(new Dimension(getWidth(), sugestoes.size() * ALTURA_SUGESTAO + 2));
        janela.show(this, 0, getHeight());
        requestFocusInWindow();
    }

    private void escolher(JogoDTO jogo) {
        if (jogo == null) {
            return;
        }
        preenchendo = true;
        setText(jogo.titulo());
        preenchendo = false;
        escolhido = jogo;
        janela.setVisible(false);
    }

    /** Refaz as sugestões a cada mudança feita pelo usuário no texto. */
    private class AoDigitar implements DocumentListener {

        @Override
        public void insertUpdate(DocumentEvent evento) {
            aoMudar();
        }

        @Override
        public void removeUpdate(DocumentEvent evento) {
            aoMudar();
        }

        @Override
        public void changedUpdate(DocumentEvent evento) {
            aoMudar();
        }

        private void aoMudar() {
            if (!preenchendo) {
                atualizarSugestoes();
            }
        }
    }

    /** Percorre as sugestões pelo teclado. */
    private class Navegacao extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent evento) {
            if (!janela.isVisible()) {
                return;
            }
            int marcada = lista.getSelectedIndex();
            switch (evento.getKeyCode()) {
                case KeyEvent.VK_DOWN -> lista.setSelectedIndex(
                        Math.min(marcada + 1, sugestoes.size() - 1));
                case KeyEvent.VK_UP -> lista.setSelectedIndex(Math.max(marcada - 1, 0));
                case KeyEvent.VK_ENTER -> escolher(lista.getSelectedValue());
                case KeyEvent.VK_ESCAPE -> janela.setVisible(false);
                default -> {
                    return;
                }
            }
            evento.consume();
        }
    }
}
