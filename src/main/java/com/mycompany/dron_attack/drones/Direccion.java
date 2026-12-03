package com.mycompany.dron_attack.drones;

/**
 * Hacia dónde avanza un dron de largo alcance. dx y dy es cuánto se mueve en cada paso
 * (y crece hacia abajo, como las filas del mapa).
 *
 * @author dylnr
 */
public enum Direccion {
    ARRIBA(0, -1, "arriba"),
    ABAJO(0, 1, "abajo"),
    IZQUIERDA(-1, 0, "izquierda"),
    DERECHA(1, 0, "derecha");

    private final int dx;
    private final int dy;
    private final String texto;

    Direccion(int dx, int dy, String texto) {
        this.dx = dx;
        this.dy = dy;
        this.texto = texto;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    public String getTexto() {
        return texto;
    }

    //"derecha" -> DERECHA (sin importar mayúsculas); null si no existe
    public static Direccion desdeTexto(String texto) {
        if (texto == null) return null;
        for (Direccion d : values()) {
            if (d.texto.equalsIgnoreCase(texto.trim())) return d;
        }
        return null;
    }
}
