package com.mycompany.dron_attack.red.servidor;

import java.io.IOException;
import java.net.Socket;

/**
 * Acepta conexiones nuevas y le da a cada cliente su propio ThreadServidor.
 * Si ya hay 2 jugadores, el ThreadServidor se encarga de rechazar al tercero.
 *
 * Reusado de Zombie Escape.
 */
public class ThreadConexiones extends Thread {
    private boolean isRunning = true;
    private final ChatServer chatServer;

    public ThreadConexiones(ChatServer chatServer) {
        this.chatServer = chatServer;
    }

    @Override
    public void run() {
        while (isRunning) {
            try {
                Socket nuevoSocket = chatServer.serverSocket.accept();
                //el ThreadServidor se agrega a la lista él mismo cuando termina de conectarse
                ThreadServidor ts = new ThreadServidor(chatServer, nuevoSocket);
                ts.start();
                chatServer.log("Conexión aceptada desde " + nuevoSocket.getInetAddress().getHostAddress());
            } catch (IOException ex) {
                if (chatServer.serverSocket.isClosed()) {
                    isRunning = false;   //se apagó el servidor
                } else {
                    chatServer.log("Error aceptando una conexión: " + ex.getMessage());
                }
            }
        }
    }
}
