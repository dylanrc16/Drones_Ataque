package com.mycompany.dron_attack.drones;

/**
 * La implementan los drones de largo alcance (por ahora solo el SniperDrone).
 * Partida la usa así:
 *   if (drone instanceof LargoAlcance && !jugador.tieneTorre()) -> no se puede enviar
 *
 * Así la regla "la torre es necesaria para drones de largo alcance" no depende
 * de qué clase concreta es el dron: si mañana hay otro de largo alcance, basta
 * con que implemente esta interfaz.
 *
 * @author dylnr
 */
public interface LargoAlcance {
    // cuántas celdas puede recorrer
    int getAlcance();

    // hacia dónde va; null = una al azar
    void setDireccion(Direccion direccion);
}
