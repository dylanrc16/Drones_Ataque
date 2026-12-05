package com.mycompany.dron_attack.drones;

import com.mycompany.dron_attack.config.GameConfig;

/**
 * Creador concreto: fabrica un BombDrone con los valores de GameConfig.
 *
 * @author dylnr
 */
public class CreadorBomb extends CreadorDrone {

    @Override
    public Drone crearDrone() {
        GameConfig config = GameConfig.getInstance();
        return new BombDrone(config.getCostoBomb(), config.getFallaBombSinDeposito());
    }
}
