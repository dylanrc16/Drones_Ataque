package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import javax.swing.Icon;

/**
 * Los dibujos de cada celda del mapa: cuartel, radar, torre, depósito, sus
 * ruinas cuando están destruidos, el "no hay nada" de un disparo fallido y la
 * niebla de lo oculto.
 *
 * Se dibujan con Graphics2D (no son imágenes): así se ven nítidos al tamaño que
 * tenga la celda y no hay archivos que cargar.
 *
 * Todas las medidas son fracciones del lado de la celda (0.5 = la mitad), por
 * eso el mismo dibujo sirve para la celda grande del mapa y la chiquita de la leyenda.
 *
 * @author dylnr
 */
public final class Iconos {
    private static final Color GRIS_RUINA = new Color(150, 138, 132);
    private static final Color FUEGO = new Color(255, 140, 30);
    private static final Color FUEGO_CENTRO = new Color(255, 220, 80);
    private static final Color HUMO = new Color(200, 200, 200, 110);
    private static final Color NIEBLA = new Color(220, 225, 235, 150);

    private Iconos() {
    }

    /** Dibuja el fondo redondeado y el dibujo del símbolo en el cuadro (x, y, lado). */
    public static void dibujarCelda(Graphics2D g2, char simbolo, int x, int y, int lado) {
        int arco = Math.max(4, lado / 5);
        g2.setColor(Tema.colorCelda(simbolo));
        g2.fillRoundRect(x, y, lado, lado, arco, arco);
        dibujar(g2, simbolo, x, y, lado);
    }

    /** Dibuja solo el dibujo (sin el fondo) del símbolo en el cuadro (x, y, lado). */
    public static void dibujar(Graphics2D g2, char simbolo, int x, int y, int lado) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.translate(x, y);
        g.scale(lado, lado);   //desde aquí, el cuadro mide 1 x 1
        g.setStroke(new BasicStroke(0.07f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        if (VistaJugador.esDestruida(simbolo)) {
            ruina(g, Character.toUpperCase(simbolo));
        } else {
            switch (simbolo) {
                case 'C':
                case 'R':
                case 'T':
                case 'D':
                    estructura(g, simbolo, simbolo == 'D' ? Tema.FONDO : Color.WHITE, Tema.colorCelda(simbolo));
                    break;
                case VistaJugador.AGUA:
                    nada(g);
                    break;
                case VistaJugador.OCULTA:
                    niebla(g);
                    break;
                default:
                    break;   //vacía: no lleva dibujo
            }
        }
        g.dispose();
    }

    /** Un Icon de Swing con la celda dibujada (para la leyenda y las fichas del estado). */
    public static Icon icono(char simbolo, int lado) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                dibujarCelda(g2, simbolo, x, y, lado);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return lado;
            }

            @Override
            public int getIconHeight() {
                return lado;
            }
        };
    }

    // ===================== las estructuras =====================

    // tinta: el color del dibujo; fondo: el de la celda (para "recortar" puertas y detalles)
    private static void estructura(Graphics2D g, char letra, Color tinta, Color fondo) {
        switch (letra) {
            case 'C':
                cuartel(g, tinta, fondo);
                break;
            case 'R':
                radar(g, tinta);
                break;
            case 'T':
                torre(g, tinta);
                break;
            case 'D':
                deposito(g, tinta, fondo);
                break;
            default:
                break;
        }
    }

    // edificio con techo, puerta y una bandera
    private static void cuartel(Graphics2D g, Color tinta, Color fondo) {
        g.setColor(tinta);
        g.fill(new Rectangle2D.Double(0.24, 0.48, 0.52, 0.34));
        g.fill(triangulo(0.16, 0.50, 0.50, 0.30, 0.84, 0.50));
        g.draw(new Line2D.Double(0.50, 0.30, 0.50, 0.12));          //asta
        g.fill(triangulo(0.50, 0.11, 0.70, 0.16, 0.50, 0.22));       //bandera
        g.setColor(fondo);
        g.fill(new Rectangle2D.Double(0.43, 0.62, 0.14, 0.20));      //puerta
        g.fill(new Rectangle2D.Double(0.30, 0.55, 0.09, 0.08));      //ventanas
        g.fill(new Rectangle2D.Double(0.61, 0.55, 0.09, 0.08));
    }

    // antena parabólica con ondas
    private static void radar(Graphics2D g, Color tinta) {
        g.setColor(tinta);
        g.fill(new Arc2D.Double(0.12, 0.22, 0.56, 0.56, 225, 180, Arc2D.CHORD));   //el plato
        g.draw(new Line2D.Double(0.40, 0.50, 0.58, 0.32));                          //la antena
        g.fill(new Ellipse2D.Double(0.545, 0.285, 0.07, 0.07));
        g.draw(new Line2D.Double(0.40, 0.62, 0.40, 0.84));                          //el soporte
        g.draw(new Line2D.Double(0.24, 0.84, 0.56, 0.84));
        g.draw(new Arc2D.Double(0.48, 0.14, 0.26, 0.26, 0, 90, Arc2D.OPEN));       //ondas
        g.draw(new Arc2D.Double(0.42, 0.08, 0.40, 0.40, 0, 90, Arc2D.OPEN));
    }

    // torre de transmisión en forma de A, con señal arriba
    private static void torre(Graphics2D g, Color tinta) {
        g.setColor(tinta);
        double arriba = 0.30, abajo = 0.86, izq = 0.28, der = 0.72;
        g.draw(new Line2D.Double(izq, abajo, 0.50, arriba));
        g.draw(new Line2D.Double(der, abajo, 0.50, arriba));
        double[] alturas = {0.50, 0.68};
        double antX = -1, antY = 0;
        for (double h : alturas) {
            double t = (abajo - h) / (abajo - arriba);   //0 abajo, 1 arriba
            double xi = izq + (0.50 - izq) * t;
            double xd = der - (der - 0.50) * t;
            g.draw(new Line2D.Double(xi, h, xd, h));
            if (antX >= 0) {
                g.draw(new Line2D.Double(antX, antY, xd, h));   //una diagonal entre travesaños
            }
            antX = xi;
            antY = h;
        }
        g.fill(new Ellipse2D.Double(0.45, 0.22, 0.10, 0.10));
        g.draw(new Arc2D.Double(0.34, 0.11, 0.32, 0.32, 20, 50, Arc2D.OPEN));     //señal derecha
        g.draw(new Arc2D.Double(0.34, 0.11, 0.32, 0.32, 110, 50, Arc2D.OPEN));    //señal izquierda
        g.draw(new Arc2D.Double(0.24, 0.01, 0.52, 0.52, 25, 40, Arc2D.OPEN));
        g.draw(new Arc2D.Double(0.24, 0.01, 0.52, 0.52, 115, 40, Arc2D.OPEN));
    }

    // caja de municiones con tapa y una bomba al frente
    private static void deposito(Graphics2D g, Color tinta, Color fondo) {
        g.setColor(tinta);
        g.fill(new Rectangle2D.Double(0.18, 0.40, 0.64, 0.44));        //la caja
        g.fill(new Rectangle2D.Double(0.13, 0.30, 0.74, 0.12));        //la tapa
        g.setColor(fondo);
        g.fill(new Ellipse2D.Double(0.38, 0.50, 0.24, 0.24));          //la bomba
        g.setColor(tinta);
        g.fill(new Ellipse2D.Double(0.44, 0.56, 0.12, 0.12));
        g.setColor(fondo);
        g.setStroke(new BasicStroke(0.04f));
        g.draw(new Line2D.Double(0.18, 0.43, 0.82, 0.43));             //línea entre tapa y caja
    }

    // ===================== la ruina de cada estructura =====================

    // la misma estructura en gris, partida por una grieta, con fuego y humo
    private static void ruina(Graphics2D g, char letra) {
        Color fondo = Tema.colorCelda(VistaJugador.destruida(letra));
        //humo detrás del dibujo
        g.setColor(HUMO);
        g.fill(new Ellipse2D.Double(0.52, 0.06, 0.22, 0.20));
        g.fill(new Ellipse2D.Double(0.64, 0.14, 0.24, 0.22));

        estructura(g, letra, GRIS_RUINA, fondo);

        //la grieta: una línea en zigzag del color del fondo, que "parte" el dibujo
        GeneralPath grieta = new GeneralPath();
        grieta.moveTo(0.36, 0.10);
        grieta.lineTo(0.50, 0.38);
        grieta.lineTo(0.38, 0.54);
        grieta.lineTo(0.58, 0.72);
        grieta.lineTo(0.48, 0.94);
        g.setColor(fondo);
        g.setStroke(new BasicStroke(0.08f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER));
        g.draw(grieta);

        //fuego abajo a la derecha
        g.setColor(FUEGO);
        g.fill(llama(0.70, 0.90, 0.20, 0.34));
        g.setColor(FUEGO_CENTRO);
        g.fill(llama(0.70, 0.90, 0.10, 0.18));
    }

    // una llama: gota con la punta hacia arriba, con la base centrada en (cx, base)
    private static GeneralPath llama(double cx, double base, double ancho, double alto) {
        GeneralPath p = new GeneralPath();
        p.moveTo(cx, base - alto);
        p.curveTo(cx + ancho * 0.2, base - alto * 0.6, cx + ancho * 0.6, base - alto * 0.4, cx + ancho * 0.45, base - alto * 0.12);
        p.quadTo(cx, base + alto * 0.08, cx - ancho * 0.45, base - alto * 0.12);
        p.curveTo(cx - ancho * 0.6, base - alto * 0.4, cx - ancho * 0.2, base - alto * 0.6, cx, base - alto);
        p.closePath();
        return p;
    }

    // ===================== vacío y niebla =====================

    // el dron cayó y no había nada: un círculo tachado
    private static void nada(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(0.08f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(0.26, 0.26, 0.48, 0.48));
        g.draw(new Line2D.Double(0.33, 0.67, 0.67, 0.33));
    }

    // lo que no se ha visto: nubes de niebla y líneas onduladas
    private static void niebla(Graphics2D g) {
        g.setColor(NIEBLA);
        g.fill(new Ellipse2D.Double(0.16, 0.24, 0.36, 0.26));
        g.fill(new Ellipse2D.Double(0.36, 0.16, 0.40, 0.32));
        g.fill(new Ellipse2D.Double(0.22, 0.32, 0.58, 0.22));
        g.setStroke(new BasicStroke(0.06f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(onda(0.16, 0.66, 0.68));
        g.draw(onda(0.26, 0.80, 0.56));
    }

    // una línea ondulada horizontal que empieza en (x, y) y mide "largo"
    private static GeneralPath onda(double x, double y, double largo) {
        GeneralPath p = new GeneralPath();
        p.moveTo(x, y);
        int tramos = 3;
        double paso = largo / tramos;
        for (int i = 0; i < tramos; i++) {
            double x0 = x + i * paso;
            p.quadTo(x0 + paso / 4, y - 0.05, x0 + paso / 2, y);
            p.quadTo(x0 + paso * 3 / 4, y + 0.05, x0 + paso, y);
        }
        return p;
    }

    private static GeneralPath triangulo(double x1, double y1, double x2, double y2, double x3, double y3) {
        GeneralPath p = new GeneralPath();
        p.moveTo(x1, y1);
        p.lineTo(x2, y2);
        p.lineTo(x3, y3);
        p.closePath();
        return p;
    }
}
