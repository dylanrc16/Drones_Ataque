package com.mycompany.dron_attack.comandos;

/**
 * move droneId x y: el enunciado lo pone en la lista del patrón Command, pero no
 * define cómo funciona. En este juego cada dron ataca en cuanto se envía (send),
 * así que no quedan drones en el mapa para mover. Se resuelve en el cliente
 * (no viaja al servidor) y explica esa regla.
 *
 * @author dylnr
 */
public class ComandoMove implements Comando {
    private final String droneId;
    private final int x;
    private final int y;
    private final Salida salida;

    public ComandoMove(String droneId, int x, int y, Salida salida) {
        this.droneId = droneId;
        this.x = x;
        this.y = y;
        this.salida = salida;
    }

    @Override
    public void ejecutar() {
        salida.escribir("No se puede mover el dron " + droneId + " a (" + x + "," + y + "): "
                + "los drones atacan en cuanto se envían con send, no quedan drones en el mapa para mover.");
    }
}
