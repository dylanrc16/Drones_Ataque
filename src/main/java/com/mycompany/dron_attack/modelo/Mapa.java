package com.mycompany.dron_attack.modelo;

/**
 * La base de un jugador: una cuadrícula de celdas.
 * Coordenadas: x = columna, y = fila, empezando en 0 (supuesto).
 * Solo existe en el servidor: nunca se manda el Mapa del rival al cliente.
 *
 * @author dylnr
 */
public class Mapa {
    private final int tamano;
    private final Celda[][] celdas;   // celdas[y][x]: primero la fila

    public Mapa(int tamano) {
        this.tamano = tamano;
        celdas = new Celda[tamano][tamano];
        for (int y = 0; y < tamano; y++) {
            for (int x = 0; x < tamano; x++) {
                celdas[y][x] = new Celda();
            }
        }
    }

    public int getTamano() {
        return tamano;
    }

    public boolean dentro(int x, int y) {
        return x >= 0 && x < tamano && y >= 0 && y < tamano;
    }

    //null si está fuera del mapa
    public Celda getCelda(int x, int y) {
        if (!dentro(x, y)) return null;
        return celdas[y][x];
    }

    //false si está fuera del mapa o la celda ya tiene una estructura
    public boolean colocar(TipoEstructura tipo, int x, int y) {
        if (tipo == null || !dentro(x, y)) return false;
        Celda celda = celdas[y][x];
        if (!celda.estaVacia()) return false;
        celda.setTipo(tipo);
        return true;
    }

    //reconstruir (en batalla): solo donde no hay una estructura activa; borra la ruina o el impacto
    public boolean reconstruir(TipoEstructura tipo, int x, int y) {
        if (tipo == null || !dentro(x, y)) return false;
        Celda celda = celdas[y][x];
        if (celda.tieneEstructuraActiva()) return false;
        celda.reconstruir(tipo);
        return true;
    }

    public ResultadoImpacto recibirImpacto(int x, int y) {
        if (!dentro(x, y)) return ResultadoImpacto.FUERA;
        Celda celda = celdas[y][x];
        if (celda.isImpactada()) return ResultadoImpacto.YA_IMPACTADA;
        celda.impactar();
        return celda.isDestruida() ? ResultadoImpacto.DESTRUIDA : ResultadoImpacto.AGUA;
    }

    //cuántas estructuras de ese tipo siguen funcionando
    public int contarActivas(TipoEstructura tipo) {
        int cantidad = 0;
        for (Celda[] fila : celdas) {
            for (Celda c : fila) {
                if (c.tieneEstructuraActiva() && c.getTipo() == tipo) cantidad++;
            }
        }
        return cantidad;
    }

    //cuántas estructuras se colocaron (destruidas o no): para el tope maxEstructuras
    public int contarEstructuras() {
        int cantidad = 0;
        for (Celda[] fila : celdas) {
            for (Celda c : fila) {
                if (!c.estaVacia()) cantidad++;
            }
        }
        return cantidad;
    }

    //true si no queda ninguna estructura en pie (condición de derrota)
    public boolean todoDestruido() {
        for (Celda[] fila : celdas) {
            for (Celda c : fila) {
                if (c.tieneEstructuraActiva()) return false;
            }
        }
        return true;
    }
}
