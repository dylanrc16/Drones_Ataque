package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.Color;
import java.awt.Dimension;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/**
 * Observer: las notificaciones de la partida ("¡Tu base ha sido atacada!", "Es tu turno"...).
 * Salen de los EVENTO que manda el servidor. La más nueva va arriba, con un color por tipo.
 *
 * @author dylnr
 */
public class PanelNotificaciones extends JPanel implements ObservadorEstado {
    private static final int MAX_CARACTERES = 20000;   //para que no crezca para siempre
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final JTextPane texto = new JTextPane();

    public PanelNotificaciones() {
        super(new java.awt.BorderLayout());
        Tema.aplicar(this);
        setBorder(Tema.borde("Notificaciones"));
        setFocusable(false);
        texto.setEditable(false);
        texto.setFocusable(false);
        texto.setBackground(Tema.PANEL);
        texto.setFont(Tema.NORMAL);
        JScrollPane scroll = new JScrollPane(texto);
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
        String linea;
        Color color;
        switch (tipo) {
            case "ATACADO":
                linea = "¡Tu base ha sido atacada! " + mensaje;
                color = Tema.ROJO;
                break;
            case "ESTRUCTURA_PERDIDA":
                linea = mensaje;
                color = Tema.ROJO;
                break;
            case "ESTRUCTURA_DESTRUIDA":
                linea = mensaje;
                color = Tema.VERDE;
                break;
            case "RADAR_DETECTA":
                linea = mensaje;
                color = Tema.ACENTO;
                break;
            case "TURNO":
                linea = mensaje;
                color = Tema.ACENTO;
                break;
            default:
                linea = mensaje;
                color = Tema.TEXTO;
        }
        agregarArriba(linea, color);
    }

    @Override
    public void finPartida(String ganador, String motivo) {
        agregarArriba("Fin de la partida. " + motivo, Tema.AMARILLO);
    }

    private void agregarArriba(String linea, Color color) {
        SimpleAttributeSet estiloHora = new SimpleAttributeSet();
        StyleConstants.setForeground(estiloHora, Tema.TEXTO_SUAVE);
        SimpleAttributeSet estilo = new SimpleAttributeSet();
        StyleConstants.setForeground(estilo, color);
        StyleConstants.setBold(estilo, true);
        StyledDocument doc = texto.getStyledDocument();
        try {
            //todo va en la posición 0: primero el texto y después la hora delante de él
            doc.insertString(0, linea + "\n", estilo);
            doc.insertString(0, LocalTime.now().format(HORA) + "  ", estiloHora);
            if (doc.getLength() > MAX_CARACTERES) {
                doc.remove(MAX_CARACTERES, doc.getLength() - MAX_CARACTERES);
            }
        } catch (BadLocationException ex) {
            //no pasa: siempre se inserta en la posición 0
        }
        texto.setCaretPosition(0);   //mostrar la más nueva
    }
}
