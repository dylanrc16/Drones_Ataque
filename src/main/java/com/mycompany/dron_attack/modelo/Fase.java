package com.mycompany.dron_attack.modelo;

/**
 * En qué momento está la partida.
 *
 * @author dylnr
 */
public enum Fase {
    ESPERANDO,     // falta el segundo jugador
    PREPARACION,   // los dos colocan sus estructuras (place / LISTO)
    BATALLA,       // turnos alternos: send, scan, pass
    TERMINADA      // ya hay ganador
}
