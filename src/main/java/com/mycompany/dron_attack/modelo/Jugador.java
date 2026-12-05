package com.mycompany.dron_attack.modelo;

import com.mycompany.dron_attack.config.GameConfig;

/**
 * Un jugador en el servidor: su base, lo que ha descubierto del rival, su energía,
 * su puntaje y cuántos drones lleva en este turno.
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
    private int score;                    // +100 por estructura destruida, +10 por celda vacía atacada
    private int dronesEsteTurno;          // para el tope maxDronesPorTurno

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
    public int getScore() { return score; }
    public int getDronesEsteTurno() { return dronesEsteTurno; }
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

    //el poder de sus drones: cuántos depósitos tiene activos, hasta el tope de la configuración
    public int getPoder() {
        return Math.min(mapa.contarActivas(TipoEstructura.DEPOSITO), GameConfig.getInstance().getTopeDepositos());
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

    public void sumarScore(int puntos) {
        score += puntos;
    }

    public void contarDron() {
        dronesEsteTurno++;
    }

    //al empezar su turno el contador de drones vuelve a 0
    public void reiniciarDrones() {
        dronesEsteTurno = 0;
    }

    public boolean isRevelado(int x, int y) {
        return mapa.dentro(x, y) && revelado[y][x];
    }

    public void revelar(int x, int y) {
        if (mapa.dentro(x, y)) revelado[y][x] = true;
    }

    //al terminar la partida se le muestra toda la base del rival
    public void revelarTodo() {
        for (boolean[] fila : revelado) {
            java.util.Arrays.fill(fila, true);
        }
    }

    //vuelve a poner niebla (cuando el rival reconstruye su cuartel en esa celda)
    public void ocultar(int x, int y) {
        if (mapa.dentro(x, y)) revelado[y][x] = false;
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
