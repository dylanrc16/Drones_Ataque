package com.mycompany.dron_attack.comandos;

import com.mycompany.dron_attack.red.cliente.Cliente;
import com.mycompany.dron_attack.red.models.Mensaje;

/**
 * surrender: rendirse. Gana el rival y la partida termina para los dos.
 * Se puede usar en preparación o en batalla, aunque no sea su turno.
 *
 * @author dylnr
 */
public class ComandoSurrender implements Comando {
    private final Cliente cliente;

    public ComandoSurrender(Cliente cliente) {
        this.cliente = cliente;
    }

    @Override
    public void ejecutar() {
        cliente.enviar(new Mensaje("SURRENDER", 0));
    }
}
