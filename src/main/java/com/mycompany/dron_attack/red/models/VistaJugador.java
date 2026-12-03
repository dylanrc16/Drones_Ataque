package com.mycompany.dron_attack.red.models;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * La "foto" de la partida que el servidor le manda a UN jugador (mensaje ESTADO).
 * Cada jugador recibe la suya: su base completa y, del rival, solo lo revelado.
 * El Mapa del rival nunca viaja: solo estos char[][], así no hay forma de ver lo oculto.
 *
 * @author dylnr
 */
public class VistaJugador implements Serializable {
    // símbolos de los mapas
    public static final char VACIA = '.';       // celda vacía (o revelada y vacía)
    public static final char AGUA = '*';        // le cayó un dron y no había nada
    public static final char DESTRUIDA = 'X';   // estructura destruida
    public static final char OCULTA = '?';      // del rival: no atacada ni escaneada
    // las estructuras activas se dibujan con su letra: C R T D

    private final String nombre;
    private final String nombreRival;      // null si todavía no hay rival
    private final String fase;             // ESPERANDO, PREPARACION, BATALLA, TERMINADA
    private final String turnoDe;          // nombre de quien juega (null fuera de la batalla)
    private final boolean miTurno;
    private final int energia;
    private final boolean listo;
    private final int segundosPorTurno;
    private final LinkedHashMap<String, Integer> estructurasActivas;   // "cuartel" -> 1, ...
    private final int impactos;            // estructuras del rival que he destruido
    private final int zonasDescubiertas;   // celdas del rival reveladas
    private final char[][] mapaPropio;
    private final char[][] mapaEnemigo;

    public VistaJugador(String nombre, String nombreRival, String fase, String turnoDe, boolean miTurno,
            int energia, boolean listo, int segundosPorTurno, LinkedHashMap<String, Integer> estructurasActivas,
            int impactos, int zonasDescubiertas, char[][] mapaPropio, char[][] mapaEnemigo) {
        this.nombre = nombre;
        this.nombreRival = nombreRival;
        this.fase = fase;
        this.turnoDe = turnoDe;
        this.miTurno = miTurno;
        this.energia = energia;
        this.listo = listo;
        this.segundosPorTurno = segundosPorTurno;
        this.estructurasActivas = estructurasActivas;
        this.impactos = impactos;
        this.zonasDescubiertas = zonasDescubiertas;
        this.mapaPropio = mapaPropio;
        this.mapaEnemigo = mapaEnemigo;
    }

    public String getNombre() { return nombre; }
    public String getNombreRival() { return nombreRival; }
    public String getFase() { return fase; }
    public String getTurnoDe() { return turnoDe; }
    public boolean isMiTurno() { return miTurno; }
    public int getEnergia() { return energia; }
    public boolean isListo() { return listo; }
    public int getSegundosPorTurno() { return segundosPorTurno; }
    public Map<String, Integer> getEstructurasActivas() { return estructurasActivas; }
    public int getImpactos() { return impactos; }
    public int getZonasDescubiertas() { return zonasDescubiertas; }
    public char[][] getMapaPropio() { return mapaPropio; }
    public char[][] getMapaEnemigo() { return mapaEnemigo; }

    /**
     * El mapa como líneas de texto, con los números de columna arriba y de fila a la izquierda:
     *      0 1 2
     *   0  C . ?
     *   1  . X *
     */
    public static String[] dibujar(char[][] mapa) {
        int n = mapa.length;
        int ancho = String.valueOf(n - 1).length();   // 1 para 10x10, 2 para mapas más grandes
        String[] lineas = new String[n + 1];
        StringBuilder encabezado = new StringBuilder(" ".repeat(ancho + 1));
        for (int x = 0; x < n; x++) {
            encabezado.append(String.format("%" + (ancho + 1) + "d", x));
        }
        lineas[0] = encabezado.toString();
        for (int y = 0; y < n; y++) {
            StringBuilder fila = new StringBuilder(String.format("%" + ancho + "d ", y));
            for (int x = 0; x < n; x++) {
                fila.append(" ".repeat(ancho)).append(mapa[y][x]);
            }
            lineas[y + 1] = fila.toString();
        }
        return lineas;
    }
}
