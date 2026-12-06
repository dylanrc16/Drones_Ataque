package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.red.models.VistaJugador;

/**
 * Patrón Observer: lo implementa cada panel que quiere enterarse de lo que pasa
 * en la partida. Se suscribe con estadoCliente.agregarObservador(this).
 *
 * Siempre se llama desde el hilo de Swing, así que el panel puede tocar sus
 * componentes sin problema.
 *
 * @author dylnr
 */
public interface ObservadorEstado {

    // llegó una vista nueva de la partida
    void actualizar(VistaJugador vista);

    // llegó un evento (TURNO, ATACADO, ...). default: el panel que no lo necesita no lo implementa
    default void eventoRecibido(String tipo, String texto) {
    }

    // terminó la partida: ganador ("" = empate) y por qué. default: el panel que no lo necesita no lo implementa
    default void finPartida(String ganador, String motivo) {
    }

    // se cerró la conexión con el servidor. default: el panel que no lo necesita no lo implementa
    default void desconectado() {
    }
}
