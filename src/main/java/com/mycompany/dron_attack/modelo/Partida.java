package com.mycompany.dron_attack.modelo;

import com.mycompany.dron_attack.config.GameConfig;
import com.mycompany.dron_attack.drones.CreadorDrone;
import com.mycompany.dron_attack.drones.Direccion;
import com.mycompany.dron_attack.drones.Drone;
import com.mycompany.dron_attack.drones.LargoAlcance;
import com.mycompany.dron_attack.drones.RegistroDrones;
import com.mycompany.dron_attack.red.models.VistaJugador;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * El árbitro del juego (vive en el servidor): los 2 jugadores, la fase y el turno.
 * Todos los métodos son synchronized porque los llaman los hilos de los dos
 * clientes al mismo tiempo. Las acciones siguen el orden validar -> actuar -> notificar.
 *
 * Para avisar a los jugadores usa una EscuchaPartida (el servidor), así no sabe de sockets.
 *
 * @author dylnr
 */
public class Partida {
    public static final int MAX_JUGADORES = 2;
    public static final int PUNTOS_ESTRUCTURA = 100;   //score por estructura destruida
    public static final int PUNTOS_VACIO = 10;         //score por celda vacía atacada

    private final ArrayList<Jugador> jugadores = new ArrayList<>();
    private final EscuchaPartida escucha;
    private Fase fase = Fase.ESPERANDO;
    private int turno;   // índice en jugadores de quien juega

    //tiempo por turno: cada turno tiene un número; el reloj solo pasa el turno
    //si cuando se cumple el tiempo sigue siendo el MISMO turno
    private final Timer reloj = new Timer("reloj-turnos", true);   //daemon: no impide cerrar el programa
    private int numeroTurno;
    private int turnosJugados;   //turnos terminados (de los dos): para el límite maxTurnos

    //sin escucha: para probar el modelo solo (no avisa nada)
    public Partida() {
        this(null);
    }

    public Partida(EscuchaPartida escucha) {
        this.escucha = escucha;
    }

    public synchronized Fase getFase() {
        return fase;
    }

    //copia: quien la recorra no choca con otro hilo que agregue o quite
    public synchronized ArrayList<Jugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    /**
     * Revisa y agrega en un solo paso (synchronized): si dos clientes entran a la
     * vez, no pueden pasar los dos. Devuelve null si entró, o el motivo del rechazo.
     */
    public synchronized String agregarJugador(Jugador j) {
        if (fase == Fase.BATALLA || fase == Fase.TERMINADA) {
            return "La partida ya empezó.";
        }
        if (jugadores.size() >= MAX_JUGADORES) {
            return "La partida está llena (máximo " + MAX_JUGADORES + " jugadores).";
        }
        for (Jugador otro : jugadores) {
            //sin importar mayúsculas: "ana" y "Ana" se confundirían
            if (otro.getNombre().equalsIgnoreCase(j.getNombre())) {
                return "Ya hay un jugador llamado " + otro.getNombre() + ". Use otro nombre.";
            }
        }
        jugadores.add(j);
        if (jugadores.size() == MAX_JUGADORES) {
            fase = Fase.PREPARACION;
        }
        estadoCambio();   //el rival ya ve el nombre del nuevo (al nuevo se le manda al terminar de registrarse)
        return null;
    }

    //si alguien se va con la partida ya armada (preparación o batalla), gana el otro;
    //si se va mientras esperaba rival, solo se quita
    public synchronized void quitarJugador(Jugador j) {
        if (!jugadores.contains(j)) return;
        if (fase == Fase.PREPARACION || fase == Fase.BATALLA) {
            terminar(getRival(j), j.getNombre() + " se desconectó.");   //antes de quitarlo: la vista final necesita su mapa
        }
        jugadores.remove(j);
        if (fase != Fase.TERMINADA) estadoCambio();
    }

    // ======== Fin de la partida ========

    //SURRENDER: se rinde (en preparación o batalla, sea o no su turno). Gana el rival
    public synchronized void rendirse(Jugador j) {
        if (fase == Fase.TERMINADA) {
            avisar(j, "La partida ya terminó.");
            return;
        }
        Jugador rival = getRival(j);
        if (rival == null) {
            avisar(j, "Todavía no hay rival: no hay partida que rendir.");
            return;
        }
        terminar(rival, j.getNombre() + " se rindió.");
    }

    /**
     * Termina la partida: detiene el reloj, le muestra a cada uno la base completa
     * del rival y avisa al servidor (que manda FIN y desconecta a los dos).
     * ganador == null es empate.
     */
    private void terminar(Jugador ganador, String motivo) {
        if (fase == Fase.TERMINADA) return;
        fase = Fase.TERMINADA;
        numeroTurno++;    //si el reloj de este turno se cumple después, ya no hace nada
        reloj.cancel();   //esta partida ya no necesita reloj (el servidor crea una nueva)
        for (Jugador j : jugadores) {
            j.revelarTodo();
        }
        estadoCambio();   //la vista final, con todo revelado
        if (escucha != null) escucha.finPartida(ganador, motivo);
    }

    //al llegar a maxTurnos gana el de más score; si empatan, es empate
    private void terminarPorScore() {
        Jugador a = jugadores.get(0);
        Jugador b = jugadores.get(1);
        Jugador ganador = a.getScore() > b.getScore() ? a : b.getScore() > a.getScore() ? b : null;
        terminar(ganador, "Se llegó al límite de " + turnosJugados + " turnos. Score: "
                + a.getNombre() + " " + a.getScore() + ", " + b.getNombre() + " " + b.getScore() + ".");
    }

    //el otro jugador (null si todavía no hay)
    public synchronized Jugador getRival(Jugador j) {
        for (Jugador otro : jugadores) {
            if (otro != j) return otro;
        }
        return null;
    }

    public synchronized Jugador getJugadorEnTurno() {
        if (fase != Fase.BATALLA) return null;
        return jugadores.get(turno);
    }

    public synchronized boolean esSuTurno(Jugador j) {
        return getJugadorEnTurno() == j;
    }

    // ======== Fase de preparación ========

    //se puede armar la base mientras llega el rival (ESPERANDO) o ya con él (PREPARACION)
    private boolean enPreparacion() {
        return fase == Fase.ESPERANDO || fase == Fase.PREPARACION;
    }

    //PLACE: colocar una estructura en la base propia.
    //En batalla solo sirve para reconstruir el cuartel (decisión de Dylan)
    public synchronized void colocar(Jugador j, String tipoTexto, int x, int y) {
        //validar
        if (fase == Fase.BATALLA && TipoEstructura.desdeTexto(tipoTexto) == TipoEstructura.CUARTEL) {
            reconstruirCuartel(j, x, y);
            return;
        }
        if (!enPreparacion()) {
            avisar(j, "Ya no se pueden colocar estructuras: la batalla empezó. "
                    + "Solo se puede reconstruir el cuartel (place cuartel x y) si los perdió todos.");
            return;
        }
        if (j.isListo()) {
            avisar(j, "Ya marcó listo: su base no se puede cambiar.");
            return;
        }
        TipoEstructura tipo = TipoEstructura.desdeTexto(tipoTexto);
        if (tipo == null) {
            avisar(j, "Tipo desconocido: " + tipoTexto + ". Use: cuartel, radar, torre o deposito.");
            return;
        }
        Mapa mapa = j.getMapa();
        if (!mapa.dentro(x, y)) {
            int max = mapa.getTamano() - 1;
            avisar(j, "(" + x + "," + y + ") está fuera del mapa: x e y van de 0 a " + max + ".");
            return;
        }
        if (!mapa.getCelda(x, y).estaVacia()) {
            avisar(j, "En (" + x + "," + y + ") ya hay: " + mapa.getCelda(x, y).getTipo().getComando() + ".");
            return;
        }
        int maximo = GameConfig.getInstance().getMaxEstructuras();
        if (mapa.contarEstructuras() >= maximo) {
            avisar(j, "Ya colocó el máximo de " + maximo + " estructuras.");
            return;
        }
        //actuar
        mapa.colocar(tipo, x, y);
        //notificar
        String texto = "Colocado: " + tipo.getComando() + " en (" + x + "," + y + "). Estructuras: "
                + mapa.contarEstructuras() + "/" + maximo + ". ";
        if (j.tieneUnaDeCada()) {
            texto += "Ya tiene una de cada: escriba listo cuando quiera empezar.";
        } else {
            texto += "Faltan: " + faltantes(j) + ".";
        }
        avisar(j, texto);
        estadoCambio();
    }

    //LISTO: terminó de colocar. Cuando los dos están listos, empieza la batalla
    public synchronized void listo(Jugador j) {
        //validar
        if (!enPreparacion()) {
            avisar(j, "La batalla ya empezó.");
            return;
        }
        if (j.isListo()) {
            avisar(j, "Ya estaba listo. Esperando al rival...");
            return;
        }
        if (!j.tieneUnaDeCada()) {
            avisar(j, "Necesita al menos una de cada estructura. Faltan: " + faltantes(j) + ".");
            return;
        }
        //actuar
        j.setListo(true);
        //notificar
        Jugador rival = getRival(j);
        avisar(j, "Listo. Esperando al rival...");
        if (rival != null) {
            avisar(rival, j.getNombre() + " terminó de colocar.");
        }
        if (jugadores.size() == MAX_JUGADORES && rival.isListo()) {
            iniciarBatalla();
        }
        estadoCambio();
    }

    /**
     * Reconstruir el cuartel en batalla: en su turno, solo si no le queda ningún
     * cuartel activo, pagando costoReconstruirCuartel, en una celda sin estructura activa.
     * Esa celda vuelve a tener niebla para el rival (si no, lo vería aparecer). No termina el turno.
     */
    private void reconstruirCuartel(Jugador j, int x, int y) {
        //validar
        if (!validarTurno(j)) return;
        if (j.puedeEnviar()) {
            avisar(j, "Todavía tiene un cuartel activo: solo se puede reconstruir cuando los pierde todos.");
            return;
        }
        Mapa mapa = j.getMapa();
        if (!mapa.dentro(x, y)) {
            avisar(j, "(" + x + "," + y + ") está fuera del mapa: x e y van de 0 a " + (mapa.getTamano() - 1) + ".");
            return;
        }
        if (mapa.getCelda(x, y).tieneEstructuraActiva()) {
            avisar(j, "En (" + x + "," + y + ") hay una estructura activa: elija otra celda.");
            return;
        }
        int costo = GameConfig.getInstance().getCostoReconstruirCuartel();
        if (costo > j.getEnergia()) {
            avisar(j, "No le alcanza la energía: reconstruir el cuartel cuesta " + costo + " y tiene " + j.getEnergia() + ".");
            return;
        }
        //actuar
        j.gastar(costo);
        mapa.reconstruir(TipoEstructura.CUARTEL, x, y);
        getRival(j).ocultar(x, y);
        //notificar (el rival no se entera)
        avisar(j, "Cuartel reconstruido en (" + x + "," + y + "). Ya puede enviar drones. Energía: " + j.getEnergia() + ".");
        estadoCambio();
    }

    //las estructuras que le faltan, por ejemplo "torre, deposito"
    private String faltantes(Jugador j) {
        String texto = "";
        for (TipoEstructura t : TipoEstructura.values()) {
            if (j.getMapa().contarActivas(t) == 0) {
                texto += (texto.isEmpty() ? "" : ", ") + t.getComando();
            }
        }
        return texto;
    }

    // ======== Batalla: send ========

    /**
     * SEND: lanzar un dron contra la base del rival.
     * x e y pueden ser null para el MultiShot (no los usa). direccionTexto es opcional.
     */
    public synchronized void enviar(Jugador j, String tipo, Integer x, Integer y, String direccionTexto) {
        //validar
        if (!validarTurno(j)) return;
        CreadorDrone creador = RegistroDrones.get(tipo);
        if (creador == null) {
            avisar(j, "Dron desconocido: " + tipo + ". Use: " + String.join(", ", RegistroDrones.tipos()) + ".");
            return;
        }
        Drone drone = creador.crearDrone();   //Factory Method: Partida no sabe qué clase concreta es
        if (!j.puedeEnviar()) {
            avisar(j, "Sin cuartel activo no puede enviar drones. Reconstrúyalo con place cuartel x y ("
                    + GameConfig.getInstance().getCostoReconstruirCuartel() + " de energía), o haga scan o pass.");
            return;
        }
        int maxDrones = GameConfig.getInstance().getMaxDronesPorTurno();
        if (j.getDronesEsteTurno() >= maxDrones) {
            avisar(j, "Ya envió " + maxDrones + " drones este turno (el máximo). Puede hacer scan o pass.");
            return;
        }
        if (drone instanceof LargoAlcance && !j.tieneTorre()) {
            avisar(j, "El " + drone.getNombre() + " es de largo alcance: necesita una torre de comunicación activa.");
            return;
        }
        Jugador rival = getRival(j);
        Mapa mapaRival = rival.getMapa();
        if (drone.usaObjetivo()) {
            if (x == null || y == null) {
                avisar(j, "Uso: send " + tipo + " <x> <y>");
                return;
            }
            if (!mapaRival.dentro(x, y)) {
                avisar(j, "(" + x + "," + y + ") está fuera del mapa: x e y van de 0 a " + (mapaRival.getTamano() - 1) + ".");
                return;
            }
        }
        Direccion direccion = null;
        if (direccionTexto != null && !direccionTexto.isBlank()) {
            if (!(drone instanceof LargoAlcance)) {
                avisar(j, "Solo los drones de largo alcance (sniper) usan dirección.");
                return;
            }
            direccion = Direccion.desdeTexto(direccionTexto);
            if (direccion == null) {
                avisar(j, "Dirección inválida: " + direccionTexto + ". Use: arriba, abajo, izquierda o derecha.");
                return;
            }
        }
        if (drone.getCosto() > j.getEnergia()) {
            avisar(j, "No le alcanza la energía: " + drone.getNombre() + " cuesta " + drone.getCosto()
                    + " y tiene " + j.getEnergia() + ".");
            return;
        }

        //actuar
        j.gastar(drone.getCosto());
        j.contarDron();
        drone.setPoder(j.getPoder());   //el poder lo dan los depósitos activos del atacante
        boolean radarRival = rival.puedeEscanear();   //se mira ANTES del impacto: lo detecta aunque el dron destruya el radar
        if (drone instanceof LargoAlcance) {
            ((LargoAlcance) drone).setDireccion(direccion);
        }
        int ox = x == null ? 0 : x;
        int oy = y == null ? 0 : y;
        List<Coordenada> celdas = drone.getCeldasAfectadas(ox, oy, mapaRival);
        //el radar avisa ANTES que los impactos: primero se detecta el dron, después cae
        if (radarRival) {
            String hacia = drone.usaObjetivo() ? "hacia (" + x + "," + y + ")" : "hacia celdas al azar";
            evento(rival, "RADAR_DETECTA", "Tu radar detecta un dron enemigo: " + drone.getNombre() + " " + hacia + ".");
        }
        String destruidas = "";
        for (Coordenada c : celdas) {
            ResultadoImpacto resultado = mapaRival.recibirImpacto(c.getX(), c.getY());
            j.revelar(c.getX(), c.getY());   //toda celda atacada se revela para el atacante
            if (resultado == ResultadoImpacto.AGUA) {
                j.sumarScore(PUNTOS_VACIO);
            } else if (resultado == ResultadoImpacto.DESTRUIDA) {
                j.sumarImpacto();
                j.sumarScore(PUNTOS_ESTRUCTURA);
                TipoEstructura tipoCaido = mapaRival.getCelda(c.getX(), c.getY()).getTipo();
                String estructura = tipoCaido.getComando();
                destruidas += (destruidas.isEmpty() ? "" : ", ") + estructura + " " + c;
                avisarDestruccion(j, rival, tipoCaido, c);
            }
        }

        //notificar
        String donde = drone.usaObjetivo() ? " en (" + x + "," + y + ")" : "";
        String detalle = drone.getDetalle().isEmpty() ? "" : " [" + drone.getDetalle() + "]";
        String texto = drone.getNombre() + donde + " (poder " + drone.getPoder() + ")" + detalle
                + ": impactó " + celdas.size() + " celda(s) " + lista(celdas) + ". ";
        texto += destruidas.isEmpty() ? "No destruyó nada." : "Destruyó: " + destruidas + ".";
        texto += " Energía: " + j.getEnergia() + ". Drones este turno: " + j.getDronesEsteTurno() + "/" + maxDrones + ".";
        avisar(j, texto);
        evento(rival, "ATACADO", "Te atacaron con " + drone.getNombre() + " en " + lista(celdas) + ".");
        if (mapaRival.todoDestruido()) {
            terminar(j, j.getNombre() + " destruyó todas las estructuras de " + rival.getNombre() + ".");
            return;
        }
        if (j.getEnergia() < RegistroDrones.costoMinimo()) {
            avisar(j, "Ya no le alcanza para ningún dron: puede hacer scan o pass.");
        }
        estadoCambio();
    }

    //los avisos de una estructura destruida; si era el último cuartel o un depósito, se explica qué cambia
    private void avisarDestruccion(Jugador atacante, Jugador rival, TipoEstructura tipo, Coordenada c) {
        String paraAtacante = "¡Has destruido una estructura enemiga! " + nombreBonito(tipo) + " en " + c + ".";
        String paraRival = "Perdiste tu " + tipo.getComando() + " en " + c + ".";
        if (tipo == TipoEstructura.CUARTEL && !rival.puedeEnviar()) {
            paraAtacante += " Se quedó sin cuarteles.";
            paraRival = "Perdiste tu último cuartel en " + c + ". Reconstrúyalo con place cuartel x y ("
                    + GameConfig.getInstance().getCostoReconstruirCuartel() + " de energía).";
        } else if (tipo == TipoEstructura.DEPOSITO) {
            paraAtacante += " Sus drones pierden poder.";
            paraRival = "Perdiste un depósito en " + c + ": el poder de tus drones baja a " + rival.getPoder() + ".";
        }
        evento(atacante, "ESTRUCTURA_DESTRUIDA", paraAtacante);
        evento(rival, "ESTRUCTURA_PERDIDA", paraRival);
    }

    //"cuartel" -> "Cuartel", "deposito" -> "Depósito"
    private String nombreBonito(TipoEstructura tipo) {
        String n = tipo == TipoEstructura.DEPOSITO ? "depósito" : tipo.getComando();
        return Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }

    // ======== Batalla: scan ========

    //SCAN: revela el área de 3x3 centrada en (x, y) del mapa del rival. No termina el turno
    public synchronized void escanear(Jugador j, int x, int y) {
        //validar
        if (!validarTurno(j)) return;
        if (!j.puedeEscanear()) {
            avisar(j, "Sin radar activo no puede escanear.");
            return;
        }
        Mapa mapaRival = getRival(j).getMapa();
        if (!mapaRival.dentro(x, y)) {
            avisar(j, "(" + x + "," + y + ") está fuera del mapa: x e y van de 0 a " + (mapaRival.getTamano() - 1) + ".");
            return;
        }
        int costo = GameConfig.getInstance().getCostoScan();
        if (costo > j.getEnergia()) {
            avisar(j, "No le alcanza la energía: el scan cuesta " + costo + " y tiene " + j.getEnergia() + ".");
            return;
        }
        //actuar
        j.gastar(costo);
        int reveladas = 0;
        String encontradas = "";
        for (int cy = y - 1; cy <= y + 1; cy++) {
            for (int cx = x - 1; cx <= x + 1; cx++) {
                if (!mapaRival.dentro(cx, cy)) continue;
                j.revelar(cx, cy);
                reveladas++;
                Celda celda = mapaRival.getCelda(cx, cy);
                if (celda.tieneEstructuraActiva()) {
                    encontradas += (encontradas.isEmpty() ? "" : ", ") + celda.getTipo().getComando() + " (" + cx + "," + cy + ")";
                }
            }
        }
        //notificar (el rival no se entera: escanear es espiar)
        avisar(j, "Scan en (" + x + "," + y + "): " + reveladas + " celdas reveladas. "
                + (encontradas.isEmpty() ? "No se detectaron estructuras." : "Estructuras detectadas: " + encontradas + ".")
                + " Energía: " + j.getEnergia() + ".");
        estadoCambio();
    }

    //"(1,2) (3,4)"
    private String lista(List<Coordenada> celdas) {
        String texto = "";
        for (Coordenada c : celdas) {
            texto += (texto.isEmpty() ? "" : " ") + c;
        }
        return texto;
    }

    //true si j puede actuar ahora (batalla y su turno); si no, le dice por qué
    private boolean validarTurno(Jugador j) {
        if (fase == Fase.TERMINADA) {
            avisar(j, "La partida terminó.");
            return false;
        }
        if (fase != Fase.BATALLA) {
            avisar(j, "La batalla todavía no empieza.");
            return false;
        }
        if (!esSuTurno(j)) {
            avisar(j, "No es su turno. Espere a " + getJugadorEnTurno().getNombre() + ".");
            return false;
        }
        return true;
    }

    // ======== Turnos ========

    //PASS: termina su turno
    public synchronized void pasar(Jugador j) {
        if (!validarTurno(j)) return;
        avisar(j, "Pasó el turno.");
        cambiarTurno();
    }

    //empieza el primero que se conectó
    synchronized void iniciarBatalla() {
        fase = Fase.BATALLA;
        turno = 0;
        Jugador primero = jugadores.get(0);
        Jugador segundo = jugadores.get(1);
        evento(primero, "TURNO", "¡Empieza la batalla! Es tu turno (" + segundos() + " s). Energía: " + primero.getEnergia());
        evento(segundo, "TURNO", "¡Empieza la batalla! Turno de " + primero.getNombre() + ".");
        programarReloj();
    }

    //pasa el turno al rival, le recarga la energía y le avisa a los dos
    public synchronized void cambiarTurno() {
        if (fase != Fase.BATALLA) return;
        turnosJugados++;
        int maxTurnos = GameConfig.getInstance().getMaxTurnos();
        if (maxTurnos > 0 && turnosJugados >= maxTurnos) {
            terminarPorScore();
            return;
        }
        turno = (turno + 1) % jugadores.size();
        Jugador nuevo = jugadores.get(turno);
        //el primer turno de cada uno empieza con la energía inicial (los dos parejos);
        //desde su segundo turno se recarga. turnosJugados == 1: el segundo todavía no ha jugado
        if (turnosJugados > 1) nuevo.recargar();
        nuevo.reiniciarDrones();
        evento(nuevo, "TURNO", "Es tu turno (" + segundos() + " s). Energía: " + nuevo.getEnergia());
        Jugador otro = getRival(nuevo);
        if (otro != null) {
            evento(otro, "TURNO", "Turno de " + nuevo.getNombre() + ".");
        }
        programarReloj();
        estadoCambio();
    }

    private int segundos() {
        return GameConfig.getInstance().getSegundosPorTurno();
    }

    //programa el pase automático de ESTE turno
    private void programarReloj() {
        final int esteTurno = ++numeroTurno;
        reloj.schedule(new TimerTask() {
            @Override
            public void run() {
                tiempoAgotado(esteTurno);
            }
        }, segundos() * 1000L);
    }

    //lo llama el reloj (desde su propio hilo, por eso es synchronized)
    private synchronized void tiempoAgotado(int turnoDelReloj) {
        if (fase != Fase.BATALLA || turnoDelReloj != numeroTurno) return;   //ese turno ya había terminado
        avisar(jugadores.get(turno), "Se acabó su tiempo.");
        cambiarTurno();
    }

    // ======== Niebla de guerra: la vista de cada jugador ========

    /**
     * Lo que ve ESE jugador: su base completa y, del rival, solo las celdas que
     * él tiene reveladas (atacadas o escaneadas). Todo lo demás va como '?'.
     */
    public synchronized VistaJugador vistaPara(Jugador j) {
        GameConfig config = GameConfig.getInstance();
        Jugador rival = getRival(j);
        Jugador enTurno = getJugadorEnTurno();
        Mapa propio = j.getMapa();
        int n = propio.getTamano();

        char[][] mapaPropio = new char[n][n];
        char[][] mapaEnemigo = new char[n][n];
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                mapaPropio[y][x] = simbolo(propio.getCelda(x, y));
                if (rival != null && j.isRevelado(x, y)) {
                    mapaEnemigo[y][x] = simbolo(rival.getMapa().getCelda(x, y));
                } else {
                    mapaEnemigo[y][x] = VistaJugador.OCULTA;
                }
            }
        }
        LinkedHashMap<String, Integer> activas = new LinkedHashMap<>();
        for (TipoEstructura t : TipoEstructura.values()) {
            activas.put(t.getComando(), propio.contarActivas(t));
        }
        return new VistaJugador(j.getNombre(), rival == null ? null : rival.getNombre(), fase.name(),
                enTurno == null ? null : enTurno.getNombre(), enTurno == j, j.getEnergia(), j.isListo(),
                segundos(), activas, j.getImpactos(), j.contarReveladas(), mapaPropio, mapaEnemigo,
                j.getScore(), j.getPoder(), config.getTopeDepositos(), j.getDronesEsteTurno(), config.getMaxDronesPorTurno());
    }

    //cómo se dibuja una celda que se puede ver (destruida = la letra en minúscula)
    private char simbolo(Celda c) {
        if (c.isDestruida()) return VistaJugador.destruida(c.getTipo().getLetra());
        if (c.getTipo() != null) return c.getTipo().getLetra();
        if (c.isImpactada()) return VistaJugador.AGUA;
        return VistaJugador.VACIA;
    }

    //lo llama el servidor cuando un jugador termina de registrarse, para mandarle su primera vista
    public synchronized void notificarEstado() {
        estadoCambio();
    }

    // ======== Avisos (si no hay escucha, no se avisa nada) ========

    private void estadoCambio() {
        if (escucha != null) escucha.estadoCambio();
    }

    private void avisar(Jugador j, String texto) {
        if (escucha != null) escucha.avisar(j, texto);
    }

    private void evento(Jugador j, String tipo, String texto) {
        if (escucha != null) escucha.evento(j, tipo, texto);
    }
}
