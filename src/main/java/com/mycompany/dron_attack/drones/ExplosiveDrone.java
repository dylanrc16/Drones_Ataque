package com.mycompany.dron_attack.drones;

import com.mycompany.dron_attack.modelo.Coordenada;
import com.mycompany.dron_attack.modelo.Mapa;
import java.util.ArrayList;
import java.util.List;

/**
 * ExplosiveDrone: impacta el área de 3x3 centrada en el objetivo.
 * Las celdas que caen fuera del mapa se descartan (en una esquina son 4).
 *
 * @author dylnr
 */
public class ExplosiveDrone extends Drone {

    public ExplosiveDrone(int costo) {
        super("ExplosiveDrone", costo);
    }

    @Override
    public List<Coordenada> getCeldasAfectadas(int x, int y, Mapa mapaEnemigo) {
        List<Coordenada> celdas = new ArrayList<>();
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (mapaEnemigo.dentro(x + dx, y + dy)) {
                    celdas.add(new Coordenada(x + dx, y + dy));
                }
            }
        }
        return celdas;
    }
}
