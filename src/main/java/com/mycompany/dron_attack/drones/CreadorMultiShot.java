package com.mycompany.dron_attack.drones;

import com.mycompany.dron_attack.config.GameConfig;

/**
 * Creador concreto: fabrica un MultiShotDrone con los valores de GameConfig.
 *
 * @author dylnr
 */
public class CreadorMultiShot extends CreadorDrone {

    @Override
    public Drone crearDrone() {
        GameConfig config = GameConfig.getInstance();
        return new MultiShotDrone(config.getCostoMultiShot());
    }
}
