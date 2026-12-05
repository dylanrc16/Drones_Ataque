package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.FlowLayout;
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
        agregar('C', "Cuartel");
        agregar('R', "Radar");
        agregar('T', "Torre");
        agregar('D', "Depósito");
        agregar(VistaJugador.destruida('R'), "Destruida");
        agregar(VistaJugador.AGUA, "Vacío");
        agregar(VistaJugador.OCULTA, "Niebla");
    }

    private void agregar(char simbolo, String nombre) {
        JLabel l = new JLabel(nombre, Iconos.icono(simbolo, 22), JLabel.LEFT);
        l.setIconTextGap(5);
        l.setFont(Tema.PEQUENA);
        l.setForeground(Tema.TEXTO_SUAVE);
        //unos px de más: con la letra Consolas Java calcula el ancho un poco corto y cortaba el texto
        java.awt.Dimension d = l.getPreferredSize();
        l.setPreferredSize(new java.awt.Dimension(d.width + 10, d.height));
        add(l);
    }
}
