package com.mycompany.dron_attack.drones;

import com.mycompany.dron_attack.modelo.Coordenada;
import com.mycompany.dron_attack.modelo.Mapa;
import java.util.ArrayList;
import java.util.List;

/**
 * BombDrone: impacta solo la celda objetivo.
 *
 * @author dylnr
 */
public class BombDrone extends Drone {

    public BombDrone(int costo) {
        super("BombDrone", costo);
    }

    @Override
    public List<Coordenada> getCeldasAfectadas(int x, int y, Mapa mapaEnemigo) {
        List<Coordenada> celdas = new ArrayList<>();
        if (mapaEnemigo.dentro(x, y)) {
            celdas.add(new Coordenada(x, y));
        }
        return celdas;
    }
}
