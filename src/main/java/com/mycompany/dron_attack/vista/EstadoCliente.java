package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.red.models.VistaJugador;

/**
 * Lo que el cliente sabe de la partida: la última VistaJugador que mandó el servidor.
 * En el paso 8 se convierte en el Subject del patrón Observer (los paneles se
 * suscriben y se actualizan solos cuando llega una vista nueva).
 *
 * @author dylnr
 */
public class EstadoCliente {
    //volatile: la escribe el hilo de Swing y la puede leer otro hilo
    private volatile VistaJugador vista;

    //null si todavía no llegó ninguna (no se ha conectado)
    public VistaJugador getVista() {
        return vista;
    }

    public void setVista(VistaJugador vista) {
        this.vista = vista;
    }
}
