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
 * La precisión depende del poder (depósitos activos): 0 = precisionSinDeposito,
 * 1 = la del enunciado, y cada depósito extra suma 10 % (máximo 100 %).
 *
 * Es de largo alcance: necesita torre de comunicación (ver LargoAlcance).
 *
 * @author dylnr
 */
public class SniperDrone extends Drone implements LargoAlcance {
    private final int alcance;
    private final double precision;              //con poder 1
    private final double precisionSinDeposito;   //con poder 0
    private Direccion direccion;   //null = al azar

    public SniperDrone(int costo, int alcance, double precision) {
        this(costo, alcance, precision, 0.5);
    }

    public SniperDrone(int costo, int alcance, double precision, double precisionSinDeposito) {
        super("SniperDrone", costo);
        this.alcance = alcance;
        this.precision = precision;
        this.precisionSinDeposito = precisionSinDeposito;
    }

    //la precisión con el poder actual
    public double getPrecision() {
        if (poder <= 0) return precisionSinDeposito;
        return Math.min(1.0, precision + 0.1 * (poder - 1));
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
        //paso 0 = la celda de salida; avanza hasta "alcance" celdas más allá de ella
        for (int paso = 0; paso <= alcance; paso++) {
            int cx = x + dir.getDx() * paso;
            int cy = y + dir.getDy() * paso;
            if (!mapaEnemigo.dentro(cx, cy)) break;
            impactoX = cx;
            impactoY = cy;
            if (mapaEnemigo.getCelda(cx, cy).tieneEstructuraActiva()) break;
        }
        detalle = "dirección " + dir.getTexto();

        //precisión: si falla, se desvía a una celda vecina al azar
        if (AZAR.nextDouble() >= getPrecision()) {
            List<Coordenada> vecinas = vecinas(impactoX, impactoY, mapaEnemigo);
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
