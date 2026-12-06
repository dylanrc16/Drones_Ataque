package com.mycompany.dron_attack.modelo;

import com.mycompany.dron_attack.config.GameConfig;

/**
 * Prueba del modelo SIN red: se corre como un main normal (Run File en NetBeans).
 * Cada revisar() imprime OK o FALLA; al final dice cuántas fallaron.
 * Está en src/test para que no vaya dentro del programa que se entrega.
 *
 * @author dylnr
 */
public class PruebaModelo {
    private static int fallas = 0;

    private static void revisar(String que, boolean resultado) {
        System.out.println((resultado ? "  OK    " : "  FALLA ") + que);
        if (!resultado) fallas++;
    }

    public static void main(String[] args) {
        GameConfig config = GameConfig.getInstance();
        System.out.println("== GameConfig (" + config.getOrigen() + ")");
        revisar("es Singleton (misma instancia)", config == GameConfig.getInstance());
        revisar("tamaño del mapa = 10", config.getTamanoMapa() == 10);
        revisar("costo bomb = 10", config.getCostoBomb() == 10);

        System.out.println("== Mapa: colocar");
        Mapa mapa = new Mapa(10);
        revisar("colocar cuartel en (0,0)", mapa.colocar(TipoEstructura.CUARTEL, 0, 0));
        revisar("no colocar encima de otra", !mapa.colocar(TipoEstructura.RADAR, 0, 0));
        revisar("no colocar fuera (10,0)", !mapa.colocar(TipoEstructura.RADAR, 10, 0));
        revisar("no colocar fuera (-1,3)", !mapa.colocar(TipoEstructura.RADAR, -1, 3));
        revisar("colocar radar en (9,9)", mapa.colocar(TipoEstructura.RADAR, 9, 9));
        revisar("2 estructuras colocadas", mapa.contarEstructuras() == 2);

        System.out.println("== Mapa: impactos");
        revisar("agua en (5,5)", mapa.recibirImpacto(5, 5) == ResultadoImpacto.AGUA);
        revisar("(5,5) ya impactada", mapa.recibirImpacto(5, 5) == ResultadoImpacto.YA_IMPACTADA);
        revisar("fuera en (20,1)", mapa.recibirImpacto(20, 1) == ResultadoImpacto.FUERA);
        revisar("destruir radar en (9,9)", mapa.recibirImpacto(9, 9) == ResultadoImpacto.DESTRUIDA);
        revisar("la celda dice que era el radar", mapa.getCelda(9, 9).getTipo() == TipoEstructura.RADAR);
        revisar("0 radares activos", mapa.contarActivas(TipoEstructura.RADAR) == 0);
        revisar("todavía queda el cuartel", !mapa.todoDestruido());
        mapa.recibirImpacto(0, 0);
        revisar("todo destruido", mapa.todoDestruido());

        System.out.println("== Jugador");
        Jugador ana = new Jugador("Ana");
        revisar("energía inicial = 40", ana.getEnergia() == 40);
        revisar("sin estructuras no tiene una de cada", !ana.tieneUnaDeCada());
        ana.getMapa().colocar(TipoEstructura.CUARTEL, 1, 1);
        ana.getMapa().colocar(TipoEstructura.RADAR, 2, 2);
        ana.getMapa().colocar(TipoEstructura.TORRE, 3, 3);
        revisar("le falta el depósito", !ana.tieneUnaDeCada());
        ana.getMapa().colocar(TipoEstructura.DEPOSITO, 4, 4);
        revisar("tiene una de cada", ana.tieneUnaDeCada());
        revisar("puede enviar (cuartel)", ana.puedeEnviar());
        revisar("puede escanear (radar)", ana.puedeEscanear());
        revisar("tiene torre", ana.tieneTorre());
        ana.getMapa().recibirImpacto(1, 1);
        revisar("sin cuartel ya no puede enviar", !ana.puedeEnviar());
        revisar("gastar 25 con 40", ana.gastar(25) && ana.getEnergia() == 15);
        revisar("no gastar 20 con 15 (no descuenta)", !ana.gastar(20) && ana.getEnergia() == 15);
        ana.recargar();
        revisar("recargar: 15 + 30 = 45", ana.getEnergia() == 45);
        ana.recargar();
        revisar("recargar con tope: 60", ana.getEnergia() == 60);
        ana.revelar(3, 4);
        ana.revelar(3, 4);
        ana.revelar(50, 50);   //fuera: se ignora
        revisar("1 zona revelada", ana.contarReveladas() == 1 && ana.isRevelado(3, 4));

        System.out.println("== Partida");
        Partida partida = new Partida();
        Jugador beto = new Jugador("Beto");
        Jugador carlos = new Jugador("Carlos");
        Jugador dani = new Jugador("Dani");
        revisar("empieza ESPERANDO", partida.getFase() == Fase.ESPERANDO);
        revisar("entra Beto", partida.agregarJugador(beto) == null);
        revisar("con 1 sigue ESPERANDO", partida.getFase() == Fase.ESPERANDO);
        revisar("no entra otro 'beto' (nombre repetido)", partida.agregarJugador(new Jugador("beto")) != null);
        partida.agregarJugador(carlos);
        revisar("con 2 pasa a PREPARACION", partida.getFase() == Fase.PREPARACION);
        revisar("no entra un tercero", partida.agregarJugador(dani) != null);
        revisar("el rival de Beto es Carlos", partida.getRival(beto) == carlos);
        revisar("sin batalla no hay turno", partida.getJugadorEnTurno() == null);
        partida.iniciarBatalla();
        revisar("empieza Beto", partida.esSuTurno(beto) && !partida.esSuTurno(carlos));
        partida.cambiarTurno();
        revisar("turno de Carlos: su primer turno empieza con la inicial (40)", partida.esSuTurno(carlos) && carlos.getEnergia() == 40);
        partida.cambiarTurno();
        revisar("vuelve a Beto", partida.esSuTurno(beto));
        partida.quitarJugador(carlos);
        revisar("si alguien se va en batalla: TERMINADA", partida.getFase() == Fase.TERMINADA);

        System.out.println(fallas == 0 ? "\nTODO OK" : "\n" + fallas + " PRUEBA(S) FALLARON");
    }
}
