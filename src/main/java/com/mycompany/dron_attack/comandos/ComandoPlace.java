package com.mycompany.dron_attack.comandos;

import com.mycompany.dron_attack.red.cliente.Cliente;
import com.mycompany.dron_attack.red.models.Mensaje;

/**
 * place tipo x y: pide al servidor colocar una estructura en la base propia.
 * El servidor valida (celda libre, dentro del mapa, fase...) y responde con un INFO.
 *
 * @author dylnr
 */
public class ComandoPlace implements Comando {
    private final Cliente cliente;
    private final String tipo;
    private final int x;
    private final int y;

    public ComandoPlace(Cliente cliente, String tipo, int x, int y) {
        this.cliente = cliente;
        this.tipo = tipo;
        this.x = x;
        this.y = y;
    }

    @Override
    public void ejecutar() {
        Mensaje msg = new Mensaje("PLACE", 3);
        msg.parametros[0] = tipo;
        msg.parametros[1] = String.valueOf(x);
        msg.parametros[2] = String.valueOf(y);
        cliente.enviar(msg);
    }
}
