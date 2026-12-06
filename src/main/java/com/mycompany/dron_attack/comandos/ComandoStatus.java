package com.mycompany.dron_attack.comandos;

import com.mycompany.dron_attack.red.models.VistaJugador;
import java.util.Map;
import java.util.function.Supplier;

/**
 * status: muestra el panel de estado y los dos mapas en texto.
 * Se resuelve en el cliente con la última VistaJugador que llegó (no viaja al servidor).
 *
 * Recibe un Supplier (interfaz de Java con un solo método, get()) que le da la
 * vista actual. Así este paquete no depende de la clase de la vista que la guarda.
 *
 * @author dylnr
 */
public class ComandoStatus implements Comando {
    private final Supplier<VistaJugador> fuente;
    private final Salida salida;

    public ComandoStatus(Supplier<VistaJugador> fuente, Salida salida) {
        this.fuente = fuente;
        this.salida = salida;
    }

    @Override
    public void ejecutar() {
        VistaJugador v = fuente.get();
        if (v == null) {
            salida.escribir("Todavía no hay datos de la partida: conéctese con connect <ip> <nombre>.");
            return;
        }
        String turno;
        if (v.getTurnoDe() == null) {
            turno = "-";
        } else {
            turno = v.isMiTurno() ? "el tuyo" : "de " + v.getTurnoDe();
        }
        String activas = "";
        for (Map.Entry<String, Integer> e : v.getEstructurasActivas().entrySet()) {
            activas += (activas.isEmpty() ? "" : ", ") + e.getKey() + " " + e.getValue();
        }
        salida.escribir("===== " + v.getNombre() + " vs " + (v.getNombreRival() == null ? "(esperando rival)" : v.getNombreRival()));
        salida.escribir("Fase: " + v.getFase() + "   Turno: " + turno + "   Energía: " + v.getEnergia());
        salida.escribir("Estructuras activas: " + activas);
        salida.escribir("Impactos realizados: " + v.getImpactos() + "   Zonas descubiertas: " + v.getZonasDescubiertas());

        //los dos mapas lado a lado
        String[] propio = VistaJugador.dibujar(v.getMapaPropio());
        String[] enemigo = VistaJugador.dibujar(v.getMapaEnemigo());
        int ancho = propio[0].length() + 4;
        salida.escribir(rellenar("Tu base", ancho) + "Base enemiga");
        for (int i = 0; i < propio.length; i++) {
            salida.escribir(rellenar(propio[i], ancho) + enemigo[i]);
        }
        salida.escribir("C cuartel  R radar  T torre  D deposito  X destruida  o agua  . vacía  ? oculta");
    }

    private String rellenar(String texto, int ancho) {
        return texto.length() >= ancho ? texto : texto + " ".repeat(ancho - texto.length());
    }
}
