package com.mycompany.dron_attack;

import com.mycompany.dron_attack.red.cliente.Cliente;
import com.mycompany.dron_attack.red.cliente.EscuchaCliente;
import java.util.Scanner;

/**
 * Cliente TEMPORAL por consola, solo para probar la red (paso 2).
 * En el paso 3 se cambia por la ventana con textField + textArea y el patrón Command.
 *
 * Uso: pide la IP del servidor y el nombre; después cada línea que se escribe
 * se manda como chat al rival. "salir" termina.
 *
 * @author dylnr
 */
public class MainCliente {

    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        Cliente cliente = new Cliente();

        //quien muestra lo que llega del servidor: por ahora, la consola
        cliente.setEscucha(new EscuchaCliente() {
            @Override
            public void mostrarMensaje(String texto) {
                System.out.println(texto);
            }

            @Override
            public void conexionRechazada(String motivo) {
                System.out.println("[Servidor] Rechazado: " + motivo);
                cliente.cerrar();
                System.exit(0);
            }
        });

        System.out.print("IP del servidor (Enter = localhost): ");
        String ip = teclado.nextLine().trim();
        if (ip.isEmpty()) ip = "localhost";
        System.out.print("Nombre: ");
        String nombre = teclado.nextLine().trim();

        if (!cliente.conectarCliente(ip, nombre)) {
            System.out.println("No se pudo conectar. Revise la IP y que el servidor esté corriendo.");
            return;
        }

        System.out.println("Conectado. Escriba un mensaje y Enter para chatear ('salir' para terminar).");
        while (teclado.hasNextLine()) {
            String linea = teclado.nextLine().trim();
            if (linea.isEmpty()) continue;
            if (linea.equalsIgnoreCase("salir")) break;
            cliente.enviarChat(linea);
            System.out.println("[Tú]: " + linea);
        }
        cliente.cerrar();
        System.exit(0);
    }
}
