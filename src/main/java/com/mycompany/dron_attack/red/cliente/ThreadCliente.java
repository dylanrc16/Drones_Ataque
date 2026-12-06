package com.mycompany.dron_attack.red.cliente;

import com.mycompany.dron_attack.red.models.Mensaje;
import com.mycompany.dron_attack.red.models.VistaJugador;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;

/**
 * Hilo que escucha al servidor y le pasa lo que llega a la EscuchaCliente.
 *
 * Basado en el ThreadCliente de Zombie Escape.
 *
 * @author dylnr
 */
public class ThreadCliente extends Thread {
    private boolean isRunning = true;
    private boolean finRecibido;   //después del FIN, que se cierre la conexión es lo normal
    private final Cliente cliente;
    private final ObjectInputStream lectorDeObjetos;

    //throws: si el servidor no responde, Cliente se entera y avisa que no se pudo conectar
    public ThreadCliente(Cliente cliente, Socket socket) throws IOException {
        this.cliente = cliente;
        lectorDeObjetos = new ObjectInputStream(socket.getInputStream());
    }

    @Override
    public void run() {
        while (isRunning) {
            try {
                Mensaje msg = (Mensaje) lectorDeObjetos.readObject();
                EscuchaCliente escucha = cliente.getEscucha();
                if (escucha == null || msg == null || msg.tipo == null) continue;

                if (msg.tipo.equals("ESTADO")) {
                    //la vista nueva de la partida (distinta para cada jugador)
                    escucha.mostrarEstado((VistaJugador) msg.objeto);
                } else if (msg.tipo.equals("CHAT")) {
                    //lo escribió el rival
                    escucha.mostrarMensaje("[Enemigo]: " + msg.parametros[0]);
                } else if (msg.tipo.equals("INFO")) {
                    //aviso del servidor solo para mí
                    escucha.mostrarMensaje("[Servidor] " + msg.parametros[0]);
                } else if (msg.tipo.equals("EVENTO")) {
                    //algo que pasó en la partida: [0] tipo (TURNO, ATACADO...), [1] texto
                    escucha.mostrarEvento(msg.parametros[0], msg.parametros[1]);
                } else if (msg.tipo.equals("FIN")) {
                    //terminó la partida; enseguida el servidor cierra la conexión
                    finRecibido = true;
                    escucha.finPartida(msg.parametros[0], msg.parametros[1]);
                } else if (msg.tipo.equals("RECHAZO")) {
                    //no nos dejaron entrar: el servidor cierra la conexión
                    isRunning = false;
                    escucha.conexionRechazada(msg.parametros[0]);
                }
            } catch (IOException ex) {
                if (!isRunning) break;   //ya se había terminado (por ejemplo, después de un RECHAZO)
                isRunning = false;
                cliente.cerrar();   //así isConectado() da false y se puede volver a usar connect
                EscuchaCliente escucha = cliente.getEscucha();
                if (escucha != null) {
                    escucha.mostrarMensaje(finRecibido
                            ? "[Servidor] Desconectado. Para jugar otra partida: connect <ip> <nombre>"
                            : "[Servidor] Se perdió la conexión");
                    escucha.desconectado();
                }
            } catch (ClassNotFoundException ex) {
                System.out.println("Llegó un objeto desconocido: " + ex.getMessage());
            }
        }
    }
}
