package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.red.models.VistaJugador;

/**
 * Observer: la base del rival, con '?' en todo lo que no se ha atacado ni escaneado.
 *
 * @author dylnr
 */
public class PanelMapaEnemigo extends PanelMapa {

    public PanelMapaEnemigo() {
        super("Base enemiga", VistaJugador.OCULTA);
    }

    @Override
    protected char[][] elegirMapa(VistaJugador vista) {
        return vista.getMapaEnemigo();
    }
}
