package com.mycompany.dron_attack.red.cliente;

import com.mycompany.dron_attack.red.models.VistaJugador;

/**
 * Lo implementa quien muestra las cosas al jugador (la ventana). Así ThreadCliente
 * avisa lo que llega del servidor sin saber qué hay del otro lado.
 *
 * @author dylnr
 */
public interface EscuchaCliente {
    void mostrarMensaje(String texto);        // chat o aviso del servidor
    void mostrarEstado(VistaJugador vista);   // llegó una vista nueva de la partida (ESTADO)
    void mostrarEvento(String tipo, String texto);   // algo pasó en la partida (EVENTO): TURNO, ATACADO...
    void conexionRechazada(String motivo);
    void desconectado();   // se cerró la conexión con el servidor (se cayó, o después del FIN)
    void finPartida(String ganador, String motivo);   // FIN: ganador ("" = empate) y por qué; después el servidor desconecta    // el servidor no lo dejó entrar (nombre repetido, partida llena...)
}
