package gametrack.front.componentes;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Barra de rolagem fina, sem botões, nas cores do tema.
 */
public class BarraRolagemEscura extends BasicScrollBarUI {

    private static final int LARGURA_BARRA = 10;
    private static final int ARCO = 8;
    private static final int MARGEM_BARRA = 2;
    private static final int PASSO_ROLAGEM = 16;

    private final Color fundo;

    private BarraRolagemEscura(Color fundo) {
        this.fundo = fundo;
    }

    /**
     * Cria um painel de rolagem sem borda, com a barra escura.
     *
     * @param conteudo componente rolado
     * @param fundo cor de fundo do painel e do trilho da barra
     * @return painel de rolagem pronto para ser adicionado à tela
     */
    public static JScrollPane criarPainel(Component conteudo, Color fundo) {
        JScrollPane painel = new JScrollPane(conteudo);
        painel.setBorder(BorderFactory.createEmptyBorder());
        painel.getViewport().setBackground(fundo);
        painel.getVerticalScrollBar().setUI(new BarraRolagemEscura(fundo));
        painel.getVerticalScrollBar().setPreferredSize(new Dimension(LARGURA_BARRA, 0));
        painel.getVerticalScrollBar().setUnitIncrement(PASSO_ROLAGEM);
        return painel;
    }

    @Override
    protected void configureScrollBarColors() {
        thumbColor = Tema.BORDA;
        trackColor = fundo;
    }

    @Override
    protected JButton createDecreaseButton(int orientacao) {
        return botaoInvisivel();
    }

    @Override
    protected JButton createIncreaseButton(int orientacao) {
        return botaoInvisivel();
    }

    @Override
    protected void paintTrack(Graphics grafico, JComponent componente, Rectangle area) {
        grafico.setColor(trackColor);
        grafico.fillRect(area.x, area.y, area.width, area.height);
    }

    @Override
    protected void paintThumb(Graphics grafico, JComponent componente, Rectangle area) {
        Graphics2D g2 = Tema.suavizar(grafico);
        g2.setColor(thumbColor);
        float largura = area.width - 2 * MARGEM_BARRA;
        g2.fill(new RoundRectangle2D.Float(area.x + MARGEM_BARRA, area.y, largura, area.height,
                ARCO, ARCO));
        g2.dispose();
    }

    private JButton botaoInvisivel() {
        JButton botao = new JButton();
        botao.setPreferredSize(new Dimension(0, 0));
        return botao;
    }
}
