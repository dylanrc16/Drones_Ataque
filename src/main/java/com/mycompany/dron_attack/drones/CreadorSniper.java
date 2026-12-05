package com.mycompany.dron_attack.drones;

import com.mycompany.dron_attack.config.GameConfig;

/**
 * Creador concreto: fabrica un SniperDrone con los valores de GameConfig.
 *
 * @author dylnr
 */
public class CreadorSniper extends CreadorDrone {

    @Override
    public Drone crearDrone() {
        GameConfig config = GameConfig.getInstance();
        return new SniperDrone(config.getCostoSniper(), config.getAlcanceSniper(), config.getPrecisionSniper(),
                config.getPrecisionSniperSinDeposito());
    }
}
