package com.mycompany.dron_attack.red.servidor;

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
 * En Drone Attack hay máximo 2 jugadores y casi todo va dirigido "al otro"
 * (chat, eventos), no "a todos".
 *
 * Basado en el ChatServer de Zombie Escape.
 *
 * @author dylnr
 */
public class ChatServer {
    public static final int PORT = 8084;
    public static final int MAX_JUGADORES = 2;

    ServerSocket serverSocket;
    private final ArrayList<ThreadServidor> threadServidores = new ArrayList<>();
    private ThreadConexiones threadConexiones;

    public ChatServer() {
        runServer();
    }

    private void runServer() {
        try {
            serverSocket = new ServerSocket(PORT);
            mostrarIps();
            log("Esperando a los " + MAX_JUGADORES + " jugadores...");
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
     * Revisa y registra el nombre en UN solo paso (synchronized): si dos clientes
     * mandan NOMBRE al mismo tiempo, no pueden pasar los dos el "hay campo".
     * Devuelve null si quedó registrado, o el motivo del rechazo.
     */
    synchronized String registrar(ThreadServidor ts, String nombre) {
        int registrados = 0;
        for (ThreadServidor otro : threadServidores) {
            if (otro.getNombre() == null) continue;
            registrados++;
            if (otro.getNombre().equalsIgnoreCase(nombre)) {
                return "Ya hay un jugador llamado " + otro.getNombre() + ". Use otro nombre.";
            }
        }
        if (registrados >= MAX_JUGADORES) {
            return "La partida está llena (máximo " + MAX_JUGADORES + " jugadores).";
        }
        ts.setNombre(nombre);
        return null;
    }

    synchronized int contarJugadores() {
        int cantidad = 0;
        for (ThreadServidor ts : threadServidores) {
            if (ts.getNombre() != null) cantidad++;
        }
        return cantidad;
    }

    //la conexión del rival de ts (null si todavía no hay rival registrado)
    synchronized ThreadServidor otroJugador(ThreadServidor ts) {
        for (ThreadServidor otro : threadServidores) {
            if (otro != ts && otro.getNombre() != null) return otro;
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
        if (ts.getNombre() != null) {
            log(ts.getNombre() + " se desconectó");
            if (rival != null) {
                rival.avisar(ts.getNombre() + " se desconectó");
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
}
