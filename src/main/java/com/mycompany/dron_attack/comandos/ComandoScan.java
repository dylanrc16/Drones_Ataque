package com.mycompany.dron_attack.comandos;

import com.mycompany.dron_attack.red.cliente.Cliente;
import com.mycompany.dron_attack.red.models.Mensaje;

/**
 * scan x y: revela el área de 3x3 centrada en (x, y) de la base del rival.
 * Requiere radar activo; el servidor valida turno y energía.
 *
 * @author dylnr
 */
public class ComandoScan implements Comando {
    private final Cliente cliente;
    private final int x;
    private final int y;

    public ComandoScan(Cliente cliente, int x, int y) {
        this.cliente = cliente;
        this.x = x;
        this.y = y;
    }

    @Override
    public void ejecutar() {
        Mensaje msg = new Mensaje("SCAN", 2);
        msg.parametros[0] = String.valueOf(x);
        msg.parametros[1] = String.valueOf(y);
        cliente.enviar(msg);
    }
}
