package com.mycompany.dron_attack.comandos;

import com.mycompany.dron_attack.red.cliente.Cliente;
import com.mycompany.dron_attack.red.models.Mensaje;

/**
 * pass: termina el turno (el rival recibe su energía y juega).
 *
 * @author dylnr
 */
public class ComandoPass implements Comando {
    private final Cliente cliente;

    public ComandoPass(Cliente cliente) {
        this.cliente = cliente;
    }

    @Override
    public void ejecutar() {
        cliente.enviar(new Mensaje("PASS", 0));
    }
}
