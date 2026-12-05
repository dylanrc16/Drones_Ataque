package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.config.GameConfig;
import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Observer: el panel de estado (estadísticas) que pide el enunciado: energía,
 * estructuras activas, impactos realizados y zonas descubiertas. Además, el
 * poder de los drones (depósitos activos), el score y los drones de este turno.
 * (El turno actual y su tiempo están en PanelEncabezado.)
 *
 * @author dylnr
 */
public class PanelEstado extends JPanel implements ObservadorEstado {
    private final BarraProgreso barraEnergia = new BarraProgreso();
    private final BarraProgreso barraPoder = new BarraProgreso();
    private final JPanel fichas = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
    private final JLabel lblImpactos = numero();
    private final JLabel lblZonas = numero();
    private final JLabel lblScore = numero();
    private final JLabel lblDrones = numero();

    public PanelEstado() {
        Tema.aplicar(this);
        setBorder(Tema.borde("Estado"));
        setFocusable(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        int max = GameConfig.getInstance().getEnergiaMaxima();
        barraEnergia.setColor(Tema.ACENTO.darker());
        barraEnergia.setValores(0, max, "Energía: -");
        add(fila(titulo("Energía"), barraEnergia));

        int tope = GameConfig.getInstance().getTopeDepositos();
        barraPoder.setValores(0, tope, "Poder: -");
        add(fila(titulo("Poder de los drones (depósitos activos)"), barraPoder));

        fichas.setOpaque(false);
        mostrarFichas(null);
        add(fila(titulo("Estructuras activas"), fichas));

        JPanel contadores = new JPanel(new GridLayout(2, 2, 6, 6));
        contadores.setOpaque(false);
        contadores.add(tarjeta("Impactos realizados", lblImpactos));
        contadores.add(tarjeta("Zonas descubiertas", lblZonas));
        contadores.add(tarjeta("Score", lblScore));
        contadores.add(tarjeta("Drones este turno", lblDrones));
        lblScore.setForeground(Tema.AMARILLO);
        lblDrones.setText("-");
        add(contadores);
    }

    @Override
    public void actualizar(VistaJugador v) {
        //el máximo lo dice la configuración; si el servidor usa otro, que la barra no se pase
        int max = Math.max(GameConfig.getInstance().getEnergiaMaxima(), v.getEnergia());
        barraEnergia.setValores(v.getEnergia(), max, v.getEnergia() + " / " + max);
        mostrarFichas(v.getEstructurasActivas());
        lblImpactos.setText(String.valueOf(v.getImpactos()));
        lblZonas.setText(String.valueOf(v.getZonasDescubiertas()));
        lblScore.setText(String.valueOf(v.getScore()));
        lblDrones.setText(v.getDronesEsteTurno() + " / " + v.getMaxDronesPorTurno());

        //poder 0 = daño reducido (rojo); 1 = normal; más = más daño (verde)
        int poder = v.getPoder();
        String texto = poder == 0 ? "0  (daño reducido)"
                : poder == 1 ? "1 / " + v.getTopePoder() + "  (normal)"
                : poder + " / " + v.getTopePoder() + "  (más daño)";
        barraPoder.setColor(poder == 0 ? Tema.ALERTA : poder == 1 ? Tema.TEXTO_SUAVE.darker() : Tema.ACENTO.darker());
        barraPoder.setValores(Math.max(poder, 0), v.getTopePoder(), texto);
    }

    //una ficha de color por tipo de estructura, con cuántas quedan activas
    private void mostrarFichas(Map<String, Integer> activas) {
        fichas.removeAll();
        if (activas == null || activas.isEmpty()) {
            JLabel nada = new JLabel("-");
            nada.setForeground(Tema.TEXTO_SUAVE);
            fichas.add(nada);
        } else {
            for (Map.Entry<String, Integer> e : activas.entrySet()) {
                fichas.add(ficha(e.getKey(), e.getValue()));
            }
        }
        fichas.revalidate();
        fichas.repaint();
    }

    //si ya no queda ninguna de ese tipo, la ficha muestra la ruina
    private JLabel ficha(String nombre, int cantidad) {
        char letra = Character.toUpperCase(nombre.charAt(0));
        char simbolo = cantidad > 0 ? letra : VistaJugador.destruida(letra);
        JLabel l = new JLabel(String.valueOf(cantidad), Iconos.icono(simbolo, 26), JLabel.LEFT);
        l.setIconTextGap(4);
        l.setForeground(cantidad > 0 ? Tema.TEXTO : Tema.ALERTA);
        l.setFont(Tema.GRANDE.deriveFont(16f));
        l.setToolTipText(nombre);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        return l;
    }

    // ===== piezas para armar el panel =====

    private JPanel fila(JLabel titulo, java.awt.Component contenido) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        p.add(titulo, BorderLayout.NORTH);
        p.add(contenido, BorderLayout.CENTER);
        return p;
    }

    private JPanel tarjeta(String texto, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Tema.CELDA_VACIA);
        p.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        JLabel t = titulo(texto);
        t.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(t, BorderLayout.NORTH);
        p.add(valor, BorderLayout.CENTER);
        return p;
    }

    private static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto.toUpperCase());
        l.setFont(Tema.PEQUENA);
        l.setForeground(Tema.TEXTO_SUAVE);
        return l;
    }

    private static JLabel numero() {
        JLabel l = new JLabel("0", SwingConstants.CENTER);
        l.setFont(Tema.GRANDE.deriveFont(18f));
        l.setForeground(Tema.TEXTO);
        return l;
    }
}
