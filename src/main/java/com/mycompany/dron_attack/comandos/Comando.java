package com.mycompany.dron_attack.comandos;

/**
 * Patrón Command: cada cosa que el jugador escribe se convierte en un objeto
 * Comando. La ventana solo llama ejecutar(), sin saber qué hace cada uno.
 *
 * @author dylnr
 */
public interface Comando {
    void ejecutar();
}
