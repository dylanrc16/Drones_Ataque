package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.red.models.VistaJugador;
import java.util.ArrayList;
import java.util.List;

/**
 * Patrón Observer: el Subject. Guarda lo que el cliente sabe de la partida (la
 * última VistaJugador) y avisa a todos sus observadores cuando algo cambia.
 *
 * No sabe qué paneles existen: para agregar uno nuevo basta con que implemente
 * ObservadorEstado y se suscriba con agregarObservador().
 *
 * Se usa solo desde el hilo de Swing (la ventana pasa todo por invokeLater).
 *
 * @author dylnr
 */
public class EstadoCliente {
    private final List<ObservadorEstado> observadores = new ArrayList<>();
    //volatile: la puede leer otro hilo (por ejemplo, el comando status)
    private volatile VistaJugador vista;

    public void agregarObservador(ObservadorEstado o) {
        observadores.add(o);
    }

    public void quitarObservador(ObservadorEstado o) {
        observadores.remove(o);
    }

    //null si todavía no llegó ninguna (no se ha conectado)
    public VistaJugador getVista() {
        return vista;
    }

    //llegó una vista nueva: se guarda y se avisa a todos
    public void setVista(VistaJugador vista) {
        this.vista = vista;
        for (ObservadorEstado o : observadores) {
            o.actualizar(vista);
        }
    }

    //terminó la partida: se avisa a todos
    public void notificarFin(String ganador, String motivo) {
        for (ObservadorEstado o : observadores) {
            o.finPartida(ganador, motivo);
        }
    }

    //se cerró la conexión con el servidor: se avisa a todos
    public void notificarDesconexion() {
        for (ObservadorEstado o : observadores) {
            o.desconectado();
        }
    }

    //llegó un evento del servidor: se avisa a todos
    public void notificarEvento(String tipo, String texto) {
        for (ObservadorEstado o : observadores) {
            o.eventoRecibido(tipo, texto);
        }
    }
}
