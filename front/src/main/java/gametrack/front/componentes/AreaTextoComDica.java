package gametrack.front.componentes;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyboardFocusManager;
import javax.swing.JTextArea;

/**
 * Campo de texto de várias linhas com a mesma aparência de {@link CampoTextoComDica}. A dica
 * fica no alto do campo enquanto ele está vazio, e o Tab passa ao próximo campo em vez de
 * escrever uma tabulação.
 */
public class AreaTextoComDica extends JTextArea {

    private final String dica;

    /**
     * Cria o campo, que quebra as linhas entre palavras.
     *
     * @param dica texto de ajuda exibido quando o campo está vazio
     */
    public AreaTextoComDica(String dica) {
        this.dica = dica;
        EstiloCampo.aplicar(this);
        setLineWrap(true);
        setWrapStyleWord(true);
        setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
        setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
    }

    @Override
    protected void paintComponent(Graphics grafico) {
        EstiloCampo.desenharFundo(this, grafico);
        super.paintComponent(grafico);
        desenharDica(grafico);
        EstiloCampo.desenharContorno(this, grafico);
    }

    private void desenharDica(Graphics grafico) {
        if (getDocument().getLength() > 0) {
            return;
        }
        Graphics2D g2 = Tema.suavizar(grafico);
        g2.setColor(Tema.TEXTO_SECUNDARIO);
        g2.setFont(getFont());
        g2.drawString(dica, getInsets().left, getInsets().top + g2.getFontMetrics().getAscent());
        g2.dispose();
    }
}
