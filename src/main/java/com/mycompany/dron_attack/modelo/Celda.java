package com.mycompany.dron_attack.modelo;

/**
 * Una casilla de la base.
 * - tipo: la estructura que hay (null = vacía)
 * - impactada: ya le cayó un dron
 * - destruida: había una estructura y la impactaron (cae de un solo golpe, supuesto)
 *
 * @author dylnr
 */
public class Celda {
    private TipoEstructura tipo;
    private boolean impactada;
    private boolean destruida;

    public TipoEstructura getTipo() {
        return tipo;
    }

    public boolean estaVacia() {
        return tipo == null;
    }

    public boolean isImpactada() {
        return impactada;
    }

    public boolean isDestruida() {
        return destruida;
    }

    //hay una estructura que todavía funciona
    public boolean tieneEstructuraActiva() {
        return tipo != null && !destruida;
    }

    void setTipo(TipoEstructura tipo) {
        this.tipo = tipo;
    }

    //lo llama Mapa.recibirImpacto
    void impactar() {
        impactada = true;
        if (tipo != null) destruida = true;
    }
}
