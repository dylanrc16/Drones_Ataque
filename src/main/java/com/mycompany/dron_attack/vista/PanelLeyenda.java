package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * La leyenda de los mapas: qué significa cada color y símbolo.
 * No es un observer: no cambia durante la partida.
 *
 * @author dylnr
 */
public class PanelLeyenda extends JPanel {

    public PanelLeyenda() {
        super(new FlowLayout(FlowLayout.CENTER, 12, 4));
        setBackground(Tema.FONDO);
        setFocusable(false);
        agregar('C', "C", "Cuartel");
        agregar('R', "R", "Radar");
        agregar('T', "T", "Torre");
        agregar('D', "D", "Depósito");
        agregar(VistaJugador.DESTRUIDA, "X", "Destruida");
        agregar(VistaJugador.AGUA, "o", "Vacío");
        agregar(VistaJugador.OCULTA, "?", "Oculta");
    }

    private void agregar(char simbolo, String letra, String nombre) {
        JLabel l = new JLabel(nombre, new Ficha(simbolo, letra), JLabel.LEFT);
        l.setFont(Tema.PEQUENA);
        l.setForeground(Tema.TEXTO_SUAVE);
        add(l);
    }

    /** Un cuadrito del color de la celda, con su letra. */
    private static class Ficha implements Icon {
        private static final int LADO = 18;
        private final char simbolo;
        private final String letra;

        Ficha(char simbolo, String letra) {
            this.simbolo = simbolo;
            this.letra = letra;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Tema.colorCelda(simbolo));
            g2.fillRoundRect(x, y, LADO, LADO, 5, 5);
            g2.setFont(Tema.NEGRITA.deriveFont(12f));
            g2.setColor(simbolo == 'D' ? Tema.FONDO
                    : simbolo == VistaJugador.OCULTA ? Tema.TEXTO_SUAVE : Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(letra, x + (LADO - fm.stringWidth(letra)) / 2,
                    y + (LADO - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return LADO;
        }

        @Override
        public int getIconHeight() {
            return LADO;
        }
    }
}
