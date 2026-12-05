package com.mycompany.dron_attack.drones;

import com.mycompany.dron_attack.modelo.Coordenada;
import com.mycompany.dron_attack.modelo.Mapa;
import java.util.ArrayList;
import java.util.List;

/**
 * ExplosiveDrone: impacta un área centrada en el objetivo. Según el poder:
 *   0: cruz de 5 celdas (el centro y sus 4 vecinas).
 *   1: área de 3x3 (como en el enunciado).
 *   2: 3x3 + las 4 celdas a distancia 2 en cruz (13 celdas).
 *   3 o más: 5x5 sin las 4 esquinas (21 celdas).
 * Las celdas que caen fuera del mapa se descartan.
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
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                if (entra(Math.abs(dx), Math.abs(dy)) && mapaEnemigo.dentro(x + dx, y + dy)) {
                    celdas.add(new Coordenada(x + dx, y + dy));
                }
            }
        }
        if (poder == 0) detalle = "sin depósito: solo en cruz";
        else if (poder >= 2) detalle = "depósitos: área ampliada";
        return celdas;
    }

    //¿la celda a esa distancia (ax columnas, ay filas) del centro entra en la explosión?
    private boolean entra(int ax, int ay) {
        if (poder <= 0) return ax + ay <= 1;                          //cruz
        if (poder == 1) return ax <= 1 && ay <= 1;                    //3x3
        if (poder == 2) return (ax <= 1 && ay <= 1) || (ax + ay == 2 && (ax == 0 || ay == 0));   //3x3 + cruz lejana
        return !(ax == 2 && ay == 2);                                 //5x5 sin esquinas
    }
}
