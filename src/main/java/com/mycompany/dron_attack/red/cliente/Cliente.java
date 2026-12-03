package com.mycompany.dron_attack.red.cliente;

import com.mycompany.dron_attack.red.models.Mensaje;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * La conexión del jugador con el servidor. Manda mensajes; lo que llega
 * lo lee ThreadCliente.
 *
 * Basado en el Cliente de Zombie Escape.
 *
 * @author dylnr
 */
public class Cliente {
    public static final int PORT = 8084;
    private static final int TIEMPO_CONEXION = 3000;   //ms: si en 3 s no responde, la IP está mal o el servidor no está

    private Socket socket;
    private ThreadCliente threadCliente;
    private ObjectOutputStream escritorDeObjetos;
    private String nombre;

    //a quién le avisa ThreadCliente lo que llega
    //volatile: la cambia el hilo de la ventana y la lee ThreadCliente
    private volatile EscuchaCliente escucha;

    public String getNombre() {
        return nombre;
    }

    public EscuchaCliente getEscucha() {
        return escucha;
    }

    public void setEscucha(EscuchaCliente escucha) {
        this.escucha = escucha;
    }

    //true si hay un socket abierto con el servidor
    public boolean isConectado() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    //devuelve false si no se pudo conectar (servidor apagado, IP mala...)
    public boolean conectarCliente(String ip, String nombre) {
        try {
            //connect con tiempo límite: sin esto, una IP equivocada deja todo trabado ~20 s
            socket = new Socket();
            socket.connect(new InetSocketAddress(ip, PORT), TIEMPO_CONEXION);
            escritorDeObjetos = new ObjectOutputStream(socket.getOutputStream());

            //si al otro lado hay algo que acepta la conexión pero no responde,
            //no esperamos para siempre: 5 s y se da por fallida
            socket.setSoTimeout(TIEMPO_CONEXION + 2000);
            threadCliente = new ThreadCliente(this, socket);
            socket.setSoTimeout(0);   //ya conectados: puede haber silencios largos
            threadCliente.start();

            this.nombre = nombre;
            Mensaje msg = new Mensaje("NOMBRE", 1);
            msg.parametros[0] = nombre;
            enviar(msg);
            return true;
        } catch (IOException ex) {
            System.out.println("No se pudo conectar con " + ip + ":" + PORT + " -> " + ex.getMessage());
            cerrar();   //no dejar un socket a medio abrir
            return false;
        }
    }

    //cierra la conexión (por ejemplo, cuando el servidor nos rechazó)
    public void cerrar() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ex) {
            //ya estaba cerrada
        }
    }

    public void enviarChat(String texto) {
        Mensaje msg = new Mensaje("CHAT", 1);
        msg.parametros[0] = texto;
        enviar(msg);
    }

    //público: cada Comando (paso 3) arma su propio Mensaje y lo manda por aquí.
    //synchronized: dos hilos podrían querer mandar al mismo tiempo
    public synchronized void enviar(Mensaje msg) {
        try {
            escritorDeObjetos.reset();
            escritorDeObjetos.writeObject(msg);
            escritorDeObjetos.flush();
        } catch (IOException ex) {
            if (escucha != null) escucha.mostrarMensaje("No se pudo enviar: sin conexión");
        }
    }
}
