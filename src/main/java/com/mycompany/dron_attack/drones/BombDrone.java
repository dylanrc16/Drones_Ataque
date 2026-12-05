package com.mycompany.dron_attack.drones;

import com.mycompany.dron_attack.modelo.Coordenada;
import com.mycompany.dron_attack.modelo.Mapa;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * BombDrone: impacta la celda objetivo.
 * Según el poder (depósitos activos):
 *   0: puede fallar (probabilidad "falla") y caer en una vecina al azar.
 *   1: solo la celda objetivo (como en el enunciado).
 *   2 o más: la celda objetivo + (poder - 1) vecinas al azar.
 *
 * @author dylnr
 */
public class BombDrone extends Drone {
    private final double falla;   //solo cuenta con poder 0

    public BombDrone(int costo) {
        this(costo, 0.25);
    }

    public BombDrone(int costo, double falla) {
        super("BombDrone", costo);
        this.falla = falla;
    }

    @Override
    public List<Coordenada> getCeldasAfectadas(int x, int y, Mapa mapaEnemigo) {
        List<Coordenada> celdas = new ArrayList<>();
        if (!mapaEnemigo.dentro(x, y)) return celdas;
        List<Coordenada> vecinas = vecinas(x, y, mapaEnemigo);
        Collections.shuffle(vecinas, AZAR);

        if (poder == 0 && AZAR.nextDouble() < falla && !vecinas.isEmpty()) {
            detalle = "sin depósito: falló y se desvió";
            celdas.add(vecinas.get(0));
            return celdas;
        }
        celdas.add(new Coordenada(x, y));
        int extra = Math.min(poder - 1, vecinas.size());
        for (int i = 0; i < extra; i++) {
            celdas.add(vecinas.get(i));
        }
        if (extra > 0) {
            detalle = "depósitos: +" + extra + " celda(s) vecina(s)";
        }
        return celdas;
    }
}
