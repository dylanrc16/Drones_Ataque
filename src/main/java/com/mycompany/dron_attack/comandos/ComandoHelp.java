package com.mycompany.dron_attack.comandos;

import com.mycompany.dron_attack.config.GameConfig;

/**
 * help: muestra los comandos disponibles. Se resuelve en el cliente (no viaja al servidor).
 * Cada vez que se agrega un comando nuevo, se agrega su línea aquí.
 *
 * @author dylnr
 */
public class ComandoHelp implements Comando {
    private final Salida salida;

    public ComandoHelp(Salida salida) {
        this.salida = salida;
    }

    @Override
    public void ejecutar() {
        GameConfig c = GameConfig.getInstance();
        salida.escribir("Comandos disponibles (x = columna, y = fila, empiezan en 0):");
        salida.escribir("  connect <ip> <nombre>      conectarse al servidor (ip: localhost si es esta PC)");
        salida.escribir("  -- preparación --");
        salida.escribir("  place <tipo> <x> <y>       colocar una estructura: cuartel, radar, torre, deposito"
                + " (máximo " + c.getMaxEstructuras() + ")");
        salida.escribir("  listo                      terminó de colocar (necesita una de cada tipo)");
        salida.escribir("  -- batalla (en su turno, máximo " + c.getMaxDronesPorTurno() + " drones por turno) --");
        salida.escribir("  send bomb <x> <y>          " + c.getCostoBomb() + " de energía, 1 celda");
        salida.escribir("  send explosive <x> <y>     " + c.getCostoExplosive() + ", área de 3x3 centrada en (x,y)");
        salida.escribir("  send sniper <x> <y> [dir]  " + c.getCostoSniper() + ", avanza hasta " + c.getAlcanceSniper()
                + " celdas (dir: arriba, abajo, izquierda, derecha; si no, al azar); necesita torre");
        salida.escribir("  send multishot [x y]       " + c.getCostoMultiShot() + ", 3 celdas al azar (x y no se usan)");
        salida.escribir("  scan <x> <y>               " + c.getCostoScan() + ", revela el área de 3x3 centrada en (x,y); necesita radar");
        salida.escribir("  place cuartel <x> <y>      reconstruir el cuartel si perdió todos (" + c.getCostoReconstruirCuartel() + " de energía)");
        salida.escribir("  pass                       terminar el turno");
        salida.escribir("  move <droneId> <x> <y>     no aplica: los drones atacan en cuanto se envían");
        salida.escribir("  Depósitos: cada depósito activo sube el poder de sus drones (hasta " + c.getTopeDepositos() + ").");
        salida.escribir("    Con 1 son los de arriba; con más: Bomb pega en vecinas, Explosive abarca más,");
        salida.escribir("    Sniper acierta más y MultiShot dispara más. Sin depósito hacen menos daño.");
        salida.escribir("  -- siempre --");
        salida.escribir("  surrender                  rendirse (gana el rival)");
        salida.escribir("  chat <texto>               mandar un mensaje al rival (aunque no sea su turno)");
        salida.escribir("  status                     ver energía, turno, estructuras y los dos mapas");
        salida.escribir("  help                       mostrar esta ayuda");
    }
}
