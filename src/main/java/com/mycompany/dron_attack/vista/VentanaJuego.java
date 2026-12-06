package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.comandos.Comando;
import com.mycompany.dron_attack.comandos.ParserComandos;
import com.mycompany.dron_attack.comandos.Salida;
import com.mycompany.dron_attack.red.cliente.Cliente;
import com.mycompany.dron_attack.red.cliente.EscuchaCliente;
import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Ventana del jugador. Arriba, el encabezado (jugadores y turno). Al centro, los
 * dos mapas y, a la derecha, el estado y las notificaciones (todos son observers).
 * Abajo, la consola (textArea de salida + textField de entrada).
 * Todo se maneja escribiendo comandos; no hay botones.
 *
 * - Como Salida: los comandos escriben aquí sus resultados.
 * - Como EscuchaCliente: aquí llega lo que manda el servidor. Lo que es de la
 *   partida (vistas y eventos) se le pasa a EstadoCliente, que avisa a los paneles.
 *
 * @author dylnr
 */
public class VentanaJuego extends JFrame implements Salida, EscuchaCliente {
    private final JTextArea areaSalida = new JTextArea(8, 70);
    private final JTextField campoEntrada = new JTextField();
    private final Cliente cliente;
    private final ParserComandos parser;
    private final EstadoCliente estado = new EstadoCliente();

    //historial de comandos: con las flechas arriba/abajo se recuperan los anteriores
    private final List<String> historial = new ArrayList<>();
    private int posHistorial;

    public VentanaJuego(Cliente cliente) {
        super("Drone Attack");
        this.cliente = cliente;
        //estado::getVista = "cuando el parser pida la vista, llamar estado.getVista()"
        this.parser = new ParserComandos(cliente, this, estado::getVista);
        cliente.setEscucha(this);
        construir();
    }

    private void construir() {
        //letra de ancho fijo en la salida: el comando status dibuja los mapas en texto
        //y así quedan alineados
        Font letraConsola = new Font("Consolas", Font.PLAIN, 14);
        areaSalida.setFont(letraConsola);
        areaSalida.setEditable(false);
        areaSalida.setLineWrap(true);
        areaSalida.setWrapStyleWord(true);
        areaSalida.setFocusable(false);   //el cursor se queda siempre en el campo de entrada
        areaSalida.setBackground(Tema.PANEL);
        areaSalida.setForeground(Tema.TEXTO);
        areaSalida.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        campoEntrada.setFont(letraConsola);
        campoEntrada.setBackground(Tema.CELDA_VACIA);
        campoEntrada.setForeground(Tema.TEXTO);
        campoEntrada.setCaretColor(Tema.TEXTO);
        campoEntrada.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.ACENTO),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));

        //Enter en el campo de entrada = ejecutar lo escrito
        campoEntrada.addActionListener(e -> procesarEntrada());
        //flechas arriba/abajo = recorrer el historial (sigue siendo teclado, no mouse)
        campoEntrada.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_UP) {
                    moverHistorial(-1);
                } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    moverHistorial(1);
                }
            }
        });

        //los observers: cada panel se suscribe a EstadoCliente (el Subject)
        PanelEncabezado panelEncabezado = new PanelEncabezado();
        PanelMapaPropio panelPropio = new PanelMapaPropio();
        PanelMapaEnemigo panelEnemigo = new PanelMapaEnemigo();
        PanelEstado panelEstado = new PanelEstado();
        PanelNotificaciones panelNotificaciones = new PanelNotificaciones();
        estado.agregarObservador(panelEncabezado);
        estado.agregarObservador(panelPropio);
        estado.agregarObservador(panelEnemigo);
        estado.agregarObservador(panelEstado);
        estado.agregarObservador(panelNotificaciones);

        //centro: los dos mapas lado a lado, con la leyenda abajo
        JPanel mapas = new JPanel(new GridLayout(1, 2, 0, 0));
        mapas.setBackground(Tema.FONDO);
        mapas.add(panelPropio);
        mapas.add(panelEnemigo);
        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(Tema.FONDO);
        centro.add(mapas, BorderLayout.CENTER);
        centro.add(new PanelLeyenda(), BorderLayout.SOUTH);

        //derecha: estado arriba y notificaciones debajo
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setBackground(Tema.FONDO);
        lateral.setPreferredSize(new Dimension(370, 0));
        lateral.add(panelEstado, BorderLayout.NORTH);
        lateral.add(panelNotificaciones, BorderLayout.CENTER);

        //abajo: la consola
        JScrollPane scrollSalida = new JScrollPane(areaSalida);
        Tema.aplicar(scrollSalida);
        JLabel indicacion = new JLabel("Escriba un comando y presione Enter  (↑ ↓ para los anteriores, help para la lista)");
        indicacion.setFont(Tema.PEQUENA);
        indicacion.setForeground(Tema.TEXTO_SUAVE);
        JPanel entrada = new JPanel(new BorderLayout(0, 4));
        entrada.setOpaque(false);
        entrada.add(campoEntrada, BorderLayout.CENTER);
        entrada.add(indicacion, BorderLayout.SOUTH);
        JPanel consola = new JPanel(new BorderLayout(0, 6));
        Tema.aplicar(consola);
        consola.setBorder(Tema.borde("Consola"));
        consola.add(scrollSalida, BorderLayout.CENTER);
        consola.add(entrada, BorderLayout.SOUTH);

        getContentPane().setBackground(Tema.FONDO);
        setLayout(new BorderLayout());
        add(panelEncabezado, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(lateral, BorderLayout.EAST);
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
        setMinimumSize(new Dimension(1100, 760));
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
        historial.add(linea.trim());
        posHistorial = historial.size();   //después del último: "línea nueva"
        escribir("> " + linea.trim());
        Comando comando = parser.parsear(linea);
        if (comando != null) {
            comando.ejecutar();
        }
    }

    //paso -1 = uno más viejo, +1 = uno más nuevo; pasando el último queda el campo vacío
    private void moverHistorial(int paso) {
        if (historial.isEmpty()) return;
        posHistorial = Math.max(0, Math.min(historial.size(), posHistorial + paso));
        campoEntrada.setText(posHistorial < historial.size() ? historial.get(posHistorial) : "");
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

    //FIN: se anuncia en la consola y los paneles (el encabezado muestra ¡GANASTE! / PERDISTE / EMPATE)
    @Override
    public void finPartida(String ganador, String motivo) {
        String nombre = cliente.getNombre();
        String resultado = ganador == null || ganador.isEmpty() ? "EMPATE"
                : ganador.equalsIgnoreCase(nombre) ? "¡GANASTE!" : "PERDISTE (ganó " + ganador + ")";
        escribir("==================================================");
        escribir("  FIN DE LA PARTIDA: " + resultado);
        escribir("  " + motivo);
        escribir("==================================================");
        SwingUtilities.invokeLater(() -> estado.notificarFin(ganador, motivo));
    }

    //se cerró la conexión: los paneles dejan de mostrar el turno y el tiempo como si siguiera la partida
    @Override
    public void desconectado() {
        SwingUtilities.invokeLater(() -> estado.notificarDesconexion());
    }

    @Override
    public void conexionRechazada(String motivo) {
        cliente.cerrar();
        escribir("[Servidor] Rechazado: " + motivo);
        escribir("Puede intentar de nuevo con: connect <ip> <nombre>");
    }
}
