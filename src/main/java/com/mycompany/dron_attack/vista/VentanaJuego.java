package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.comandos.Comando;
import com.mycompany.dron_attack.comandos.ParserComandos;
import com.mycompany.dron_attack.comandos.Salida;
import com.mycompany.dron_attack.red.cliente.Cliente;
import com.mycompany.dron_attack.red.cliente.EscuchaCliente;
import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Ventana del jugador. Arriba, los paneles (observers): tu base, la base enemiga,
 * el estado y las notificaciones. Abajo, la consola (textArea de salida +
 * textField de entrada). Todo se maneja escribiendo comandos; no hay botones.
 *
 * - Como Salida: los comandos escriben aquí sus resultados.
 * - Como EscuchaCliente: aquí llega lo que manda el servidor. Lo que es de la
 *   partida (vistas y eventos) se le pasa a EstadoCliente, que avisa a los paneles.
 *
 * @author dylnr
 */
public class VentanaJuego extends JFrame implements Salida, EscuchaCliente {
    private final JTextArea areaSalida = new JTextArea(10, 70);
    private final JTextField campoEntrada = new JTextField();
    private final Cliente cliente;
    private final ParserComandos parser;
    private final EstadoCliente estado = new EstadoCliente();

    public VentanaJuego(Cliente cliente) {
        super("Drone Attack");
        this.cliente = cliente;
        //estado::getVista = "cuando el parser pida la vista, llamar estado.getVista()"
        this.parser = new ParserComandos(cliente, this, estado::getVista);
        cliente.setEscucha(this);
        construir();
    }

    private void construir() {
        //monoespaciada: después los mapas se van a ver alineados
        Font letra = new Font(Font.MONOSPACED, Font.PLAIN, 14);
        areaSalida.setFont(letra);
        areaSalida.setEditable(false);
        areaSalida.setLineWrap(true);
        areaSalida.setWrapStyleWord(true);
        areaSalida.setFocusable(false);   //el cursor se queda siempre en el campo de entrada
        campoEntrada.setFont(letra);

        //Enter en el campo de entrada = ejecutar lo escrito
        campoEntrada.addActionListener(e -> procesarEntrada());

        //los observers: cada panel se suscribe a EstadoCliente (el Subject)
        PanelMapaPropio panelPropio = new PanelMapaPropio();
        PanelMapaEnemigo panelEnemigo = new PanelMapaEnemigo();
        PanelEstado panelEstado = new PanelEstado();
        PanelNotificaciones panelNotificaciones = new PanelNotificaciones();
        estado.agregarObservador(panelPropio);
        estado.agregarObservador(panelEnemigo);
        estado.agregarObservador(panelEstado);
        estado.agregarObservador(panelNotificaciones);

        JPanel lateral = new JPanel(new BorderLayout());
        lateral.add(panelEstado, BorderLayout.NORTH);
        lateral.add(panelNotificaciones, BorderLayout.CENTER);

        JPanel arriba = new JPanel();
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.X_AXIS));
        arriba.add(panelPropio);
        arriba.add(panelEnemigo);
        arriba.add(lateral);

        JPanel consola = new JPanel(new BorderLayout());
        consola.setBorder(BorderFactory.createTitledBorder("Consola"));
        consola.add(new JScrollPane(areaSalida), BorderLayout.CENTER);
        consola.add(campoEntrada, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(arriba, BorderLayout.CENTER);
        add(consola, BorderLayout.SOUTH);

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cliente.cerrar();   //el servidor se entera y le avisa al rival
            }

            @Override
            public void windowOpened(WindowEvent e) {
                campoEntrada.requestFocusInWindow();
            }
        });
        pack();
        setLocationRelativeTo(null);

        escribir("Bienvenido a Drone Attack.");
        escribir("Para empezar: connect <ip> <nombre>   (ejemplo: connect localhost Dylan)");
        escribir("Escriba help para ver todos los comandos.");
    }

    //Patrón Command: la ventana no sabe qué hace cada comando, solo lo ejecuta
    private void procesarEntrada() {
        String linea = campoEntrada.getText();
        campoEntrada.setText("");
        if (linea.isBlank()) return;
        escribir("> " + linea.trim());
        Comando comando = parser.parsear(linea);
        if (comando != null) {
            comando.ejecutar();
        }
    }

    // ======== Salida (la usan los comandos) ========

    //se puede llamar desde cualquier hilo: si no es el de Swing, se pasa por invokeLater
    @Override
    public void escribir(String texto) {
        if (SwingUtilities.isEventDispatchThread()) {
            areaSalida.append(texto + "\n");
            areaSalida.setCaretPosition(areaSalida.getDocument().getLength());   //bajar al final
        } else {
            SwingUtilities.invokeLater(() -> escribir(texto));
        }
    }

    // ======== EscuchaCliente (lo llama ThreadCliente, desde el hilo del socket) ========

    @Override
    public void mostrarMensaje(String texto) {
        escribir(texto);
    }

    //llega desde el hilo del socket: se le pasa al Subject en el hilo de Swing,
    //así los paneles (observers) siempre se actualizan desde el hilo correcto
    @Override
    public void mostrarEstado(VistaJugador vista) {
        SwingUtilities.invokeLater(() -> estado.setVista(vista));
    }

    @Override
    public void mostrarEvento(String tipo, String texto) {
        SwingUtilities.invokeLater(() -> estado.notificarEvento(tipo, texto));
    }

    @Override
    public void conexionRechazada(String motivo) {
        cliente.cerrar();
        escribir("[Servidor] Rechazado: " + motivo);
        escribir("Puede intentar de nuevo con: connect <ip> <nombre>");
    }
}
