package com.mycompany.dron_attack.comandos;

import com.mycompany.dron_attack.red.cliente.Cliente;

/**
 * chat texto: manda el texto al rival por la misma conexión del juego.
 * No revisa turnos: el chat funciona siempre.
 *
 * @author dylnr
 */
public class ComandoChat implements Comando {
    private final Cliente cliente;
    private final String texto;
    private final Salida salida;

    public ComandoChat(Cliente cliente, String texto, Salida salida) {
        this.cliente = cliente;
        this.texto = texto;
        this.salida = salida;
    }

    @Override
    public void ejecutar() {
        cliente.enviarChat(texto);
        salida.escribir("[Tú]: " + texto);
    }
}
