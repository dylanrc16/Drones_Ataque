package com.mycompany.dron_attack.modelo;

import com.mycompany.dron_attack.red.models.VistaJugador;

/**
 * Prueba de scan y niebla de guerra, SIN red (Run File en NetBeans).
 * Revisa que la VistaJugador nunca muestre del rival algo que no se reveló.
 *
 * @author dylnr
 */
public class PruebaNiebla {
    private static int fallas = 0;

    private static void revisar(String que, boolean resultado) {
        System.out.println((resultado ? "  OK    " : "  FALLA ") + que);
        if (!resultado) fallas++;
    }

    //cuántas celdas del mapa NO son '?'
    private static int visibles(char[][] mapa) {
        int n = 0;
        for (char[] fila : mapa) {
            for (char c : fila) {
                if (c != VistaJugador.OCULTA) n++;
            }
        }
        return n;
    }

    private static void armarBase(Jugador j) {
        j.getMapa().colocar(TipoEstructura.CUARTEL, 0, 0);
        j.getMapa().colocar(TipoEstructura.RADAR, 5, 5);
        j.getMapa().colocar(TipoEstructura.TORRE, 6, 4);
        j.getMapa().colocar(TipoEstructura.DEPOSITO, 9, 9);
    }

    public static void main(String[] args) {
        Partida partida = new Partida();
        Jugador ana = new Jugador("Ana");
        Jugador beto = new Jugador("Beto");
        partida.agregarJugador(ana);
        partida.agregarJugador(beto);
        armarBase(ana);
        armarBase(beto);
        partida.listo(ana);
        partida.listo(beto);
        revisar("empezó la batalla, turno de Ana", partida.esSuTurno(ana));

        System.out.println("== Vista inicial");
        VistaJugador v = partida.vistaPara(ana);
        revisar("el mapa enemigo empieza todo oculto", visibles(v.getMapaEnemigo()) == 0);
        revisar("el mapa propio muestra el cuartel en (0,0)", v.getMapaPropio()[0][0] == 'C');
        revisar("el mapa propio muestra la torre en (6,4)", v.getMapaPropio()[4][6] == 'T');
        revisar("el mapa propio muestra vacío en (1,1)", v.getMapaPropio()[1][1] == VistaJugador.VACIA);
        revisar("es mi turno", v.isMiTurno() && "Ana".equals(v.getTurnoDe()));
        revisar("rival = Beto", "Beto".equals(v.getNombreRival()));
        revisar("4 tipos de estructura activos", v.getEstructurasActivas().get("radar") == 1);

        System.out.println("== Ataque");
        partida.enviar(ana, "bomb", 2, 2, null);   //agua
        partida.enviar(ana, "bomb", 0, 0, null);   //cuartel de Beto
        v = partida.vistaPara(ana);
        revisar("se ven las 2 celdas atacadas", visibles(v.getMapaEnemigo()) == 2);
        revisar("(2,2) agua", v.getMapaEnemigo()[2][2] == VistaJugador.AGUA);
        revisar("(0,0) cuartel destruido ('c')", v.getMapaEnemigo()[0][0] == 'c');
        revisar("impactos = 1", v.getImpactos() == 1);
        VistaJugador vb = partida.vistaPara(beto);
        revisar("Beto ve su cuartel destruido", vb.getMapaPropio()[0][0] == 'c');
        revisar("el vacío ('o') no cuenta como ruina", !VistaJugador.esDestruida(VistaJugador.AGUA));
        revisar("en el texto de status se ve X", VistaJugador.dibujar(vb.getMapaPropio())[1].contains("X"));
        revisar("Beto ve el agua en su base", vb.getMapaPropio()[2][2] == VistaJugador.AGUA);
        revisar("Beto: 0 cuarteles activos", vb.getEstructurasActivas().get("cuartel") == 0);
        revisar("Beto no ve nada de Ana", visibles(vb.getMapaEnemigo()) == 0);

        System.out.println("== Scan");
        partida.escanear(ana, 5, 5);
        v = partida.vistaPara(ana);
        revisar("se ven 2 + 9 celdas", visibles(v.getMapaEnemigo()) == 11);
        revisar("el scan muestra el radar en (5,5)", v.getMapaEnemigo()[5][5] == 'R');
        revisar("el scan muestra la torre en (6,4)", v.getMapaEnemigo()[4][6] == 'T');
        revisar("(4,4) revelada y vacía", v.getMapaEnemigo()[4][4] == VistaJugador.VACIA);
        revisar("(9,9) (depósito) sigue oculto", v.getMapaEnemigo()[9][9] == VistaJugador.OCULTA);
        revisar("zonas descubiertas = 11", v.getZonasDescubiertas() == 11);
        revisar("energía: 40 - 10 - 10 - 5 = 15", v.getEnergia() == 15);
        partida.escanear(ana, 9, 0);
        revisar("scan en la esquina: solo 4 celdas más", visibles(partida.vistaPara(ana).getMapaEnemigo()) == 15);

        System.out.println("== Lo escaneado se ve actualizado");
        partida.enviar(ana, "bomb", 6, 4, null);   //la torre que vio con scan (energía 10 -> 0)
        revisar("la torre escaneada ahora se ve destruida ('t')", partida.vistaPara(ana).getMapaEnemigo()[4][6] == 't');

        System.out.println("== Validaciones del scan");
        partida.escanear(beto, 1, 1);
        revisar("fuera de turno no revela nada", visibles(partida.vistaPara(beto).getMapaEnemigo()) == 0);
        partida.escanear(ana, 1, 1);   //energía 0
        revisar("sin energía no revela nada", visibles(partida.vistaPara(ana).getMapaEnemigo()) == 15);
        partida.pasar(ana);
        beto.getMapa().recibirImpacto(5, 5);   //Beto pierde su radar
        partida.escanear(beto, 1, 1);
        revisar("sin radar no revela nada", visibles(partida.vistaPara(beto).getMapaEnemigo()) == 0);
        ana.getMapa().recibirImpacto(5, 5);
        revisar("lo que pasa en la base de Ana no se filtra a Beto", visibles(partida.vistaPara(beto).getMapaEnemigo()) == 0);

        System.out.println(fallas == 0 ? "\nTODO OK" : "\n" + fallas + " PRUEBA(S) FALLARON");
    }
}
