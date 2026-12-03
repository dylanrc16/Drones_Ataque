package com.mycompany.dron_attack.modelo;

import java.util.ArrayList;

/**
 * El árbitro del juego (vive en el servidor): los 2 jugadores, la fase y el turno.
 * Todos los métodos son synchronized porque los llaman los hilos de los dos
 * clientes al mismo tiempo. Las acciones siguen el orden validar -> actuar -> notificar.
 *
 * En este paso solo está el esqueleto; place/LISTO, send y scan se agregan
 * en los pasos 5, 6 y 7.
 *
 * @author dylnr
 */
public class Partida {
    public static final int MAX_JUGADORES = 2;

    private final ArrayList<Jugador> jugadores = new ArrayList<>();
    private Fase fase = Fase.ESPERANDO;
    private int turno;   // índice en jugadores de quien juega

    public synchronized Fase getFase() {
        return fase;
    }

    //copia: quien la recorra no choca con otro hilo que agregue o quite
    public synchronized ArrayList<Jugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    //false si ya hay 2 jugadores o la partida ya empezó
    public synchronized boolean agregarJugador(Jugador j) {
        if (jugadores.size() >= MAX_JUGADORES || fase != Fase.ESPERANDO) return false;
        jugadores.add(j);
        if (jugadores.size() == MAX_JUGADORES) {
            fase = Fase.PREPARACION;
        }
        return true;
    }

    //si alguien se va en plena partida, se termina (el ganador se anuncia en el paso 9);
    //si se va antes de la batalla, se vuelve a esperar a otro jugador
    public synchronized void quitarJugador(Jugador j) {
        if (!jugadores.remove(j)) return;
        if (fase == Fase.BATALLA) {
            fase = Fase.TERMINADA;
        } else if (fase == Fase.PREPARACION) {
            fase = Fase.ESPERANDO;
        }
    }

    //el otro jugador (null si todavía no hay)
    public synchronized Jugador getRival(Jugador j) {
        for (Jugador otro : jugadores) {
            if (otro != j) return otro;
        }
        return null;
    }

    public synchronized Jugador getJugadorEnTurno() {
        if (fase != Fase.BATALLA) return null;
        return jugadores.get(turno);
    }

    public synchronized boolean esSuTurno(Jugador j) {
        return getJugadorEnTurno() == j;
    }

    //lo usa el paso 5 cuando los dos mandan LISTO; empieza el primero que se conectó
    synchronized void iniciarBatalla() {
        fase = Fase.BATALLA;
        turno = 0;
    }

    //pasa el turno al rival y le recarga la energía
    public synchronized void cambiarTurno() {
        if (fase != Fase.BATALLA) return;
        turno = (turno + 1) % jugadores.size();
        jugadores.get(turno).recargar();
    }
}
