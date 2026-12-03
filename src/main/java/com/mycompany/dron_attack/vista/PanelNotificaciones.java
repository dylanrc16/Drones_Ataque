package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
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

    private final JTextPane texto = new JTextPane();

    public PanelNotificaciones() {
        super(new java.awt.BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Notificaciones"));
        setFocusable(false);
        texto.setEditable(false);
        texto.setFocusable(false);
        JScrollPane scroll = new JScrollPane(texto);
        scroll.setPreferredSize(new Dimension(320, 220));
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
                color = new Color(180, 40, 30);
                break;
            case "ESTRUCTURA_PERDIDA":
                linea = mensaje;
                color = new Color(180, 40, 30);
                break;
            case "ESTRUCTURA_DESTRUIDA":
                linea = mensaje;
                color = new Color(30, 130, 60);
                break;
            case "RADAR_DETECTA":
                linea = mensaje;
                color = new Color(30, 90, 170);
                break;
            case "TURNO":
                linea = mensaje;
                color = new Color(30, 90, 170);
                break;
            default:
                linea = mensaje;
                color = Color.DARK_GRAY;
        }
        agregarArriba(linea, color);
    }

    private void agregarArriba(String linea, Color color) {
        SimpleAttributeSet estilo = new SimpleAttributeSet();
        StyleConstants.setForeground(estilo, color);
        StyleConstants.setBold(estilo, true);
        StyledDocument doc = texto.getStyledDocument();
        try {
            doc.insertString(0, "• " + linea + "\n", estilo);
            if (doc.getLength() > MAX_CARACTERES) {
                doc.remove(MAX_CARACTERES, doc.getLength() - MAX_CARACTERES);
            }
        } catch (BadLocationException ex) {
            //no pasa: siempre se inserta en la posición 0
        }
        texto.setCaretPosition(0);   //mostrar la más nueva
    }
}
