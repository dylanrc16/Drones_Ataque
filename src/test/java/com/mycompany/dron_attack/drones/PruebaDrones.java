package com.mycompany.dron_attack.drones;

import com.mycompany.dron_attack.modelo.Coordenada;
import com.mycompany.dron_attack.modelo.Mapa;
import com.mycompany.dron_attack.modelo.TipoEstructura;
import java.util.HashSet;
import java.util.List;

/**
 * Prueba de los drones y el Factory Method, SIN red (Run File en NetBeans).
 *
 * @author dylnr
 */
public class PruebaDrones {
    private static int fallas = 0;

    private static void revisar(String que, boolean resultado) {
        System.out.println((resultado ? "  OK    " : "  FALLA ") + que);
        if (!resultado) fallas++;
    }

    private static boolean es(List<Coordenada> celdas, int x, int y) {
        return celdas.size() == 1 && celdas.get(0).equals(new Coordenada(x, y));
    }

    public static void main(String[] args) {
        System.out.println("== Factory Method (RegistroDrones)");
        revisar("bomb -> BombDrone", RegistroDrones.get("bomb").crearDrone() instanceof BombDrone);
        revisar("explosive -> ExplosiveDrone", RegistroDrones.get("explosive").crearDrone() instanceof ExplosiveDrone);
        revisar("SNIPER (mayúsculas) -> SniperDrone", RegistroDrones.get("SNIPER").crearDrone() instanceof SniperDrone);
        revisar("multishot -> MultiShotDrone", RegistroDrones.get("multishot").crearDrone() instanceof MultiShotDrone);
        revisar("laser -> null", RegistroDrones.get("laser") == null);
        revisar("cada creación es un dron nuevo", RegistroDrones.get("bomb").crearDrone() != RegistroDrones.get("bomb").crearDrone());
        revisar("costos 10/20/15/25", RegistroDrones.get("bomb").crearDrone().getCosto() == 10
                && RegistroDrones.get("explosive").crearDrone().getCosto() == 20
                && RegistroDrones.get("sniper").crearDrone().getCosto() == 15
                && RegistroDrones.get("multishot").crearDrone().getCosto() == 25);
        revisar("costo mínimo = 10", RegistroDrones.costoMinimo() == 10);

        System.out.println("== Interfaz LargoAlcance");
        revisar("el sniper es de largo alcance", RegistroDrones.get("sniper").crearDrone() instanceof LargoAlcance);
        revisar("el bomb no", !(RegistroDrones.get("bomb").crearDrone() instanceof LargoAlcance));
        revisar("alcance del sniper = 6", ((LargoAlcance) RegistroDrones.get("sniper").crearDrone()).getAlcance() == 6);

        Mapa mapa = new Mapa(10);

        System.out.println("== BombDrone");
        Drone bomb = new BombDrone(10);
        revisar("(3,4) -> solo (3,4)", es(bomb.getCeldasAfectadas(3, 4, mapa), 3, 4));
        revisar("fuera -> ninguna", bomb.getCeldasAfectadas(10, 4, mapa).isEmpty());

        System.out.println("== ExplosiveDrone");
        Drone explosive = new ExplosiveDrone(20);
        revisar("centro (5,5) -> 9 celdas", explosive.getCeldasAfectadas(5, 5, mapa).size() == 9);
        revisar("esquina (0,0) -> 4 celdas", explosive.getCeldasAfectadas(0, 0, mapa).size() == 4);
        revisar("borde (9,5) -> 6 celdas", explosive.getCeldasAfectadas(9, 5, mapa).size() == 6);

        System.out.println("== SniperDrone (precisión 1.0: no falla)");
        Mapa conRadar = new Mapa(10);
        conRadar.colocar(TipoEstructura.RADAR, 3, 5);
        SniperDrone sniper = new SniperDrone(15, 6, 1.0);
        sniper.setDireccion(Direccion.DERECHA);
        revisar("desde (0,5) a la derecha golpea el radar en (3,5)", es(sniper.getCeldasAfectadas(0, 5, conRadar), 3, 5));
        sniper.setDireccion(Direccion.ARRIBA);
        revisar("sin estructuras: última celda del alcance (0,5)->(0,0)", es(sniper.getCeldasAfectadas(0, 5, conRadar), 0, 0));
        sniper.setDireccion(Direccion.DERECHA);
        revisar("se corta en el borde: (8,1) -> (9,1)", es(sniper.getCeldasAfectadas(8, 1, conRadar), 9, 1));
        revisar("alcance 6: (0,1) -> (6,1)", es(sniper.getCeldasAfectadas(0, 1, conRadar), 6, 1));
        sniper.setDireccion(null);
        revisar("sin dirección: una al azar (1 celda)", sniper.getCeldasAfectadas(4, 4, conRadar).size() == 1);

        System.out.println("== SniperDrone (precisión 0.0: siempre falla)");
        SniperDrone malo = new SniperDrone(15, 6, 0.0);
        malo.setDireccion(Direccion.DERECHA);
        boolean siempreVecina = true;
        for (int i = 0; i < 50; i++) {
            Coordenada c = malo.getCeldasAfectadas(0, 5, conRadar).get(0);
            int dist = Math.max(Math.abs(c.getX() - 3), Math.abs(c.getY() - 5));
            if (dist != 1) siempreVecina = false;
        }
        revisar("se desvía a una vecina del radar (50 veces)", siempreVecina);
        revisar("el detalle dice que se desvió", malo.getDetalle().contains("desvió"));

        System.out.println("== MultiShotDrone");
        Drone multi = new MultiShotDrone(25);
        revisar("no usa x y", !multi.usaObjetivo());
        List<Coordenada> tres = multi.getCeldasAfectadas(0, 0, mapa);
        revisar("3 celdas distintas", tres.size() == 3 && new HashSet<>(tres).size() == 3);
        Mapa casiLleno = new Mapa(5);
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 5; x++) {
                if (!(x == 1 && y == 1) && !(x == 4 && y == 3)) casiLleno.recibirImpacto(x, y);
            }
        }
        List<Coordenada> libres = multi.getCeldasAfectadas(0, 0, casiLleno);
        revisar("solo elige celdas sin impactar (quedan 2)", libres.size() == 2
                && libres.contains(new Coordenada(1, 1)) && libres.contains(new Coordenada(4, 3)));

        System.out.println(fallas == 0 ? "\nTODO OK" : "\n" + fallas + " PRUEBA(S) FALLARON");
    }
}
