package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.config.GameConfig;
import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Observer: la franja de arriba. Muestra quién juega contra quién, la fase,
 * de quién es el turno (grande, porque es lo que más se mira) y una barra
 * con el tiempo que le queda al turno.
 *
 * Es un observer más de EstadoCliente: para agregarlo no hubo que tocar el Subject.
 *
 * @author dylnr
 */
public class PanelEncabezado extends JPanel implements ObservadorEstado {
    private final JLabel lblJugadores = new JLabel("Sin conexión");
    private final JLabel lblFase = new JLabel("Escriba: connect <ip> <nombre>");
    private final JLabel lblTurno = new JLabel(" ", SwingConstants.RIGHT);
    private final BarraProgreso barraTiempo = new BarraProgreso();

    //cuenta regresiva del turno: javax.swing.Timer corre su acción en el hilo de Swing
    private final Timer reloj = new Timer(1000, e -> tic());
    private int segundosRestantes;
    private int segundosPorTurno = GameConfig.getInstance().getSegundosPorTurno();
    private boolean enBatalla;
    private String miNombre;
    private boolean terminada;   //mientras se muestra el resultado, las vistas no lo tapan

    public PanelEncabezado() {
        super(new BorderLayout(20, 0));
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, Tema.ACENTO),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        setFocusable(false);

        JLabel titulo = new JLabel("DRONE ATTACK");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.ACENTO);
        add(titulo, BorderLayout.WEST);

        JPanel centro = new JPanel(new GridLayout(2, 1));
        centro.setOpaque(false);
        lblJugadores.setFont(Tema.GRANDE.deriveFont(18f));
        lblJugadores.setForeground(Tema.TEXTO);
        lblFase.setFont(Tema.NORMAL);
        lblFase.setForeground(Tema.TEXTO_SUAVE);
        centro.add(lblJugadores);
        centro.add(lblFase);
        add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel(new GridLayout(2, 1, 0, 4));
        derecha.setOpaque(false);
        derecha.setPreferredSize(new Dimension(330, 56));
        lblTurno.setFont(Tema.GRANDE);
        lblTurno.setForeground(Tema.TEXTO_SUAVE);
        barraTiempo.setVisible(false);
        derecha.add(lblTurno);
        derecha.add(barraTiempo);
        add(derecha, BorderLayout.EAST);
    }

    @Override
    public void actualizar(VistaJugador v) {
        miNombre = v.getNombre();
        if (terminada && "TERMINADA".equals(v.getFase())) return;   //la vista final no tapa el resultado
        terminada = false;   //llegó una partida nueva
        segundosPorTurno = v.getSegundosPorTurno();
        lblJugadores.setText(v.getNombre() + "   vs   "
                + (v.getNombreRival() == null ? "(esperando rival)" : v.getNombreRival()));
        lblFase.setText("Fase: " + textoFase(v.getFase(), v.isListo()));

        if (v.getTurnoDe() == null) {
            lblTurno.setText(" ");
        } else if (v.isMiTurno()) {
            lblTurno.setText("[ TU TURNO ]");
            lblTurno.setForeground(Tema.VERDE);
        } else {
            lblTurno.setText("[ TURNO DE " + v.getTurnoDe().toUpperCase() + " ]");
            lblTurno.setForeground(Tema.ALERTA);
        }

        enBatalla = "BATALLA".equals(v.getFase());
        barraTiempo.setVisible(enBatalla);
        if (!enBatalla) {
            reloj.stop();
        } else if (!reloj.isRunning()) {
            reiniciarReloj();   //primera vista de la batalla
        }
    }

    //FIN: el resultado en grande, en lugar del turno
    @Override
    public void finPartida(String ganador, String motivo) {
        terminada = true;
        enBatalla = false;
        reloj.stop();
        barraTiempo.setVisible(false);
        if (ganador == null || ganador.isEmpty()) {
            lblTurno.setText("[ EMPATE ]");
            lblTurno.setForeground(Tema.AMARILLO);
        } else if (ganador.equalsIgnoreCase(miNombre)) {
            lblTurno.setText("[ ¡GANASTE! ]");
            lblTurno.setForeground(Tema.VERDE);
        } else {
            lblTurno.setText("[ PERDISTE ]");
            lblTurno.setForeground(Tema.ALERTA);
        }
        lblFase.setText("Fin: " + motivo);
    }

    //sin conexión: se detiene el tiempo y se dice claramente (si ya hay resultado del FIN, se deja)
    @Override
    public void desconectado() {
        enBatalla = false;
        reloj.stop();
        barraTiempo.setVisible(false);
        if (terminada) return;
        lblTurno.setText("[ DESCONECTADO ]");
        lblTurno.setForeground(Tema.ALERTA);
        lblFase.setText("Sin conexión. Escriba: connect <ip> <nombre>");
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
        pintarTiempo();
        reloj.restart();
    }

    private void tic() {
        if (!enBatalla) return;
        if (segundosRestantes > 0) segundosRestantes--;
        pintarTiempo();
    }

    private void pintarTiempo() {
        barraTiempo.setColor(segundosRestantes <= 10 ? Tema.ALERTA : Tema.ACENTO.darker());
        barraTiempo.setValores(segundosRestantes, segundosPorTurno, "TIEMPO " + segundosRestantes + " s");
    }

    private String textoFase(String fase, boolean listo) {
        switch (fase) {
            case "ESPERANDO":
                return "esperando rival";
            case "PREPARACION":
                return listo ? "preparación (ya estás listo, esperando al rival)"
                        : "preparación: coloque sus estructuras con place";
            case "BATALLA":
                return "batalla";
            case "TERMINADA":
                return "terminada";
            default:
                return fase;
        }
    }
}
