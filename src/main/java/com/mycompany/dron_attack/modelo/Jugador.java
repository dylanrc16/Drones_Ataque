package com.mycompany.dron_attack.modelo;

import com.mycompany.dron_attack.config.GameConfig;

/**
 * Un jugador en el servidor: su base, lo que ha descubierto del rival y su energía.
 * puedeEnviar(), puedeEscanear() y tieneTorre() se calculan con el mapa cada vez
 * (no se guardan), así nunca quedan desactualizados.
 *
 * @author dylnr
 */
public class Jugador {
    private final String nombre;
    private final Mapa mapa;
    private final boolean[][] revelado;   // [y][x]: celdas del rival que este jugador ya ve
    private int energia;
    private int impactos;                 // cuántas estructuras del rival ha destruido
    private boolean listo;                // terminó de colocar (LISTO)

    public Jugador(String nombre) {
        GameConfig config = GameConfig.getInstance();
        this.nombre = nombre;
        this.mapa = new Mapa(config.getTamanoMapa());
        this.revelado = new boolean[config.getTamanoMapa()][config.getTamanoMapa()];
        this.energia = config.getEnergiaInicial();
    }

    public String getNombre() { return nombre; }
    public Mapa getMapa() { return mapa; }
    public int getEnergia() { return energia; }
    public int getImpactos() { return impactos; }
    public boolean isListo() { return listo; }
    public void setListo(boolean listo) { this.listo = listo; }

    public boolean puedeEnviar() {
        return mapa.contarActivas(TipoEstructura.CUARTEL) > 0;
    }

    public boolean puedeEscanear() {
        return mapa.contarActivas(TipoEstructura.RADAR) > 0;
    }

    public boolean tieneTorre() {
        return mapa.contarActivas(TipoEstructura.TORRE) > 0;
    }

    //para LISTO: el enunciado pide mínimo 1 de cada estructura
    public boolean tieneUnaDeCada() {
        for (TipoEstructura t : TipoEstructura.values()) {
            if (mapa.contarActivas(t) == 0) return false;
        }
        return true;
    }

    //false (y no descuenta nada) si no alcanza la energía
    public boolean gastar(int costo) {
        if (costo > energia) return false;
        energia -= costo;
        return true;
    }

    //al empezar su turno: suma la energía por turno sin pasarse del tope
    public void recargar() {
        GameConfig config = GameConfig.getInstance();
        energia = Math.min(energia + config.getEnergiaPorTurno(), config.getEnergiaMaxima());
    }

    public void sumarImpacto() {
        impactos++;
    }

    public boolean isRevelado(int x, int y) {
        return mapa.dentro(x, y) && revelado[y][x];
    }

    public void revelar(int x, int y) {
        if (mapa.dentro(x, y)) revelado[y][x] = true;
    }

    //zonas descubiertas (para el panel de estado)
    public int contarReveladas() {
        int cantidad = 0;
        for (boolean[] fila : revelado) {
            for (boolean r : fila) {
                if (r) cantidad++;
            }
        }
        return cantidad;
    }
}
