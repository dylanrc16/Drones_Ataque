package com.mycompany.dron_attack.drones;

import com.mycompany.dron_attack.modelo.Coordenada;
import com.mycompany.dron_attack.modelo.Mapa;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * MultiShotDrone: impacta 3 celdas al azar del mapa enemigo (distintas y que
 * todavía no hayan sido impactadas). No usa x y.
 * Según el poder (depósitos activos): 0 = 2 celdas, 1 = 3, 2 = 4, 3 = 5...
 * Como toda celda atacada se revela, también elimina niebla.
 *
 * @author dylnr
 */
public class MultiShotDrone extends Drone {
    public static final int DISPAROS = 3;   //con poder 1 (el del enunciado)

    public MultiShotDrone(int costo) {
        super("MultiShotDrone", costo);
    }

    @Override
    public boolean usaObjetivo() {
        return false;
    }

    @Override
    public List<Coordenada> getCeldasAfectadas(int x, int y, Mapa mapaEnemigo) {
        //todas las celdas sin impactar, revueltas; se toman las primeras
        List<Coordenada> libres = new ArrayList<>();
        for (int cy = 0; cy < mapaEnemigo.getTamano(); cy++) {
            for (int cx = 0; cx < mapaEnemigo.getTamano(); cx++) {
                if (!mapaEnemigo.getCelda(cx, cy).isImpactada()) {
                    libres.add(new Coordenada(cx, cy));
                }
            }
        }
        Collections.shuffle(libres, AZAR);
        int disparos = getDisparos();
        if (poder != 1) detalle = disparos + " disparos";
        return new ArrayList<>(libres.subList(0, Math.min(disparos, libres.size())));
    }

    public int getDisparos() {
        return Math.max(1, DISPAROS + poder - 1);
    }
}
