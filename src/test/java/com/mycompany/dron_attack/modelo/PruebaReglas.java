package com.mycompany.dron_attack.modelo;

import com.mycompany.dron_attack.drones.BombDrone;
import com.mycompany.dron_attack.drones.ExplosiveDrone;
import com.mycompany.dron_attack.drones.MultiShotDrone;
import com.mycompany.dron_attack.drones.SniperDrone;
import com.mycompany.dron_attack.red.models.VistaJugador;
import java.util.ArrayList;
import java.util.List;

/**
 * Prueba de las reglas del paso 10 (parte A), SIN red (Run File en NetBeans):
 * poder de los drones según los depósitos, tope de drones por turno, score,
 * radar que detecta drones enemigos y reconstrucción del cuartel.
 *
 * @author dylnr
 */
public class PruebaReglas {
    private static int fallas = 0;

    private static void revisar(String que, boolean resultado) {
        System.out.println((resultado ? "  OK    " : "  FALLA ") + que);
        if (!resultado) fallas++;
    }

    //guarda los eventos que manda la partida, para revisarlos
    private static class Eventos implements EscuchaPartida {
        final List<String> lista = new ArrayList<>();

        @Override
        public void avisar(Jugador jugador, String texto) {
        }

        @Override
        public void evento(Jugador jugador, String tipo, String texto) {
            lista.add(jugador.getNombre() + "|" + tipo + "|" + texto);
        }

        @Override
        public void estadoCambio() {
        }

        @Override
        public void finPartida(Jugador ganador, String motivo) {
        }

        boolean hay(String nombre, String tipo, String parte) {
            for (String e : lista) {
                if (e.startsWith(nombre + "|" + tipo + "|") && e.contains(parte)) return true;
            }
            return false;
        }
    }

    private static void armarBase(Jugador j) {
        j.getMapa().colocar(TipoEstructura.CUARTEL, 0, 0);
        j.getMapa().colocar(TipoEstructura.RADAR, 5, 5);
        j.getMapa().colocar(TipoEstructura.TORRE, 6, 4);
        j.getMapa().colocar(TipoEstructura.DEPOSITO, 9, 9);
    }

    public static void main(String[] args) {
        Mapa mapa = new Mapa(10);

        System.out.println("== Poder de los drones (depósitos)");
        int[] esperadoExplosive = {5, 9, 13, 21, 21};
        for (int p = 0; p <= 4; p++) {
            ExplosiveDrone e = new ExplosiveDrone(20);
            e.setPoder(p);
            revisar("Explosive con poder " + p + ": " + esperadoExplosive[p] + " celdas",
                    e.getCeldasAfectadas(5, 5, mapa).size() == esperadoExplosive[p]);
        }
        for (int p = 0; p <= 3; p++) {
            MultiShotDrone m = new MultiShotDrone(25);
            m.setPoder(p);
            revisar("MultiShot con poder " + p + ": " + (p + 2) + " celdas", m.getCeldasAfectadas(0, 0, mapa).size() == p + 2);
        }
        for (int p = 1; p <= 3; p++) {
            BombDrone b = new BombDrone(10);
            b.setPoder(p);
            List<Coordenada> celdas = b.getCeldasAfectadas(5, 5, mapa);
            revisar("Bomb con poder " + p + ": " + p + " celda(s), la primera es el objetivo",
                    celdas.size() == p && celdas.get(0).getX() == 5 && celdas.get(0).getY() == 5);
        }
        BombDrone siempreFalla = new BombDrone(10, 1.0);
        siempreFalla.setPoder(0);
        List<Coordenada> desvio = siempreFalla.getCeldasAfectadas(5, 5, mapa);
        revisar("Bomb sin depósito que falla: cae en una vecina",
                desvio.size() == 1 && !(desvio.get(0).getX() == 5 && desvio.get(0).getY() == 5));
        double[] esperadoSniper = {0.5, 0.8, 0.9, 1.0};
        for (int p = 0; p <= 3; p++) {
            SniperDrone s = new SniperDrone(15, 6, 0.8, 0.5);
            s.setPoder(p);
            revisar("Sniper con poder " + p + ": precisión " + esperadoSniper[p], Math.abs(s.getPrecision() - esperadoSniper[p]) < 1e-9);
        }

        Jugador prueba = new Jugador("Prueba");
        armarBase(prueba);
        revisar("con 1 depósito el poder es 1", prueba.getPoder() == 1);
        for (int i = 0; i < 4; i++) prueba.getMapa().colocar(TipoEstructura.DEPOSITO, i, 9);
        revisar("con 5 depósitos el poder llega al tope (3)", prueba.getPoder() == 3);

        System.out.println("== Partida: tope de drones, score y radar");
        Eventos eventos = new Eventos();
        Partida partida = new Partida(eventos);
        Jugador ana = new Jugador("Ana");
        Jugador beto = new Jugador("Beto");
        partida.agregarJugador(ana);
        partida.agregarJugador(beto);
        armarBase(ana);
        armarBase(beto);
        partida.listo(ana);
        partida.listo(beto);

        partida.enviar(ana, "bomb", 1, 1, null);   //vacía: +10
        partida.enviar(ana, "bomb", 2, 2, null);   //vacía: +10
        partida.enviar(ana, "bomb", 0, 0, null);   //cuartel de Beto: +100
        revisar("score de Ana = 120", ana.getScore() == 120);
        revisar("Ana lleva 3 drones este turno", ana.getDronesEsteTurno() == 3);
        partida.enviar(ana, "bomb", 3, 3, null);   //el cuarto: rechazado
        revisar("el cuarto dron se rechaza (energía sigue en 10)", ana.getEnergia() == 10 && ana.getDronesEsteTurno() == 3);
        revisar("Beto: su radar detectó el dron", eventos.hay("Beto", "RADAR_DETECTA", "Tu radar detecta un dron enemigo"));
        revisar("Ana: '¡Has destruido una estructura enemiga!'", eventos.hay("Ana", "ESTRUCTURA_DESTRUIDA", "¡Has destruido una estructura enemiga!"));
        revisar("Beto: aviso de su último cuartel", eventos.hay("Beto", "ESTRUCTURA_PERDIDA", "último cuartel"));
        revisar("la vista de Ana trae score 120 y 3/3 drones", partida.vistaPara(ana).getScore() == 120
                && partida.vistaPara(ana).getDronesEsteTurno() == 3);
        revisar("la vista de Ana muestra el cuartel destruido como 'c'", partida.vistaPara(ana).getMapaEnemigo()[0][0] == 'c');

        System.out.println("== Reconstruir el cuartel");
        partida.pasar(ana);
        revisar("turno de Beto, drones en 0", partida.esSuTurno(beto) && beto.getDronesEsteTurno() == 0);
        partida.enviar(beto, "bomb", 0, 0, null);
        revisar("sin cuartel Beto no puede enviar", beto.getDronesEsteTurno() == 0);
        partida.colocar(beto, "radar", 3, 3);
        revisar("en batalla no se puede colocar otra cosa", beto.getMapa().getCelda(3, 3).estaVacia());
        partida.colocar(beto, "cuartel", 0, 0);   //sobre la ruina
        revisar("Beto reconstruyó el cuartel en (0,0)", beto.puedeEnviar() && beto.getMapa().getCelda(0, 0).tieneEstructuraActiva());
        revisar("le costó 40 (40 -> 0)", beto.getEnergia() == 0);
        revisar("Ana ya no ve (0,0): vuelve la niebla", partida.vistaPara(ana).getMapaEnemigo()[0][0] == VistaJugador.OCULTA);
        partida.colocar(beto, "cuartel", 4, 4);
        revisar("con un cuartel activo no se reconstruye otro", beto.getMapa().getCelda(4, 4).estaVacia() && beto.getEnergia() == 0);
        partida.pasar(beto);   //Beto quedó sin energía: pasan los dos y Beto recarga (0 + 30)
        partida.pasar(ana);
        partida.enviar(beto, "bomb", 9, 9, null);   //depósito de Ana
        revisar("Ana: aviso de que su poder baja a 0", eventos.hay("Ana", "ESTRUCTURA_PERDIDA", "el poder de tus drones baja a 0"));
        revisar("el poder de Ana es 0", ana.getPoder() == 0);

        System.out.println(fallas == 0 ? "TODO OK" : fallas + " FALLA(S)");
    }
}
