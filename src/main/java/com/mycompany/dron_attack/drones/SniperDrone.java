package com.mycompany.dron_attack.drones;

import com.mycompany.dron_attack.modelo.Coordenada;
import com.mycompany.dron_attack.modelo.Mapa;
import java.util.ArrayList;
import java.util.List;

/**
 * SniperDrone (supuesto, pendiente de confirmar con el profe):
 * parte de (x, y) y avanza hasta "alcance" celdas en una dirección (la indicada
 * o una al azar). Golpea la PRIMERA estructura activa que encuentra; si no hay
 * ninguna, golpea la última celda del recorrido.
 * Tiene "precision" de acertar (0.8 = 80 %); si falla, el golpe se desvía a una
 * celda adyacente al azar.
 *
 * Es de largo alcance: necesita torre de comunicación (ver LargoAlcance).
 *
 * @author dylnr
 */
public class SniperDrone extends Drone implements LargoAlcance {
    private final int alcance;
    private final double precision;
    private Direccion direccion;   //null = al azar

    public SniperDrone(int costo, int alcance, double precision) {
        super("SniperDrone", costo);
        this.alcance = alcance;
        this.precision = precision;
    }

    @Override
    public int getAlcance() {
        return alcance;
    }

    @Override
    public void setDireccion(Direccion direccion) {
        this.direccion = direccion;
    }

    @Override
    public List<Coordenada> getCeldasAfectadas(int x, int y, Mapa mapaEnemigo) {
        List<Coordenada> celdas = new ArrayList<>();
        if (!mapaEnemigo.dentro(x, y)) return celdas;

        Direccion dir = direccion;
        if (dir == null) {
            Direccion[] todas = Direccion.values();
            dir = todas[AZAR.nextInt(todas.length)];
        }

        //recorrer la línea hasta encontrar una estructura activa o salirse del alcance/mapa
        int impactoX = x;
        int impactoY = y;
        for (int paso = 0; paso < alcance; paso++) {
            int cx = x + dir.getDx() * paso;
            int cy = y + dir.getDy() * paso;
            if (!mapaEnemigo.dentro(cx, cy)) break;
            impactoX = cx;
            impactoY = cy;
            if (mapaEnemigo.getCelda(cx, cy).tieneEstructuraActiva()) break;
        }
        detalle = "dirección " + dir.getTexto();

        //precisión: si falla, se desvía a una celda vecina al azar
        if (AZAR.nextDouble() >= precision) {
            List<Coordenada> vecinas = new ArrayList<>();
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    if ((dx != 0 || dy != 0) && mapaEnemigo.dentro(impactoX + dx, impactoY + dy)) {
                        vecinas.add(new Coordenada(impactoX + dx, impactoY + dy));
                    }
                }
            }
            if (!vecinas.isEmpty()) {
                Coordenada desvio = vecinas.get(AZAR.nextInt(vecinas.size()));
                detalle += ", falló y se desvió";
                celdas.add(desvio);
                return celdas;
            }
        }
        celdas.add(new Coordenada(impactoX, impactoY));
        return celdas;
    }
}
