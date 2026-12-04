package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

/**
 * Los colores, letras y bordes de toda la ventana, en un solo lugar.
 * Si se quiere cambiar el estilo, se cambia aquí y lo toman todos los paneles.
 *
 * No se instancia: solo tiene constantes y métodos static.
 *
 * @author dylnr
 */
public final class Tema {
    // fondos
    public static final Color FONDO = new Color(18, 24, 38);
    public static final Color PANEL = new Color(28, 36, 54);
    public static final Color BORDE = new Color(55, 68, 96);

    // textos
    public static final Color TEXTO = new Color(228, 233, 242);
    public static final Color TEXTO_SUAVE = new Color(140, 152, 175);

    // colores con significado
    public static final Color ACENTO = new Color(64, 156, 255);
    public static final Color VERDE = new Color(46, 204, 113);
    public static final Color ROJO = new Color(231, 76, 60);
    public static final Color AMARILLO = new Color(241, 196, 15);

    // celdas de los mapas
    public static final Color CELDA_VACIA = new Color(42, 54, 80);
    public static final Color CELDA_OCULTA = new Color(70, 76, 90);
    public static final Color CELDA_AGUA = new Color(52, 120, 190);
    public static final Color CELDA_RUINA = new Color(84, 38, 34);   //estructura destruida
    public static final Color CUARTEL = new Color(230, 126, 34);
    public static final Color RADAR = new Color(39, 174, 96);
    public static final Color TORRE = new Color(142, 68, 173);
    public static final Color DEPOSITO = new Color(241, 196, 15);

    // letras
    private static final String FAMILIA = "Segoe UI";   //si no existe, Java usa la letra por defecto
    public static final Font NORMAL = new Font(FAMILIA, Font.PLAIN, 14);
    public static final Font NEGRITA = new Font(FAMILIA, Font.BOLD, 14);
    public static final Font PEQUENA = new Font(FAMILIA, Font.PLAIN, 12);
    public static final Font GRANDE = new Font(FAMILIA, Font.BOLD, 22);
    public static final Font TITULO = new Font(FAMILIA, Font.BOLD, 26);

    private Tema() {
    }

    // el color de fondo de cada símbolo de los mapas
    public static Color colorCelda(char simbolo) {
        if (VistaJugador.esDestruida(simbolo)) return CELDA_RUINA;
        switch (simbolo) {
            case VistaJugador.OCULTA: return CELDA_OCULTA;
            case VistaJugador.VACIA: return CELDA_VACIA;
            case VistaJugador.AGUA: return CELDA_AGUA;
            case 'C': return CUARTEL;
            case 'R': return RADAR;
            case 'T': return TORRE;
            case 'D': return DEPOSITO;
            default: return Color.LIGHT_GRAY;
        }
    }

    // un borde con título, del color del tema
    public static Border borde(String titulo) {
        TitledBorder t = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDE), titulo);
        t.setTitleColor(TEXTO_SUAVE);
        t.setTitleFont(NEGRITA);
        return BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(4, 4, 4, 4),
                BorderFactory.createCompoundBorder(t, BorderFactory.createEmptyBorder(4, 6, 6, 6)));
    }

    // fondo de panel y letra clara: lo que comparten todos los paneles
    public static void aplicar(JComponent c) {
        c.setBackground(PANEL);
        c.setForeground(TEXTO);
        c.setFont(NORMAL);
    }

    // las barras de desplazamiento del tema (las de Java por defecto son blancas)
    public static void aplicar(JScrollPane scroll) {
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new BarraOscura());
        scroll.getHorizontalScrollBar().setUI(new BarraOscura());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
    }

    /** Barra de desplazamiento angosta y oscura, sin flechas. */
    private static class BarraOscura extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            trackColor = PANEL;
            thumbColor = BORDE;
        }

        @Override
        protected JButton createDecreaseButton(int orientacion) {
            return sinBoton();
        }

        @Override
        protected JButton createIncreaseButton(int orientacion) {
            return sinBoton();
        }

        private JButton sinBoton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }
}
