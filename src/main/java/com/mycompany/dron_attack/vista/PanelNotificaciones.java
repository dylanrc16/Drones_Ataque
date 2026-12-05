package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

/**
 * Observer: las notificaciones de la partida ("¡Tu base ha sido atacada!", "Es tu turno"...).
 * Salen de los EVENTO que manda el servidor. Cada una es una tarjeta con una franja
 * de color, un ícono según su tipo, un título corto y el detalle con la hora.
 * La más nueva va arriba.
 *
 * @author dylnr
 */
public class PanelNotificaciones extends JPanel implements ObservadorEstado {
    private static final int MAX_TARJETAS = 50;   //para que no crezca para siempre
    private static final int LADO_ICONO = 20;
    private static final int ANCHO_TEXTO = 195;   //px del texto de cada tarjeta (el panel mide ~340)
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final Lista lista = new Lista();
    private final JScrollPane scroll;

    public PanelNotificaciones() {
        super(new BorderLayout());
        Tema.aplicar(this);
        setBorder(Tema.borde("Notificaciones"));
        setFocusable(false);
        scroll = new JScrollPane(lista);
        Tema.aplicar(scroll);
        scroll.getViewport().setBackground(Tema.PANEL);
        scroll.setPreferredSize(new Dimension(340, 200));
        add(scroll);
    }

    //este panel no usa la vista: solo le interesan los eventos
    @Override
    public void actualizar(VistaJugador vista) {
    }

    @Override
    public void eventoRecibido(String tipo, String mensaje) {
        switch (tipo) {
            case "ATACADO":
                agregar(tipo, "¡Tu base ha sido atacada!", mensaje, Tema.ALERTA);
                break;
            case "ESTRUCTURA_PERDIDA":
                agregar(tipo, "Estructura perdida", mensaje, Tema.ALERTA);
                break;
            case "ESTRUCTURA_DESTRUIDA":
                agregar(tipo, "Estructura enemiga destruida", mensaje, Tema.VERDE);
                break;
            case "RADAR_DETECTA":
                agregar(tipo, "Radar: dron enemigo", mensaje, Tema.RADAR);
                break;
            case "TURNO":
                agregar(tipo, "Turno", mensaje, Tema.TEXTO_SUAVE);
                break;
            default:
                agregar(tipo, tipo, mensaje, Tema.TEXTO_SUAVE);
        }
    }

    @Override
    public void finPartida(String ganador, String motivo) {
        agregar("FIN", "Fin de la partida", motivo, Tema.AMARILLO);
    }

    //una tarjeta nueva arriba de todo
    private void agregar(String tipo, String titulo, String detalle, Color color) {
        lista.add(new Tarjeta(tipo, titulo, detalle, color), 0);
        while (lista.getComponentCount() > MAX_TARJETAS) {
            lista.remove(lista.getComponentCount() - 1);
        }
        lista.revalidate();
        lista.repaint();
        scroll.getVerticalScrollBar().setValue(0);   //mostrar la más nueva
    }

    /** Una notificación: franja de color a la izquierda, ícono, título y detalle con la hora. */
    private static class Tarjeta extends JPanel {

        Tarjeta(String tipo, String titulo, String detalle, Color color) {
            super(new BorderLayout(8, 0));
            setBackground(Tema.CELDA_VACIA);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 4, 0, Tema.PANEL),   //separación entre tarjetas
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 3, 0, 0, color),   //la franja
                            BorderFactory.createEmptyBorder(5, 6, 5, 6))));

            JLabel icono = new JLabel(Iconos.aviso(tipo, color, LADO_ICONO));
            icono.setVerticalAlignment(SwingConstants.TOP);
            add(icono, BorderLayout.WEST);

            //HTML con ancho fijo: así el detalle largo baja de línea y la tarjeta crece de alto
            JLabel texto = new JLabel("<html><body style='width:" + ANCHO_TEXTO + "px'><b>" + escapar(titulo) + "</b><br>"
                    + "<span style='color:" + hex(Tema.TEXTO_SUAVE) + "'>" + escapar(detalle)
                    + " · " + LocalTime.now().format(HORA) + "</span></html>");
            texto.setForeground(color);
            texto.setFont(Tema.PEQUENA);
            add(texto, BorderLayout.CENTER);
        }

        //que la tarjeta no se estire de alto dentro del BoxLayout
        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        private static String escapar(String s) {
            return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }

        private static String hex(Color c) {
            return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
        }
    }

    /**
     * La columna de tarjetas. Scrollable con el ancho del panel: así el texto
     * de las tarjetas baja de línea en vez de pedir una barra horizontal.
     */
    private static class Lista extends JPanel implements Scrollable {

        Lista() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(Tema.PANEL);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
            return visible.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
