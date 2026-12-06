package com.mycompany.dron_attack.red.servidor;

import com.mycompany.dron_attack.config.GameConfig;
import com.mycompany.dron_attack.modelo.Jugador;
import com.mycompany.dron_attack.red.models.Mensaje;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Un hilo por cliente: lee lo que manda y decide qué hacer.
 * Para escribir no toca el socket: se lo deja a su HiloEnvio (el cartero).
 *
 * Basado en el ThreadServidor de Zombie Escape.
 *
 * @author dylnr
 */
public class ThreadServidor extends Thread {
    //si en este tiempo el cliente no se presenta (NOMBRE), se le cierra la conexión
    private static final int ESPERA_SALUDO = 10000;   //ms

    private boolean isRunning = true;
    private final ChatServer chatServer;
    private final Socket socket;
    private ObjectInputStream lectorDeObjetos;
    private ObjectOutputStream escritorDeObjetos;
    //null hasta que el servidor acepta su NOMBRE.
    //volatile: lo escribe este hilo y lo leen los otros (ChatServer, el del rival)
    private volatile Jugador jugador;
    private String nombre;     //copia del nombre, para los logs
    private HiloEnvio envio;   //el "cartero": el único que escribe en el socket de este cliente

    //el constructor no lee ni escribe nada: así el hilo que acepta conexiones
    //nunca se queda esperando a un cliente que no manda nada
    public ThreadServidor(ChatServer chatServer, Socket socket) {
        this.chatServer = chatServer;
        this.socket = socket;
    }

    Jugador getJugador() {
        return jugador;
    }

    //solo lo llama ChatServer.registrar(), cuando la Partida ya lo aceptó
    void setJugador(Jugador jugador) {
        this.nombre = jugador.getNombre();
        this.jugador = jugador;
    }

    //chat, avisos, eventos: se le dejan al cartero, que los manda en orden
    void encolar(Mensaje msg) {
        if (envio != null) envio.encolar(msg);
    }

    //la vista del jugador: si la anterior no había salido, se reemplaza
    void ponerEstado(Mensaje msg) {
        if (envio != null) envio.ponerEstado(msg);
    }

    @Override
    public void run() {
        try {
            //los streams se crean aquí, en el hilo de ESTE cliente.
            //Primero el de salida: así el cliente recibe enseguida la cabecera y no se traba
            socket.setSoTimeout(ESPERA_SALUDO);
            escritorDeObjetos = new ObjectOutputStream(socket.getOutputStream());
            envio = new HiloEnvio(escritorDeObjetos, "cliente");
            envio.start();
            lectorDeObjetos = new ObjectInputStream(socket.getInputStream());
            chatServer.agregarCliente(this);

            while (isRunning) {
                try {
                    Mensaje msg = (Mensaje) lectorDeObjetos.readObject();
                    procesar(msg);
                } catch (ClassNotFoundException ex) {
                    chatServer.log("Llegó un objeto desconocido: " + ex.getMessage());
                } catch (RuntimeException ex) {
                    //un mensaje raro NO mata la conexión: se ignora ese mensaje
                    chatServer.log("Mensaje inválido de " + (nombre == null ? "un cliente" : nombre) + ": " + ex);
                }
            }
        } catch (IOException ex) {
            //el cliente cerró la ventana, se cayó la red o no se presentó a tiempo
        } finally {
            //finally: se ejecuta SIEMPRE, salga como salga el hilo. Así nunca queda un jugador fantasma
            chatServer.quitar(this);
            if (envio != null) envio.terminar(1000);   //que salga lo pendiente (ej. el RECHAZO) antes de cerrar
            try {
                socket.close();
            } catch (IOException ex) {
                //ya estaba cerrado
            }
        }
    }

    //procesar el mensaje recibido desde el cliente
    private void procesar(Mensaje msg) {
        if (msg == null || msg.tipo == null) return;
        if (msg.tipo.equals("NOMBRE")) {
            registrar(msg);
        } else if (jugador == null) {
            //sin NOMBRE primero no se acepta nada más
        } else if (!chatServer.getPartida().getJugadores().contains(jugador)) {
            //su partida ya terminó (FIN) y la conexión se está cerrando: no debe tocar la partida nueva
        } else if (msg.tipo.equals("CHAT")) {
            chat(msg);
        } else if (msg.tipo.equals("PLACE")) {
            colocar(msg);
        } else if (msg.tipo.equals("LISTO")) {
            chatServer.getPartida().listo(jugador);
        } else if (msg.tipo.equals("SEND")) {
            enviarDron(msg);
        } else if (msg.tipo.equals("SCAN")) {
            escanear(msg);
        } else if (msg.tipo.equals("PASS")) {
            chatServer.getPartida().pasar(jugador);
        } else if (msg.tipo.equals("SURRENDER")) {
            chatServer.getPartida().rendirse(jugador);
        } else {
            avisar("Comando desconocido para el servidor: " + msg.tipo);
        }
    }

    //parametros[i] sin riesgo: null si el mensaje trae menos parámetros de los esperados
    private String param(Mensaje msg, int i) {
        if (msg.parametros == null || i >= msg.parametros.length) return null;
        return msg.parametros[i];
    }

    //parseInt protegido: null si falta o no es un número
    private Integer entero(String texto) {
        if (texto == null) return null;
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    //NOMBRE: si hay campo y el nombre no está repetido, queda registrado
    private void registrar(Mensaje msg) {
        if (jugador != null) return;   //ya estaba registrado
        String nombrePedido = param(msg, 0);
        nombrePedido = nombrePedido == null ? null : nombrePedido.trim();
        //el servidor valida aunque el cliente ya lo haya hecho: alguien podría usar otro cliente
        String problema = GameConfig.problemaNombre(nombrePedido);
        if (problema != null) {
            rechazar(problema);
            return;
        }

        String motivo = chatServer.registrar(this, nombrePedido);
        if (motivo != null) {
            rechazar(motivo);
            return;
        }
        try {
            socket.setSoTimeout(0);   //ya se presentó: de aquí en adelante puede estar callado lo que quiera
        } catch (IOException ex) {
            //si falla, la conexión ya se cerró y el ciclo de run() lo va a notar
        }
        chatServer.log("Se conectó " + nombre);
        avisar("Bienvenido, " + nombre);

        ThreadServidor rival = chatServer.otroJugador(this);
        if (rival == null) {
            avisar("Esperando al otro jugador...");
        } else {
            avisar("Tu rival es " + rival.getJugador().getNombre());
            rival.avisar("Tu rival es " + nombre);
            chatServer.log("Ya están los 2 jugadores");
        }
        avisar("Coloque sus estructuras con: place <tipo> <x> <y>   (escriba help)");
    }

    //PLACE tipo x y: aquí solo se revisa que x e y sean números; las reglas del juego las revisa Partida
    private void colocar(Mensaje msg) {
        String tipo = param(msg, 0);
        Integer x = entero(param(msg, 1));
        Integer y = entero(param(msg, 2));
        if (vacio(tipo) || x == null || y == null) {
            avisar("Uso: place <tipo> <x> <y>   (x e y son números)");
            return;
        }
        chatServer.getPartida().colocar(jugador, tipo, x, y);
    }

    //CHAT: el texto le llega solo al rival (el cliente lo muestra como [Enemigo]: texto)
    private void chat(Mensaje msg) {
        String texto = param(msg, 0);
        if (vacio(texto)) return;
        if (texto.length() > GameConfig.MAX_LARGO_CHAT) {
            texto = texto.substring(0, GameConfig.MAX_LARGO_CHAT);   //el cliente ya avisa; esto es por si acaso
        }
        ThreadServidor rival = chatServer.otroJugador(this);
        if (rival == null) {
            avisar("Todavía no hay rival conectado: nadie recibió el mensaje.");
            return;
        }
        Mensaje chat = new Mensaje("CHAT", 1);
        chat.parametros[0] = texto;
        chatServer.enviarA(rival, chat);
        chatServer.log("(chat) " + nombre + ": " + texto);
    }

    //SEND tipo x y [direccion]: x e y pueden faltar (multishot), pero si vienen tienen que ser números
    private void enviarDron(Mensaje msg) {
        String tipo = param(msg, 0);
        String textoX = param(msg, 1);
        String textoY = param(msg, 2);
        Integer x = entero(textoX);
        Integer y = entero(textoY);
        if (vacio(tipo) || (textoX != null && x == null) || (textoY != null && y == null)) {
            avisar("Uso: send <tipo> <x> <y> [direccion]   (x e y son números)");
            return;
        }
        chatServer.getPartida().enviar(jugador, tipo, x, y, param(msg, 3));
    }

    //SCAN x y
    private void escanear(Mensaje msg) {
        Integer x = entero(param(msg, 0));
        Integer y = entero(param(msg, 1));
        if (x == null || y == null) {
            avisar("Uso: scan <x> <y>   (x e y son números)");
            return;
        }
        chatServer.getPartida().escanear(jugador, x, y);
    }

    //RECHAZO: el cliente muestra el motivo; aquí se termina el hilo y se cierra el socket
    private void rechazar(String motivo) {
        chatServer.log("Conexión rechazada: " + motivo);
        Mensaje rechazo = new Mensaje("RECHAZO", 1);
        rechazo.parametros[0] = motivo;
        chatServer.enviarA(this, rechazo);
        isRunning = false;
    }

    /**
     * Al terminar la partida: deja salir lo pendiente (la vista final y el FIN)
     * y cierra el socket. El ciclo de run() lo nota y el hilo termina.
     */
    void terminarConexion() {
        isRunning = false;
        if (envio != null) envio.terminar(2000);
        try {
            socket.close();
        } catch (IOException ex) {
            //ya estaba cerrado
        }
    }

    //mensaje INFO solo para este cliente
    void avisar(String texto) {
        Mensaje info = new Mensaje("INFO", 1);
        info.parametros[0] = texto;
        chatServer.enviarA(this, info);
    }
}
