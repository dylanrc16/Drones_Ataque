package com.mycompany.dron_attack.comandos;

import com.mycompany.dron_attack.red.cliente.Cliente;
import com.mycompany.dron_attack.red.models.Mensaje;

/**
 * listo: avisa que terminó de colocar. El servidor revisa que tenga una de cada
 * estructura; cuando los dos están listos, empieza la batalla.
 *
 * @author dylnr
 */
public class ComandoListo implements Comando {
    private final Cliente cliente;

    public ComandoListo(Cliente cliente) {
        this.cliente = cliente;
    }

    @Override
    public void ejecutar() {
        cliente.enviar(new Mensaje("LISTO", 0));
    }
}
