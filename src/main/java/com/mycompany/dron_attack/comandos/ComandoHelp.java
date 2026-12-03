package com.mycompany.dron_attack.comandos;

/**
 * help: muestra los comandos disponibles. Se resuelve en el cliente (no viaja al servidor).
 * Cada vez que se agrega un comando nuevo, se agrega su línea aquí.
 *
 * @author dylnr
 */
public class ComandoHelp implements Comando {
    private final Salida salida;

    public ComandoHelp(Salida salida) {
        this.salida = salida;
    }

    @Override
    public void ejecutar() {
        salida.escribir("Comandos disponibles:");
        salida.escribir("  connect <ip> <nombre>    conectarse al servidor (ip: localhost si es esta PC)");
        salida.escribir("  place <tipo> <x> <y>     colocar una estructura (antes de la batalla)");
        salida.escribir("                           tipos: cuartel, radar, torre, deposito");
        salida.escribir("                           x = columna, y = fila, empiezan en 0");
        salida.escribir("  listo                    terminó de colocar (necesita una de cada tipo)");
        salida.escribir("  chat <texto>             mandar un mensaje al rival (funciona aunque no sea tu turno)");
        salida.escribir("  help                     mostrar esta ayuda");
    }
}
