package com.mycompany.dron_attack.red.servidor;

import com.mycompany.dron_attack.config.GameConfig;
import com.mycompany.dron_attack.modelo.EscuchaPartida;
import com.mycompany.dron_attack.modelo.Jugador;
import com.mycompany.dron_attack.modelo.Partida;
import com.mycompany.dron_attack.red.models.Mensaje;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;

/**
 * El servidor: abre el puerto, guarda las conexiones y reparte los mensajes.
 * Es dueño de la Partida y es su EscuchaPartida: cuando la Partida quiere
 * avisarle algo a un jugador, aquí se busca su conexión y se le manda.
 *
 * Orden de candados (para no tener deadlock): Partida -> ChatServer.
 * ChatServer NUNCA llama a la Partida mientras tiene su propio candado.
 *
 * Cuando una partida termina, manda FIN a los dos, los desconecta y crea una
 * Partida nueva para los siguientes dos jugadores (el servidor sigue abierto).
 *
 * Basado en el ChatServer de Zombie Escape.
 *
 * @author dylnr
 */
public class ChatServer implements EscuchaPartida {
    public static final int PORT = 8084;

    ServerSocket serverSocket;
    private final ArrayList<ThreadServidor> threadServidores = new ArrayList<>();
    private ThreadConexiones threadConexiones;
    //volatile: al terminar una partida se cambia por una nueva y los demás hilos tienen que verla
    private volatile Partida partida;

    public ChatServer() {
        partida = new Partida(this);
        runServer();
    }

    Partida getPartida() {
        return partida;
    }

    private void runServer() {
        try {
            log("Configuración: " + GameConfig.getInstance().getOrigen());
            serverSocket = new ServerSocket(PORT);
            mostrarIps();
            log("Esperando a los " + Partida.MAX_JUGADORES + " jugadores...");
            threadConexiones = new ThreadConexiones(this);
            threadConexiones.start();
        } catch (IOException ex) {
            log("Error al iniciar el servidor: " + ex.getMessage());
        }
    }

    //por ahora el log del servidor sale por consola; si después hay ventana, solo se cambia aquí
    public void log(String texto) {
        System.out.println("[Servidor] " + texto);
    }

    //escribe las IP de esta PC, para saber cuál escribir en el cliente de la otra computadora
    private void mostrarIps() {
        log("Puerto: " + PORT + ". Los jugadores de esta PC pueden usar: localhost");
        try {
            for (NetworkInterface red : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!red.isUp() || red.isLoopback()) continue;
                for (InetAddress dir : Collections.list(red.getInetAddresses())) {
                    if (dir instanceof Inet4Address) {   //solo IPv4 (las que se escriben tipo 192.168.1.15)
                        log("IP de este servidor: " + dir.getHostAddress() + "  (" + red.getDisplayName() + ")");
                    }
                }
            }
        } catch (SocketException ex) {
            log("No se pudo leer la IP de esta PC (use ipconfig)");
        }
    }

    //lo llama ThreadServidor cuando ya tiene sus streams listos
    synchronized void agregarCliente(ThreadServidor ts) {
        threadServidores.add(ts);
    }

    /**
     * Crea el Jugador y lo mete en la Partida. Partida.agregarJugador revisa
     * cupo y nombre repetido en un solo paso. Devuelve null si entró, o el motivo.
     * No es synchronized a propósito: llama a la Partida (ver orden de candados).
     */
    String registrar(ThreadServidor ts, String nombre) {
        Jugador jugador = new Jugador(nombre);
        String motivo = partida.agregarJugador(jugador);
        if (motivo == null) {
            ts.setJugador(jugador);
            partida.notificarEstado();   //ahora sí se le puede mandar su primera vista
        }
        return motivo;
    }

    //la conexión del rival de ts (null si todavía no hay rival registrado)
    synchronized ThreadServidor otroJugador(ThreadServidor ts) {
        for (ThreadServidor otro : threadServidores) {
            if (otro != ts && otro.getJugador() != null) return otro;
        }
        return null;
    }

    //la conexión de ese jugador (null si ya se desconectó)
    private synchronized ThreadServidor buscar(Jugador j) {
        for (ThreadServidor ts : threadServidores) {
            if (ts.getJugador() == j) return ts;
        }
        return null;
    }

    //lo llama ThreadServidor cuando su cliente se desconecta
    void quitar(ThreadServidor ts) {
        ThreadServidor rival;
        synchronized (this) {
            threadServidores.remove(ts);
            rival = otroJugador(ts);
        }
        Jugador jugador = ts.getJugador();
        if (jugador != null) {
            //si la partida ya terminó (FIN), el jugador ya no está en la actual: no hay nada que avisar
            boolean seguiaJugando = partida.getJugadores().contains(jugador);
            partida.quitarJugador(jugador);   //fuera del synchronized (orden de candados)
            log(jugador.getNombre() + " se desconectó");
            if (seguiaJugando && rival != null) {
                rival.avisar(jugador.getNombre() + " se desconectó");
            }
        }
    }

    //mandar un msg a todos los conectados (no espera a nadie: cada cartero lo manda)
    public synchronized void broadcast(Mensaje msg) {
        for (ThreadServidor ts : threadServidores) {
            ts.encolar(msg);
        }
    }

    //mandar un msg a un solo cliente (se le deja a su cartero)
    public void enviarA(ThreadServidor ts, Mensaje msg) {
        ts.encolar(msg);
    }

    // ======== EscuchaPartida: la Partida le avisa algo a un jugador ========

    @Override
    public void avisar(Jugador jugador, String texto) {
        ThreadServidor ts = buscar(jugador);
        if (ts != null) ts.avisar(texto);
    }

    //a cada jugador conectado se le manda SU vista (nunca la misma para los dos)
    @Override
    public void estadoCambio() {
        for (Jugador j : partida.getJugadores()) {
            ThreadServidor ts = buscar(j);
            if (ts == null) continue;
            Mensaje msg = new Mensaje("ESTADO", 0);
            msg.objeto = partida.vistaPara(j);
            ts.ponerEstado(msg);   //si la anterior no había salido, el cartero manda solo esta
        }
    }

    //FIN [ganador ("" si es empate), motivo] a los dos; después se cierran sus conexiones
    //(en otro hilo: aquí se tiene el candado de la Partida y cerrar espera a que salga lo pendiente)
    @Override
    public void finPartida(Jugador ganador, String motivo) {
        String nombreGanador = ganador == null ? "" : ganador.getNombre();
        log("Fin de la partida. " + (ganador == null ? "Empate" : "Ganó " + nombreGanador) + ". " + motivo);
        ArrayList<ThreadServidor> aCerrar = new ArrayList<>();
        for (Jugador j : partida.getJugadores()) {
            ThreadServidor ts = buscar(j);
            if (ts == null) continue;
            Mensaje fin = new Mensaje("FIN", 2);
            fin.parametros[0] = nombreGanador;
            fin.parametros[1] = motivo;
            enviarA(ts, fin);
            aCerrar.add(ts);
        }
        partida = new Partida(this);   //la siguiente pareja ya juega en una partida nueva
        log("Partida nueva: esperando a los " + Partida.MAX_JUGADORES + " jugadores...");
        new Thread(() -> {
            for (ThreadServidor ts : aCerrar) {
                ts.terminarConexion();
            }
        }, "cerrar-partida").start();
    }

    @Override
    public void evento(Jugador jugador, String tipo, String texto) {
        log("[" + tipo + "] " + jugador.getNombre() + ": " + texto);
        ThreadServidor ts = buscar(jugador);
        if (ts == null) return;
        Mensaje msg = new Mensaje("EVENTO", 2);
        msg.parametros[0] = tipo;
        msg.parametros[1] = texto;
        enviarA(ts, msg);
    }
}
