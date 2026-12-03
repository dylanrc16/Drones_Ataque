package com.mycompany.dron_attack.red.models;

import java.io.Serializable;

/**
 * Lo único que viaja por el socket, en las dos direcciones.
 *
 * Cliente -> Servidor
 *   NOMBRE      0: nombre
 *   PLACE       0: tipo (cuartel, radar, torre, deposito)   1: x   2: y
 *   LISTO       sin parámetros (terminó de colocar)
 *   SEND        0: tipoDron   1: x   2: y   3: dirección (opcional, solo sniper)
 *   SCAN        0: x   1: y   (centro del área 3x3)
 *   PASS        sin parámetros
 *   CHAT        0: texto
 *   SURRENDER   sin parámetros
 *
 * Servidor -> Cliente
 *   ESTADO      objeto: VistaJugador (distinta para cada jugador)
 *   CHAT        0: texto            (lo escribió el rival)
 *   INFO        0: texto            (resultado o error, solo para ese cliente)
 *   EVENTO      0: tipo   1: texto
 *   RECHAZO     0: motivo           (el servidor cierra la conexión)
 *   FIN         0: ganador   1: motivo
 *
 * @author dylnr
 */
public class Mensaje implements Serializable {
    public String tipo;
    public String[] parametros;
    public Serializable objeto;     // para mandar cosas que no son texto (VistaJugador)

    public Mensaje(String tipo, int cantidadParametros) {
        this.tipo = tipo;
        parametros = new String[cantidadParametros];
    }

    @Override
    public String toString() {
        String str = tipo;
        for (int i = 0; i < parametros.length; i++) {
            str += "  " + parametros[i];
        }
        return str;
    }
}
