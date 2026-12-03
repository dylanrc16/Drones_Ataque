package com.mycompany.dron_attack.drones;

/**
 * Patrón Factory Method: el "creador" abstracto.
 * Cada subclase (CreadorBomb, CreadorExplosive...) decide QUÉ dron concreto crea
 * en crearDrone(). Quien usa el creador (Partida) solo conoce Drone y CreadorDrone,
 * nunca las clases concretas.
 *
 * @author dylnr
 */
public abstract class CreadorDrone {

    // el "factory method"
    public abstract Drone crearDrone();
}
