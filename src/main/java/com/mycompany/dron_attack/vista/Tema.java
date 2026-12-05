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
    // Estilo militar: fondo gris oliva, el verde solo como acento y un color por estructura
    // para que se distingan de un vistazo. Alertas en naranja, esquinas rectas.

    // fondos
    public static final Color FONDO = new Color(22, 25, 22);
    public static final Color PANEL = new Color(28, 32, 28);
    public static final Color BORDE = new Color(54, 60, 54);

    // textos
    public static final Color TEXTO = new Color(220, 222, 212);       //color hueso
    public static final Color TEXTO_SUAVE = new Color(140, 148, 132);

    // colores con significado
    public static final Color ACENTO = new Color(143, 184, 106);    //verde oliva militar
    public static final Color VERDE = new Color(143, 184, 106);     //algo bueno: tu turno, destruiste algo
    public static final Color ALERTA = new Color(222, 132, 52);     //algo malo: te atacaron, perdiste algo
    public static final Color AMARILLO = new Color(226, 196, 80);   //score y fin de la partida

    // un color por estructura (el dibujo y el borde de su celda)
    public static final Color CUARTEL = new Color(205, 180, 120);   //caqui
    public static final Color RADAR = new Color(94, 192, 204);      //cian
    public static final Color TORRE = new Color(140, 156, 236);     //azul acero
    public static final Color DEPOSITO = new Color(220, 106, 80);   //rojo ladrillo

    // celdas de los mapas
    public static final Color CELDA_VACIA = new Color(35, 39, 35);
    public static final Color CELDA_OCULTA = new Color(27, 30, 28);    //la niebla: casi del color del fondo
    public static final Color CELDA_AGUA = new Color(40, 44, 40);
    public static final Color CELDA_RUINA = new Color(58, 30, 20);

    // letras: de ancho fijo, como una pantalla de radar
    private static final String FAMILIA = "Consolas";   //si no existe, Java usa la letra por defecto
    public static final Font NORMAL = new Font(FAMILIA, Font.PLAIN, 14);
    public static final Font NEGRITA = new Font(FAMILIA, Font.BOLD, 14);
    public static final Font PEQUENA = new Font(FAMILIA, Font.PLAIN, 12);
    public static final Font GRANDE = new Font(FAMILIA, Font.BOLD, 22);
    public static final Font TITULO = new Font(FAMILIA, Font.BOLD, 26);

    private Tema() {
    }

    // el color propio de cada estructura (null si el símbolo no es una estructura activa)
    public static Color colorEstructura(char simbolo) {
        switch (simbolo) {
            case 'C': return CUARTEL;
            case 'R': return RADAR;
            case 'T': return TORRE;
            case 'D': return DEPOSITO;
            default: return null;
        }
    }

    // el color de fondo de cada símbolo de los mapas
    public static Color colorCelda(char simbolo) {
        if (VistaJugador.esDestruida(simbolo)) return CELDA_RUINA;
        Color estructura = colorEstructura(simbolo);
        if (estructura != null) return mezclar(estructura, CELDA_VACIA, 0.22);   //un tono oscuro de su color
        switch (simbolo) {
            case VistaJugador.OCULTA: return CELDA_OCULTA;
            case VistaJugador.VACIA: return CELDA_VACIA;
            case VistaJugador.AGUA: return CELDA_AGUA;
            default: return Color.LIGHT_GRAY;
        }
    }

    // el color del borde de cada celda (cada estructura activa resalta con su color)
    public static Color bordeCelda(char simbolo) {
        if (VistaJugador.esDestruida(simbolo)) return ALERTA.darker();
        Color estructura = colorEstructura(simbolo);
        return estructura != null ? estructura : BORDE;
    }

    // mezcla dos colores: proporcion = cuánto del primero (0 a 1)
    private static Color mezclar(Color a, Color b, double proporcion) {
        return new Color(
                (int) Math.round(a.getRed() * proporcion + b.getRed() * (1 - proporcion)),
                (int) Math.round(a.getGreen() * proporcion + b.getGreen() * (1 - proporcion)),
                (int) Math.round(a.getBlue() * proporcion + b.getBlue() * (1 - proporcion)));
    }

    // un borde con título (en mayúsculas), del color del tema
    public static Border borde(String titulo) {
        TitledBorder t = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDE), titulo.toUpperCase());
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
            g2.fillRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4);
            g2.dispose();
        }
    }
}
