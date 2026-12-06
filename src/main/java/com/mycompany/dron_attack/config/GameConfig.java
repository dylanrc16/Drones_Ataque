package com.mycompany.dron_attack.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Patrón Singleton: hay UNA sola configuración para todo el programa.
 * Se obtiene con GameConfig.getInstance(), nunca con new.
 *
 * Al crearse intenta leer "dronattack.properties" de la carpeta donde se corre
 * el programa. Si el archivo no está, o un valor está mal escrito, se usa el
 * valor por defecto de ese dato.
 *
 * @author dylnr
 */
public class GameConfig {
    public static final String ARCHIVO = "dronattack.properties";

    //reglas fijas (no se configuran): las revisan el cliente y también el servidor
    public static final int MAX_LARGO_NOMBRE = 15;
    public static final int MAX_LARGO_CHAT = 200;

    private static GameConfig instancia;

    private int tamanoMapa = 10;
    private int energiaInicial = 40;
    private int energiaPorTurno = 30;
    private int energiaMaxima = 60;
    private int costoBomb = 10;
    private int costoExplosive = 20;
    private int costoSniper = 15;
    private int costoMultiShot = 25;
    private int costoScan = 5;
    private int alcanceSniper = 6;
    private double precisionSniper = 0.8;
    private int maxEstructuras = 8;
    private int segundosPorTurno = 60;
    private int maxDronesPorTurno = 3;
    private int topeDepositos = 3;                    //el poder de los drones sube hasta este número de depósitos
    private double fallaBombSinDeposito = 0.25;       //sin depósito, el Bomb se desvía con esta probabilidad
    private double precisionSniperSinDeposito = 0.5;
    private int costoReconstruirCuartel = 40;
    private int maxTurnos = 60;                       //al llegar, gana el de más score (0 = sin límite)

    private String origen = "valores por defecto";

    //private: nadie de afuera puede hacer new GameConfig()
    private GameConfig() {
        cargar(ARCHIVO);
    }

    //synchronized: si dos hilos del servidor la piden a la vez, no se crean dos
    public static synchronized GameConfig getInstance() {
        if (instancia == null) {
            instancia = new GameConfig();
        }
        return instancia;
    }

    private void cargar(String ruta) {
        Properties p = new Properties();
        try (InputStream entrada = new FileInputStream(ruta)) {
            p.load(entrada);
            origen = ruta;
        } catch (IOException ex) {
            return;   //no hay archivo: se quedan los valores por defecto
        }
        tamanoMapa = leerInt(p, "tamanoMapa", tamanoMapa, 5, 15);   //el enunciado: hasta 15x15
        energiaInicial = leerInt(p, "energiaInicial", energiaInicial, 0, 1000);
        energiaPorTurno = leerInt(p, "energiaPorTurno", energiaPorTurno, 1, 1000);
        energiaMaxima = leerInt(p, "energiaMaxima", energiaMaxima, 1, 1000);
        costoBomb = leerInt(p, "costoBomb", costoBomb, 1, 1000);
        costoExplosive = leerInt(p, "costoExplosive", costoExplosive, 1, 1000);
        costoSniper = leerInt(p, "costoSniper", costoSniper, 1, 1000);
        costoMultiShot = leerInt(p, "costoMultiShot", costoMultiShot, 1, 1000);
        costoScan = leerInt(p, "costoScan", costoScan, 0, 1000);
        alcanceSniper = leerInt(p, "alcanceSniper", alcanceSniper, 1, 26);
        precisionSniper = leerDouble(p, "precisionSniper", precisionSniper, 0, 1);
        maxEstructuras = leerInt(p, "maxEstructuras", maxEstructuras, 4, 100);
        segundosPorTurno = leerInt(p, "segundosPorTurno", segundosPorTurno, 5, 3600);
        maxDronesPorTurno = leerInt(p, "maxDronesPorTurno", maxDronesPorTurno, 1, 100);
        topeDepositos = leerInt(p, "topeDepositos", topeDepositos, 1, 10);
        fallaBombSinDeposito = leerDouble(p, "fallaBombSinDeposito", fallaBombSinDeposito, 0, 1);
        precisionSniperSinDeposito = leerDouble(p, "precisionSniperSinDeposito", precisionSniperSinDeposito, 0, 1);
        costoReconstruirCuartel = leerInt(p, "costoReconstruirCuartel", costoReconstruirCuartel, 0, 1000);
        maxTurnos = leerInt(p, "maxTurnos", maxTurnos, 0, 10000);
    }

    //lee un entero; si falta, no es número o se sale del rango, se queda el valor por defecto
    private int leerInt(Properties p, String clave, int porDefecto, int min, int max) {
        String texto = p.getProperty(clave);
        if (texto == null) return porDefecto;
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor < min || valor > max) {
                System.out.println("[Config] " + clave + " fuera de rango (" + min + "-" + max + "), se usa " + porDefecto);
                return porDefecto;
            }
            return valor;
        } catch (NumberFormatException ex) {
            System.out.println("[Config] " + clave + " no es un número, se usa " + porDefecto);
            return porDefecto;
        }
    }

    private double leerDouble(Properties p, String clave, double porDefecto, double min, double max) {
        String texto = p.getProperty(clave);
        if (texto == null) return porDefecto;
        try {
            double valor = Double.parseDouble(texto.trim());
            if (valor < min || valor > max) {
                System.out.println("[Config] " + clave + " fuera de rango (" + min + "-" + max + "), se usa " + porDefecto);
                return porDefecto;
            }
            return valor;
        } catch (NumberFormatException ex) {
            System.out.println("[Config] " + clave + " no es un número, se usa " + porDefecto);
            return porDefecto;
        }
    }

    public int getTamanoMapa() { return tamanoMapa; }
    public int getEnergiaInicial() { return energiaInicial; }
    public int getEnergiaPorTurno() { return energiaPorTurno; }
    public int getEnergiaMaxima() { return energiaMaxima; }
    public int getCostoBomb() { return costoBomb; }
    public int getCostoExplosive() { return costoExplosive; }
    public int getCostoSniper() { return costoSniper; }
    public int getCostoMultiShot() { return costoMultiShot; }
    public int getCostoScan() { return costoScan; }
    public int getAlcanceSniper() { return alcanceSniper; }
    public double getPrecisionSniper() { return precisionSniper; }
    public int getMaxEstructuras() { return maxEstructuras; }
    public int getSegundosPorTurno() { return segundosPorTurno; }
    public int getMaxDronesPorTurno() { return maxDronesPorTurno; }
    public int getTopeDepositos() { return topeDepositos; }
    public double getFallaBombSinDeposito() { return fallaBombSinDeposito; }
    public double getPrecisionSniperSinDeposito() { return precisionSniperSinDeposito; }
    public int getCostoReconstruirCuartel() { return costoReconstruirCuartel; }
    public int getMaxTurnos() { return maxTurnos; }

    //de dónde salieron los valores (para mostrarlo al arrancar el servidor)
    /**
     * null si el nombre sirve; si no, el motivo. Solo letras, números, _ y -
     * (sin espacios ni símbolos como < >: así un nombre no se dibuja como HTML en la ventana).
     */
    public static String problemaNombre(String nombre) {
        if (nombre == null || nombre.isEmpty()) return "Escriba un nombre.";
        if (nombre.length() > MAX_LARGO_NOMBRE) {
            return "El nombre puede tener hasta " + MAX_LARGO_NOMBRE + " caracteres.";
        }
        if (!nombre.matches("[\\p{L}\\p{N}_-]+")) {
            return "El nombre solo puede tener letras, números, _ y -.";
        }
        return null;
    }

    public String getOrigen() { return origen; }
}
