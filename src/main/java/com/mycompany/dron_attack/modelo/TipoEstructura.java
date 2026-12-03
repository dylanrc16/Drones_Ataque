package com.mycompany.dron_attack.modelo;

/**
 * Las 4 estructuras de una base. Cada una ocupa 1 celda (supuesto).
 *
 * @author dylnr
 */
public enum TipoEstructura {
    CUARTEL('C', "cuartel"),     // sin cuartel no se pueden enviar drones
    RADAR('R', "radar"),         // sin radar no se puede hacer scan
    TORRE('T', "torre"),         // torre de comunicación: necesaria para el sniper
    DEPOSITO('D', "deposito");   // depósito de armas: baja el costo de los drones

    private final char letra;      // cómo se dibuja en el mapa
    private final String comando;  // cómo se escribe en el comando place

    TipoEstructura(char letra, String comando) {
        this.letra = letra;
        this.comando = comando;
    }

    public char getLetra() {
        return letra;
    }

    public String getComando() {
        return comando;
    }

    //"radar" -> RADAR (sin importar mayúsculas); null si no existe
    public static TipoEstructura desdeTexto(String texto) {
        if (texto == null) return null;
        for (TipoEstructura t : values()) {
            if (t.comando.equalsIgnoreCase(texto.trim())) return t;
        }
        return null;
    }
}
