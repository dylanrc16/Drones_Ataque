package com.mycompany.dron_attack.comandos;

import com.mycompany.dron_attack.red.cliente.Cliente;

/**
 * connect ip nombre: abre la conexión con el servidor y se presenta con el nombre.
 * Si el servidor lo rechaza (nombre repetido, partida llena), el aviso llega
 * después por ThreadCliente y se puede volver a intentar.
 *
 * @author dylnr
 */
public class ComandoConectar implements Comando {
    private final Cliente cliente;
    private final String ip;
    private final String nombre;
    private final Salida salida;

    public ComandoConectar(Cliente cliente, String ip, String nombre, Salida salida) {
        this.cliente = cliente;
        this.ip = ip;
        this.nombre = nombre;
        this.salida = salida;
    }

    //conectar puede tardar hasta 3 s (IP mala): se hace en otro hilo para que la ventana no se congele.
    //synchronized (cliente): si se escribe connect dos veces seguidas, el segundo espera y ve que ya está conectado
    @Override
    public void ejecutar() {
        salida.escribir("Conectando con " + ip + "...");
        new Thread(() -> {
            synchronized (cliente) {
                if (cliente.isConectado()) {
                    salida.escribir("Ya está conectado.");
                } else if (cliente.conectarCliente(ip, nombre)) {
                    //todavía puede rechazarlo (nombre repetido, partida llena): la confirmación es el "Bienvenido"
                    salida.escribir("Conexión abierta. Presentándose como " + nombre + "...");
                } else {
                    salida.escribir("No se pudo conectar con " + ip + ". Revise la IP y que el servidor esté corriendo.");
                }
            }
        }, "conectar").start();
    }
}
