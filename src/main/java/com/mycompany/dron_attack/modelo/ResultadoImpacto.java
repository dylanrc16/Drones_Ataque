package com.mycompany.dron_attack.modelo;

/**
 * Qué pasó cuando un dron cayó en una celda.
 * Si es DESTRUIDA, qué estructura cayó se ve con mapa.getCelda(x, y).getTipo().
 *
 * @author dylnr
 */
public enum ResultadoImpacto {
    AGUA,           // no había nada
    DESTRUIDA,      // había una estructura y se destruyó
    YA_IMPACTADA,   // ya le habían caído antes: no pasa nada nuevo
    FUERA           // la coordenada está fuera del mapa
}
