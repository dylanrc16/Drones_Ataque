package com.mycompany.dron_attack.drones;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Relaciona el texto del comando ("bomb", "sniper"...) con su creador.
 * No hay switch: para agregar un dron nuevo se crea su clase, su creador y
 * se agrega UNA línea aquí. Eso es lo que lo hace Factory Method y no Simple Factory.
 *
 * @author dylnr
 */
public class RegistroDrones {
    //LinkedHashMap: guarda el orden en que se agregan (para mostrarlos en help)
    private static final Map<String, CreadorDrone> CREADORES = new LinkedHashMap<>();

    static {
        CREADORES.put("bomb", new CreadorBomb());
        CREADORES.put("explosive", new CreadorExplosive());
        CREADORES.put("sniper", new CreadorSniper());
        CREADORES.put("multishot", new CreadorMultiShot());
    }

    private RegistroDrones() {
        //solo métodos static
    }

    //el creador de ese tipo (sin importar mayúsculas); null si no existe
    public static CreadorDrone get(String tipo) {
        if (tipo == null) return null;
        return CREADORES.get(tipo.trim().toLowerCase());
    }

    //"bomb", "explosive", ... (para help y mensajes de error)
    public static Set<String> tipos() {
        return Collections.unmodifiableSet(CREADORES.keySet());
    }

    //el costo del dron más barato: si la energía no alcanza ni para ese, solo queda scan o pass
    public static int costoMinimo() {
        int minimo = Integer.MAX_VALUE;
        for (CreadorDrone creador : CREADORES.values()) {
            minimo = Math.min(minimo, creador.crearDrone().getCosto());
        }
        return minimo;
    }
}
