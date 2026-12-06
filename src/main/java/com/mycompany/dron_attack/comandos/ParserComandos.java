package com.mycompany.dron_attack.comandos;

import com.mycompany.dron_attack.config.GameConfig;
import com.mycompany.dron_attack.drones.CreadorDrone;
import com.mycompany.dron_attack.drones.Direccion;
import com.mycompany.dron_attack.drones.Drone;
import com.mycompany.dron_attack.drones.LargoAlcance;
import com.mycompany.dron_attack.drones.RegistroDrones;
import com.mycompany.dron_attack.red.cliente.Cliente;
import com.mycompany.dron_attack.red.models.VistaJugador;
import java.util.function.Supplier;

/**
 * Convierte el texto que escribe el jugador en un Comando.
 * Si el texto está mal (comando desconocido o faltan datos), escribe el error
 * en la Salida y devuelve null: así la ventana no tiene que saber de errores.
 *
 * Aquí solo se revisa el FORMATO (para responder rápido sin ir a la red).
 * Las reglas del juego las revisa el servidor, que es el que manda.
 *
 * Para agregar un comando nuevo: crear su clase y agregar su caso en parsear().
 *
 * @author dylnr
 */
public class ParserComandos {
    private final Cliente cliente;
    private final Salida salida;
    private final Supplier<VistaJugador> estado;   //la última vista que llegó (para status)

    public ParserComandos(Cliente cliente, Salida salida, Supplier<VistaJugador> estado) {
        this.cliente = cliente;
        this.salida = salida;
        this.estado = estado;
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
            case "connect":
                return parsearConectar(resto);
            case "chat":
                return parsearChat(resto);
            case "place":
                return parsearPlace(resto);
            case "listo":
                return conectado() ? new ComandoListo(cliente) : null;
            case "send":
                return parsearSend(resto);
            case "pass":
                return conectado() ? new ComandoPass(cliente) : null;
            case "scan":
                return parsearScan(resto);
            case "surrender":
                return conectado() ? new ComandoSurrender(cliente) : null;
            case "status":
                return new ComandoStatus(estado, salida);
            case "move":
                return parsearMove(resto);
            default:
                salida.escribir("Comando desconocido: " + nombre + ". Escriba help para ver los comandos.");
                return null;
        }
    }

    //los comandos que hablan con el servidor necesitan estar conectado
    private boolean conectado() {
        if (!cliente.isConectado()) {
            salida.escribir("No está conectado. Use: connect <ip> <nombre>");
            return false;
        }
        return true;
    }

    //los datos separados por espacios ("" -> ninguno)
    private String[] datos(String resto) {
        return resto.isEmpty() ? new String[0] : resto.split("\\s+");
    }

    //null si no es un número entero
    private Integer entero(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Comando parsearConectar(String resto) {
        String[] d = datos(resto);
        if (d.length != 2) {
            salida.escribir("Uso: connect <ip> <nombre>   (ejemplo: connect localhost Dylan)");
            return null;
        }
        if (cliente.isConectado()) {
            salida.escribir("Ya está conectado.");
            return null;
        }
        String problema = GameConfig.problemaNombre(d[1]);
        if (problema != null) {
            salida.escribir(problema);
            return null;
        }
        return new ComandoConectar(cliente, d[0], d[1], salida);
    }

    private Comando parsearChat(String texto) {
        if (texto.isEmpty()) {
            salida.escribir("Uso: chat <texto>");
            return null;
        }
        if (texto.length() > GameConfig.MAX_LARGO_CHAT) {
            salida.escribir("El mensaje es muy largo: " + texto.length() + " caracteres (máximo " + GameConfig.MAX_LARGO_CHAT + ").");
            return null;
        }
        if (!conectado()) return null;
        return new ComandoChat(cliente, texto, salida);
    }

    private Comando parsearPlace(String resto) {
        String[] d = datos(resto);
        Integer x = d.length == 3 ? entero(d[1]) : null;
        Integer y = d.length == 3 ? entero(d[2]) : null;
        if (x == null || y == null) {
            salida.escribir("Uso: place <tipo> <x> <y>   (ejemplo: place radar 2 3)");
            return null;
        }
        if (!conectado()) return null;
        return new ComandoPlace(cliente, d[0].toLowerCase(), x, y);
    }

    private Comando parsearScan(String resto) {
        String[] d = datos(resto);
        Integer x = d.length == 2 ? entero(d[0]) : null;
        Integer y = d.length == 2 ? entero(d[1]) : null;
        if (x == null || y == null) {
            salida.escribir("Uso: scan <x> <y>   (centro del área de 3x3, ejemplo: scan 5 5)");
            return null;
        }
        if (!conectado()) return null;
        return new ComandoScan(cliente, x, y);
    }

    //move <droneId> <x> <y>
    private Comando parsearMove(String resto) {
        String[] d = datos(resto);
        Integer x = d.length == 3 ? entero(d[1]) : null;
        Integer y = d.length == 3 ? entero(d[2]) : null;
        if (x == null || y == null) {
            salida.escribir("Uso: move <droneId> <x> <y>");
            return null;
        }
        return new ComandoMove(d[0], x, y, salida);
    }

    //send <tipo> <x> <y> [direccion]   o   send multishot
    private Comando parsearSend(String resto) {
        String[] d = datos(resto);
        String uso = "Uso: send <tipo> <x> <y> [direccion]   (ejemplos: send bomb 3 4 | send sniper 0 5 derecha | send multishot)";
        if (d.length == 0) {
            salida.escribir(uso);
            return null;
        }
        String tipo = d[0].toLowerCase();
        CreadorDrone creador = RegistroDrones.get(tipo);
        if (creador == null) {
            salida.escribir("Dron desconocido: " + tipo + ". Use: " + String.join(", ", RegistroDrones.tipos()) + ".");
            return null;
        }
        Drone drone = creador.crearDrone();   //solo para saber si usa x y, y si es de largo alcance
        Integer x = null;
        Integer y = null;
        String direccion = null;
        if (drone.usaObjetivo()) {
            if (d.length < 3 || d.length > 4) {
                salida.escribir(uso);
                return null;
            }
            x = entero(d[1]);
            y = entero(d[2]);
            if (x == null || y == null) {
                salida.escribir(uso);
                return null;
            }
            if (d.length == 4) {
                if (!(drone instanceof LargoAlcance)) {
                    salida.escribir("Solo el sniper usa dirección.");
                    return null;
                }
                if (Direccion.desdeTexto(d[3]) == null) {
                    salida.escribir("Dirección inválida: " + d[3] + ". Use: arriba, abajo, izquierda o derecha.");
                    return null;
                }
                direccion = d[3].toLowerCase();
            }
        } else if (d.length == 3) {
            //el enunciado usa send <tipo> x y para todos: se aceptan, pero este dron elige sus celdas al azar
            if (entero(d[1]) == null || entero(d[2]) == null) {
                salida.escribir(uso);
                return null;
            }
            salida.escribir("El " + tipo + " elige sus celdas al azar: no usa x y.");
        } else if (d.length != 1) {
            salida.escribir("Uso: send " + tipo + "   o   send " + tipo + " <x> <y>   (elige sus celdas al azar)");
            return null;
        }
        if (!conectado()) return null;
        return new ComandoSend(cliente, tipo, x, y, direccion);
    }
}
