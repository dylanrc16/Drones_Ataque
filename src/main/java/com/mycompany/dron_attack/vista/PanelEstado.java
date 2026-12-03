package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.config.GameConfig;
import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Observer: el panel de estado (estadísticas) que pide el enunciado: energía,
 * turno actual, estructuras activas, impactos realizados y zonas descubiertas.
 * Además muestra cuánto tiempo le queda al turno.
 *
 * @author dylnr
 */
public class PanelEstado extends JPanel implements ObservadorEstado {
    private static final Color VERDE = new Color(30, 130, 60);
    private static final Color ROJO = new Color(180, 40, 30);

    private final JLabel lblJugadores = new JLabel("Sin conexión");
    private final JLabel lblFase = new JLabel("Fase: -");
    private final JLabel lblTurno = new JLabel("Turno: -");
    private final JLabel lblTiempo = new JLabel(" ");
    private final JLabel lblEnergia = new JLabel("Energía: -");
    private final JLabel lblEstructuras = new JLabel("Estructuras activas:");
    private final JLabel lblConteo = new JLabel("-");
    private final JLabel lblImpactos = new JLabel("Impactos realizados: 0");
    private final JLabel lblZonas = new JLabel("Zonas descubiertas: 0");

    //cuenta regresiva del turno: javax.swing.Timer corre su acción en el hilo de Swing
    private final Timer reloj = new Timer(1000, e -> tic());
    private int segundosRestantes;
    private int segundosPorTurno = GameConfig.getInstance().getSegundosPorTurno();
    private boolean enBatalla;

    public PanelEstado() {
        setBorder(BorderFactory.createTitledBorder("Estado"));
        setFocusable(false);
        setLayout(new GridLayout(0, 1, 0, 2));
        lblJugadores.setFont(lblJugadores.getFont().deriveFont(Font.BOLD, 14f));
        lblTurno.setFont(lblTurno.getFont().deriveFont(Font.BOLD));
        lblTiempo.setFont(lblTiempo.getFont().deriveFont(Font.BOLD));
        add(lblJugadores);
        add(lblFase);
        add(lblTurno);
        add(lblTiempo);
        add(lblEnergia);
        add(lblEstructuras);
        add(lblConteo);
        add(lblImpactos);
        add(lblZonas);
    }

    @Override
    public void actualizar(VistaJugador v) {
        segundosPorTurno = v.getSegundosPorTurno();
        lblJugadores.setText(v.getNombre() + "  vs  " + (v.getNombreRival() == null ? "(esperando rival)" : v.getNombreRival()));
        lblFase.setText("Fase: " + textoFase(v.getFase(), v.isListo()));
        if (v.getTurnoDe() == null) {
            lblTurno.setText("Turno: -");
            lblTurno.setForeground(Color.BLACK);
        } else if (v.isMiTurno()) {
            lblTurno.setText("Turno: ¡EL TUYO!");
            lblTurno.setForeground(VERDE);
        } else {
            lblTurno.setText("Turno: de " + v.getTurnoDe());
            lblTurno.setForeground(ROJO);
        }
        lblEnergia.setText("Energía: " + v.getEnergia());

        String activas = "";
        for (Map.Entry<String, Integer> e : v.getEstructurasActivas().entrySet()) {
            activas += (activas.isEmpty() ? "" : "  ") + e.getKey() + " " + e.getValue();
        }
        lblConteo.setText("   " + activas);
        lblImpactos.setText("Impactos realizados: " + v.getImpactos());
        lblZonas.setText("Zonas descubiertas: " + v.getZonasDescubiertas());

        enBatalla = "BATALLA".equals(v.getFase());
        if (!enBatalla) {
            reloj.stop();
            lblTiempo.setText(" ");
        } else if (!reloj.isRunning()) {
            reiniciarReloj();   //primera vista de la batalla
        }
    }

    //cada cambio de turno reinicia la cuenta regresiva
    @Override
    public void eventoRecibido(String tipo, String texto) {
        if ("TURNO".equals(tipo)) {
            reiniciarReloj();
        }
    }

    private void reiniciarReloj() {
        segundosRestantes = segundosPorTurno;
        lblTiempo.setText("Tiempo del turno: " + segundosRestantes + " s");
        reloj.restart();
    }

    private void tic() {
        if (!enBatalla) return;
        if (segundosRestantes > 0) segundosRestantes--;
        lblTiempo.setText("Tiempo del turno: " + segundosRestantes + " s");
        lblTiempo.setForeground(segundosRestantes <= 10 ? ROJO : Color.BLACK);
    }

    private String textoFase(String fase, boolean listo) {
        switch (fase) {
            case "ESPERANDO":
                return "esperando rival";
            case "PREPARACION":
                return listo ? "preparación (ya estás listo)" : "preparación: coloque sus estructuras";
            case "BATALLA":
                return "batalla";
            case "TERMINADA":
                return "terminada";
            default:
                return fase;
        }
    }
}
