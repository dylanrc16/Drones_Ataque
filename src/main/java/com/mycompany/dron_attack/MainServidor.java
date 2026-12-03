package com.mycompany.dron_attack;

import com.mycompany.dron_attack.red.servidor.ChatServer;

/**
 * Arranca el servidor. Se corre una sola vez, en la computadora que hace de servidor.
 *
 * @author dylnr
 */
public class MainServidor {

    public static void main(String[] args) {
        //ChatServer deja corriendo el hilo que acepta conexiones, así que el programa sigue vivo
        new ChatServer();
    }
}
