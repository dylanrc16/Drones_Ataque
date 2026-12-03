package com.mycompany.dron_attack.drones;

import com.mycompany.dron_attack.config.GameConfig;

/**
 * Creador concreto: fabrica un ExplosiveDrone con los valores de GameConfig.
 *
 * @author dylnr
 */
public class CreadorExplosive extends CreadorDrone {

    @Override
    public Drone crearDrone() {
        GameConfig config = GameConfig.getInstance();
        return new ExplosiveDrone(config.getCostoExplosive());
    }
}
