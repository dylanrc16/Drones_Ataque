package com.mycompany.dron_attack.comandos;

/**
 * Donde los comandos escriben sus resultados y errores (el textArea de la ventana).
 * Así el paquete comandos no depende de la vista.
 *
 * @author dylnr
 */
public interface Salida {
    void escribir(String texto);
}
