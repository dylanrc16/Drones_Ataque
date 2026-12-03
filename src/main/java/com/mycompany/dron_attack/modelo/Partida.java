package com.mycompany.dron_attack.modelo;

import com.mycompany.dron_attack.config.GameConfig;
import java.util.ArrayList;

/**
 * El árbitro del juego (vive en el servidor): los 2 jugadores, la fase y el turno.
 * Todos los métodos son synchronized porque los llaman los hilos de los dos
 * clientes al mismo tiempo. Las acciones siguen el orden validar -> actuar -> notificar.
 *
 * Para avisar a los jugadores usa una EscuchaPartida (el servidor), así no sabe de sockets.
 *
 * @author dylnr
 */
public class Partida {
    public static final int MAX_JUGADORES = 2;

    private final ArrayList<Jugador> jugadores = new ArrayList<>();
    private final EscuchaPartida escucha;
    private Fase fase = Fase.ESPERANDO;
    private int turno;   // índice en jugadores de quien juega

    //sin escucha: para probar el modelo solo (no avisa nada)
    public Partida() {
        this(null);
    }

    public Partida(EscuchaPartida escucha) {
        this.escucha = escucha;
    }

    public synchronized Fase getFase() {
        return fase;
    }

    //copia: quien la recorra no choca con otro hilo que agregue o quite
    public synchronized ArrayList<Jugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    /**
     * Revisa y agrega en un solo paso (synchronized): si dos clientes entran a la
     * vez, no pueden pasar los dos. Devuelve null si entró, o el motivo del rechazo.
     */
    public synchronized String agregarJugador(Jugador j) {
        if (fase == Fase.BATALLA || fase == Fase.TERMINADA) {
            return "La partida ya empezó.";
        }
        if (jugadores.size() >= MAX_JUGADORES) {
            return "La partida está llena (máximo " + MAX_JUGADORES + " jugadores).";
        }
        for (Jugador otro : jugadores) {
            //sin importar mayúsculas: "ana" y "Ana" se confundirían
            if (otro.getNombre().equalsIgnoreCase(j.getNombre())) {
                return "Ya hay un jugador llamado " + otro.getNombre() + ". Use otro nombre.";
            }
        }
        jugadores.add(j);
        if (jugadores.size() == MAX_JUGADORES) {
            fase = Fase.PREPARACION;
        }
        return null;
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

    // ======== Fase de preparación ========

    //se puede armar la base mientras llega el rival (ESPERANDO) o ya con él (PREPARACION)
    private boolean enPreparacion() {
        return fase == Fase.ESPERANDO || fase == Fase.PREPARACION;
    }

    //PLACE: colocar una estructura en la base propia
    public synchronized void colocar(Jugador j, String tipoTexto, int x, int y) {
        //validar
        if (!enPreparacion()) {
            avisar(j, "Ya no se pueden colocar estructuras: la batalla empezó.");
            return;
        }
        if (j.isListo()) {
            avisar(j, "Ya marcó listo: su base no se puede cambiar.");
            return;
        }
        TipoEstructura tipo = TipoEstructura.desdeTexto(tipoTexto);
        if (tipo == null) {
            avisar(j, "Tipo desconocido: " + tipoTexto + ". Use: cuartel, radar, torre o deposito.");
            return;
        }
        Mapa mapa = j.getMapa();
        if (!mapa.dentro(x, y)) {
            int max = mapa.getTamano() - 1;
            avisar(j, "(" + x + "," + y + ") está fuera del mapa: x e y van de 0 a " + max + ".");
            return;
        }
        if (!mapa.getCelda(x, y).estaVacia()) {
            avisar(j, "En (" + x + "," + y + ") ya hay: " + mapa.getCelda(x, y).getTipo().getComando() + ".");
            return;
        }
        int maximo = GameConfig.getInstance().getMaxEstructuras();
        if (mapa.contarEstructuras() >= maximo) {
            avisar(j, "Ya colocó el máximo de " + maximo + " estructuras.");
            return;
        }
        //actuar
        mapa.colocar(tipo, x, y);
        //notificar
        String texto = "Colocado: " + tipo.getComando() + " en (" + x + "," + y + "). Estructuras: "
                + mapa.contarEstructuras() + "/" + maximo + ". ";
        if (j.tieneUnaDeCada()) {
            texto += "Ya tiene una de cada: escriba listo cuando quiera empezar.";
        } else {
            texto += "Faltan: " + faltantes(j) + ".";
        }
        avisar(j, texto);
    }

    //LISTO: terminó de colocar. Cuando los dos están listos, empieza la batalla
    public synchronized void listo(Jugador j) {
        //validar
        if (!enPreparacion()) {
            avisar(j, "La batalla ya empezó.");
            return;
        }
        if (j.isListo()) {
            avisar(j, "Ya estaba listo. Esperando al rival...");
            return;
        }
        if (!j.tieneUnaDeCada()) {
            avisar(j, "Necesita al menos una de cada estructura. Faltan: " + faltantes(j) + ".");
            return;
        }
        //actuar
        j.setListo(true);
        //notificar
        Jugador rival = getRival(j);
        avisar(j, "Listo. Esperando al rival...");
        if (rival != null) {
            avisar(rival, j.getNombre() + " terminó de colocar.");
        }
        if (jugadores.size() == MAX_JUGADORES && rival.isListo()) {
            iniciarBatalla();
        }
    }

    //las estructuras que le faltan, por ejemplo "torre, deposito"
    private String faltantes(Jugador j) {
        String texto = "";
        for (TipoEstructura t : TipoEstructura.values()) {
            if (j.getMapa().contarActivas(t) == 0) {
                texto += (texto.isEmpty() ? "" : ", ") + t.getComando();
            }
        }
        return texto;
    }

    // ======== Turnos ========

    //empieza el primero que se conectó
    synchronized void iniciarBatalla() {
        fase = Fase.BATALLA;
        turno = 0;
        Jugador primero = jugadores.get(0);
        Jugador segundo = jugadores.get(1);
        evento(primero, "TURNO", "¡Empieza la batalla! Es tu turno. Energía: " + primero.getEnergia());
        evento(segundo, "TURNO", "¡Empieza la batalla! Turno de " + primero.getNombre() + ".");
    }

    //pasa el turno al rival y le recarga la energía
    public synchronized void cambiarTurno() {
        if (fase != Fase.BATALLA) return;
        turno = (turno + 1) % jugadores.size();
        jugadores.get(turno).recargar();
    }

    // ======== Avisos (si no hay escucha, no se avisa nada) ========

    private void avisar(Jugador j, String texto) {
        if (escucha != null) escucha.avisar(j, texto);
    }

    private void evento(Jugador j, String tipo, String texto) {
        if (escucha != null) escucha.evento(j, tipo, texto);
    }
}
