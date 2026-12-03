package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.red.models.VistaJugador;

/**
 * Observer: la base propia, completa.
 *
 * @author dylnr
 */
public class PanelMapaPropio extends PanelMapa {

    public PanelMapaPropio() {
        super("Tu base", VistaJugador.VACIA);
    }

    @Override
    protected char[][] elegirMapa(VistaJugador vista) {
        return vista.getMapaPropio();
    }
}
