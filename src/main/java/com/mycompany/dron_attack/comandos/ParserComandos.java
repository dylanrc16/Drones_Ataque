package com.mycompany.dron_attack.comandos;

import com.mycompany.dron_attack.red.cliente.Cliente;

/**
 * Convierte el texto que escribe el jugador en un Comando.
 * Si el texto está mal (comando desconocido o faltan datos), escribe el error
 * en la Salida y devuelve null: así la ventana no tiene que saber de errores.
 *
 * Para agregar un comando nuevo: crear su clase y agregar su caso en parsear().
 *
 * @author dylnr
 */
public class ParserComandos {
    private final Cliente cliente;
    private final Salida salida;

    public ParserComandos(Cliente cliente, Salida salida) {
        this.cliente = cliente;
        this.salida = salida;
    }

    public Comando parsear(String linea) {
        if (linea == null || linea.isBlank()) return null;
        linea = linea.trim();

        //primera palabra = nombre del comando; el resto = sus datos
        String[] partes = linea.split("\\s+", 2);
        String nombre = partes[0].toLowerCase();
        String resto = partes.length > 1 ? partes[1].trim() : "";

        switch (nombre) {
            case "help":
                return new ComandoHelp(salida);
            case "chat":
                return parsearChat(resto);
            case "connect":
                return parsearConectar(resto);
            default:
                salida.escribir("Comando desconocido: " + nombre + ". Escriba help para ver los comandos.");
                return null;
        }
    }

    private Comando parsearChat(String texto) {
        if (texto.isEmpty()) {
            salida.escribir("Uso: chat <texto>");
            return null;
        }
        if (!cliente.isConectado()) {
            salida.escribir("No está conectado. Use: connect <ip> <nombre>");
            return null;
        }
        return new ComandoChat(cliente, texto, salida);
    }

    private Comando parsearConectar(String resto) {
        String[] datos = resto.split("\\s+");
        if (datos.length != 2 || datos[0].isEmpty()) {
            salida.escribir("Uso: connect <ip> <nombre>   (ejemplo: connect localhost Dylan)");
            return null;
        }
        if (cliente.isConectado()) {
            salida.escribir("Ya está conectado.");
            return null;
        }
        return new ComandoConectar(cliente, datos[0], datos[1], salida);
    }
}
