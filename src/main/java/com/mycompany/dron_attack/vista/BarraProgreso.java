package com.mycompany.dron_attack.vista;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Una barra que solo muestra (no se toca): la energía y el tiempo del turno.
 * Se dibuja a mano para que se vea igual en cualquier computadora
 * (la JProgressBar cambia de aspecto según el sistema).
 *
 * @author dylnr
 */
public class BarraProgreso extends JComponent {
    private int valor;
    private int maximo = 1;
    private String texto = "";
    private Color color = Tema.ACENTO;

    public BarraProgreso() {
        setPreferredSize(new Dimension(200, 22));
        setFont(Tema.NEGRITA);
        setFocusable(false);
    }

    public void setValores(int valor, int maximo, String texto) {
        this.maximo = Math.max(1, maximo);
        this.valor = Math.max(0, Math.min(valor, this.maximo));
        this.texto = texto;
        repaint();
    }

    public void setColor(Color color) {
        this.color = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int arco = h;

        g2.setColor(Tema.CELDA_VACIA);
        g2.fillRoundRect(0, 0, w, h, arco, arco);

        int lleno = (int) Math.round((double) w * valor / maximo);
        if (lleno > 0) {
            g2.setColor(color);
            g2.fillRoundRect(0, 0, Math.max(lleno, arco), h, arco, arco);
        }

        g2.setColor(Tema.TEXTO);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int x = (w - fm.stringWidth(texto)) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(texto, x, y);
        g2.dispose();
    }
}
