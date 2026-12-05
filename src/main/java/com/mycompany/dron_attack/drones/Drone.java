package com.mycompany.dron_attack.drones;

import com.mycompany.dron_attack.modelo.Coordenada;
import com.mycompany.dron_attack.modelo.Mapa;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Un dron de ataque. Cada subclase decide qué celdas del mapa enemigo afecta.
 * Los drones se crean con Factory Method (CreadorDrone), nunca con new desde Partida.
 *
 * Poder: lo da la cantidad de depósitos activos del jugador (hasta un tope).
 *   0 = sin depósito, hace menos daño; 1 = el dron del enunciado; 2 o más = más daño.
 * Cada subclase decide qué significa el poder para ella (polimorfismo): Partida
 * solo le dice cuánto poder tiene, sin preguntar qué tipo de dron es.
 *
 * @author dylnr
 */
public abstract class Drone {
    //un solo generador de azar para todos los drones
    protected static final Random AZAR = new Random();

    private final String nombre;
    private final int costo;
    protected String detalle = "";   //información extra del último ataque (ej. "se desvió")
    protected int poder = 1;         //1 = el dron tal como lo describe el enunciado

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

    public int getPoder() {
        return poder;
    }

    public void setPoder(int poder) {
        this.poder = Math.max(0, poder);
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

    //las hasta 8 celdas vecinas de (x, y) que están dentro del mapa (para desvíos y daño extra)
    protected static List<Coordenada> vecinas(int x, int y, Mapa mapa) {
        List<Coordenada> lista = new ArrayList<>();
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if ((dx != 0 || dy != 0) && mapa.dentro(x + dx, y + dy)) {
                    lista.add(new Coordenada(x + dx, y + dy));
                }
            }
        }
        return lista;
    }
}
