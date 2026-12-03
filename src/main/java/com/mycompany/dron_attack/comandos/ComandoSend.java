package com.mycompany.dron_attack.comandos;

import com.mycompany.dron_attack.red.cliente.Cliente;
import com.mycompany.dron_attack.red.models.Mensaje;

/**
 * send tipo x y [direccion]: pide al servidor lanzar un dron contra la base del rival.
 * x e y son null para el multishot. El servidor valida turno, energía, cuartel, torre...
 *
 * @author dylnr
 */
public class ComandoSend implements Comando {
    private final Cliente cliente;
    private final String tipo;
    private final Integer x;
    private final Integer y;
    private final String direccion;

    public ComandoSend(Cliente cliente, String tipo, Integer x, Integer y, String direccion) {
        this.cliente = cliente;
        this.tipo = tipo;
        this.x = x;
        this.y = y;
        this.direccion = direccion;
    }

    @Override
    public void ejecutar() {
        Mensaje msg = new Mensaje("SEND", 4);
        msg.parametros[0] = tipo;
        msg.parametros[1] = x == null ? null : String.valueOf(x);
        msg.parametros[2] = y == null ? null : String.valueOf(y);
        msg.parametros[3] = direccion;
        cliente.enviar(msg);
    }
}
