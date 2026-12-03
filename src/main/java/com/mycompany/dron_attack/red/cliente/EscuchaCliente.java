package com.mycompany.dron_attack.red.cliente;

/**
 * Lo implementa quien muestra las cosas al jugador (por ahora la consola de
 * MainCliente; después, la ventana). Así ThreadCliente avisa lo que llega del
 * servidor sin saber qué hay del otro lado.
 *
 * @author dylnr
 */
public interface EscuchaCliente {
    void mostrarMensaje(String texto);        // chat o aviso del servidor
    void conexionRechazada(String motivo);    // el servidor no lo dejó entrar (nombre repetido, partida llena...)
}
