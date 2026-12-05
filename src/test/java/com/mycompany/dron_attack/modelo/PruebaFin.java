package com.mycompany.dron_attack.modelo;

import com.mycompany.dron_attack.red.models.VistaJugador;

/**
 * Prueba del fin de la partida (paso 10, parte B), SIN red (Run File en NetBeans):
 * victoria al destruir todo, surrender, desconexión y límite de turnos con score.
 *
 * @author dylnr
 */
public class PruebaFin {
    private static int fallas = 0;

    private static void revisar(String que, boolean resultado) {
        System.out.println((resultado ? "  OK    " : "  FALLA ") + que);
        if (!resultado) fallas++;
    }

    //recuerda cómo terminó la partida
    private static class Fin implements EscuchaPartida {
        boolean termino;
        Jugador ganador;
        String motivo;
        int veces;

        @Override
        public void avisar(Jugador jugador, String texto) {
        }

        @Override
        public void evento(Jugador jugador, String tipo, String texto) {
        }

        @Override
        public void estadoCambio() {
        }

        @Override
        public void finPartida(Jugador ganador, String motivo) {
            termino = true;
            this.ganador = ganador;
            this.motivo = motivo;
            veces++;
        }
    }

    private static void armarBase(Jugador j) {
        j.getMapa().colocar(TipoEstructura.CUARTEL, 0, 0);
        j.getMapa().colocar(TipoEstructura.RADAR, 1, 0);
        j.getMapa().colocar(TipoEstructura.TORRE, 0, 1);
        j.getMapa().colocar(TipoEstructura.DEPOSITO, 1, 1);
    }

    //una partida nueva ya en batalla, con las 4 estructuras juntas en la esquina
    private static Partida nueva(Fin fin, Jugador ana, Jugador beto) {
        Partida p = new Partida(fin);
        p.agregarJugador(ana);
        p.agregarJugador(beto);
        armarBase(ana);
        armarBase(beto);
        p.listo(ana);
        p.listo(beto);
        return p;
    }

    public static void main(String[] args) {
        System.out.println("== Victoria: destruir todas las estructuras");
        Fin fin = new Fin();
        Jugador ana = new Jugador("Ana");
        Jugador beto = new Jugador("Beto");
        Partida partida = nueva(fin, ana, beto);
        partida.enviar(ana, "explosive", 1, 1, null);   //3x3 desde (0,0): las 4 estructuras de Beto
        revisar("la partida terminó", fin.termino && partida.getFase() == Fase.TERMINADA);
        revisar("ganó Ana", fin.ganador == ana);
        revisar("motivo: destruyó todo", fin.motivo != null && fin.motivo.contains("destruyó todas"));
        VistaJugador vb = partida.vistaPara(beto);
        revisar("Beto ve TODA la base de Ana al final (sin niebla)", sinNiebla(vb.getMapaEnemigo()));
        partida.enviar(ana, "bomb", 5, 5, null);
        revisar("después del fin no se puede jugar", ana.getDronesEsteTurno() == 1);
        partida.rendirse(beto);
        revisar("no se avisa el fin dos veces", fin.veces == 1);

        System.out.println("== Surrender");
        fin = new Fin();
        ana = new Jugador("Ana");
        beto = new Jugador("Beto");
        partida = nueva(fin, ana, beto);
        partida.rendirse(ana);   //aunque es su turno o no, da igual
        revisar("Ana se rindió: gana Beto", fin.termino && fin.ganador == beto && fin.motivo.contains("se rindió"));

        System.out.println("== Surrender en preparación");
        fin = new Fin();
        partida = new Partida(fin);
        ana = new Jugador("Ana");
        beto = new Jugador("Beto");
        partida.agregarJugador(ana);
        partida.rendirse(ana);
        revisar("sin rival no hay nada que rendir", !fin.termino);
        partida.agregarJugador(beto);
        partida.rendirse(beto);
        revisar("en preparación también se puede: gana Ana", fin.termino && fin.ganador == ana);

        System.out.println("== Desconexión");
        fin = new Fin();
        ana = new Jugador("Ana");
        beto = new Jugador("Beto");
        partida = nueva(fin, ana, beto);
        partida.quitarJugador(beto);
        revisar("Beto se fue en batalla: gana Ana", fin.termino && fin.ganador == ana && fin.motivo.contains("desconectó"));
        fin = new Fin();
        partida = new Partida(fin);
        partida.agregarJugador(new Jugador("Solo"));
        partida.quitarJugador(partida.getJugadores().get(0));
        revisar("si se va esperando rival, no hay fin", !fin.termino && partida.getFase() == Fase.ESPERANDO);

        System.out.println("== Límite de turnos: gana el de más score");
        fin = new Fin();
        ana = new Jugador("Ana");
        beto = new Jugador("Beto");
        partida = nueva(fin, ana, beto);
        partida.enviar(ana, "bomb", 9, 9, null);   //vacía: Ana +10
        int turnos = com.mycompany.dron_attack.config.GameConfig.getInstance().getMaxTurnos();
        for (int i = 0; i < turnos && !fin.termino; i++) {
            partida.cambiarTurno();
        }
        revisar("terminó al llegar a " + turnos + " turnos", fin.termino && fin.motivo.contains("límite"));
        revisar("ganó Ana (10 contra 0)", fin.ganador == ana);

        fin = new Fin();
        ana = new Jugador("Ana");
        beto = new Jugador("Beto");
        partida = nueva(fin, ana, beto);
        for (int i = 0; i < turnos && !fin.termino; i++) {
            partida.cambiarTurno();
        }
        revisar("con el mismo score es empate (ganador null)", fin.termino && fin.ganador == null);

        System.out.println(fallas == 0 ? "TODO OK" : fallas + " FALLA(S)");
    }

    private static boolean sinNiebla(char[][] mapa) {
        for (char[] fila : mapa) {
            for (char c : fila) {
                if (c == VistaJugador.OCULTA) return false;
            }
        }
        return true;
    }
}
