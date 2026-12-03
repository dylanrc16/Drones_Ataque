package com.mycompany.dron_attack.modelo;

/**
 * Una posición del mapa: x = columna, y = fila (empiezan en 0).
 *
 * @author dylnr
 */
public class Coordenada {
    private final int x;
    private final int y;

    public Coordenada(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    //dos coordenadas son iguales si tienen la misma x e y (para no repetir celdas)
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Coordenada)) return false;
        Coordenada otra = (Coordenada) o;
        return x == otra.x && y == otra.y;
    }

    @Override
    public int hashCode() {
        return 31 * x + y;
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }
}
