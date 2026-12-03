package com.mycompany.dron_attack;

import com.mycompany.dron_attack.red.cliente.Cliente;
import com.mycompany.dron_attack.vista.VentanaJuego;
import javax.swing.SwingUtilities;

/**
 * Arranca el cliente: abre la ventana del juego. La conexión se hace después
 * con el comando connect.
 *
 * @author dylnr
 */
public class MainCliente {

    public static void main(String[] args) {
        //las ventanas de Swing se crean en el hilo de Swing
        SwingUtilities.invokeLater(() -> new VentanaJuego(new Cliente()).setVisible(true));
    }
}
