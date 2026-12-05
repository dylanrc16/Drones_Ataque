package com.mycompany.dron_attack.modelo;

/**
 * Lo implementa el servidor (ChatServer). Así Partida puede avisarle algo a un
 * jugador sin saber nada de sockets: el modelo no depende de la red y se puede
 * probar solo.
 *
 * @author dylnr
 */
public interface EscuchaPartida {
    // resultado o error de una acción, solo para ese jugador (mensaje INFO)
    void avisar(Jugador jugador, String texto);

    // algo que le pasó a ese jugador (mensaje EVENTO): TURNO, ATACADO, ...
    void evento(Jugador jugador, String tipo, String texto);

    // algo cambió en la partida: hay que mandarle a cada jugador su VistaJugador nueva
    void estadoCambio();

    // la partida terminó: ganador (null = empate) y por qué. El servidor manda FIN y desconecta a los dos
    void finPartida(Jugador ganador, String motivo);
}
