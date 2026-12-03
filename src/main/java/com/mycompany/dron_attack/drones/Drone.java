package com.mycompany.dron_attack.drones;

import com.mycompany.dron_attack.modelo.Coordenada;
import com.mycompany.dron_attack.modelo.Mapa;
import java.util.List;
import java.util.Random;

/**
 * Un dron de ataque. Cada subclase decide qué celdas del mapa enemigo afecta.
 * Los drones se crean con Factory Method (CreadorDrone), nunca con new desde Partida.
 *
 * @author dylnr
 */
public abstract class Drone {
    //un solo generador de azar para todos los drones
    protected static final Random AZAR = new Random();

    private final String nombre;
    private final int costo;
    protected String detalle = "";   //información extra del último ataque (ej. "se desvió")

    protected Drone(String nombre, int costo) {
        this.nombre = nombre;
        this.costo = costo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCosto() {
        return costo;
    }

    public String getDetalle() {
        return detalle;
    }

    //false si el dron no usa x y (el MultiShot elige sus celdas al azar)
    public boolean usaObjetivo() {
        return true;
    }

    /**
     * Las celdas que este dron va a impactar si se lanza a (x, y).
     * Recibe el mapa enemigo porque algunos drones lo necesitan mirar
     * (el Sniper busca la primera estructura; el MultiShot, celdas sin impactar).
     * Nunca devuelve celdas fuera del mapa.
     */
    public abstract List<Coordenada> getCeldasAfectadas(int x, int y, Mapa mapaEnemigo);
}
