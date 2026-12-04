package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.config.GameConfig;
import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Un mapa dibujado como cuadrícula con Graphics2D, con los números de columna
 * arriba y de fila a la izquierda. Las celdas crecen o se achican con la ventana.
 *
 * Las celdas que acaban de recibir un dron (pasaron a X o a agua) se resaltan
 * con un borde amarillo por unos segundos, para ver dónde cayó.
 *
 * Es abstracto: cada subclase solo dice QUÉ mapa de la vista dibuja
 * (el propio o el enemigo). Todo lo demás es igual para los dos.
 *
 * @author dylnr
 */
public abstract class PanelMapa extends JPanel implements ObservadorEstado {
    private static final int SEPARACION = 3;          //espacio entre celdas, en píxeles
    private static final int MS_RESALTADO = 2500;     //cuánto dura el borde amarillo

    private char[][] mapa;
    private boolean[][] resaltadas = new boolean[0][0];
    private final Lienzo lienzo = new Lienzo();
    //un solo disparo: cuando se acaba el tiempo, se quitan los resaltados
    private final Timer quitarResaltado = new Timer(MS_RESALTADO, e -> limpiarResaltado());

    protected PanelMapa(String titulo, char inicial) {
        super(new BorderLayout());
        Tema.aplicar(this);
        setBorder(Tema.borde(titulo));
        setFocusable(false);
        quitarResaltado.setRepeats(false);
        //antes de conectarse: el tamaño de la configuración, todo vacío u oculto
        int n = GameConfig.getInstance().getTamanoMapa();
        mapa = new char[n][n];
        for (char[] fila : mapa) {
            java.util.Arrays.fill(fila, inicial);
        }
        add(lienzo, BorderLayout.CENTER);
    }

    // lo que cambia entre subclases: qué mapa de la vista se dibuja
    protected abstract char[][] elegirMapa(VistaJugador vista);

    @Override
    public void actualizar(VistaJugador vista) {
        char[][] nuevo = elegirMapa(vista);
        marcarCambios(mapa, nuevo);
        mapa = nuevo;
        lienzo.repaint();
    }

    //compara el mapa anterior con el nuevo: lo que pasó a X o a agua acaba de recibir un dron
    private void marcarCambios(char[][] viejo, char[][] nuevo) {
        int n = nuevo.length;
        if (viejo == null || viejo.length != n) {
            resaltadas = new boolean[n][n];
            return;   //primera vista: no hay con qué comparar
        }
        if (resaltadas.length != n) {
            resaltadas = new boolean[n][n];
        }
        boolean hubo = false;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                char c = nuevo[y][x];
                boolean impacto = c == VistaJugador.DESTRUIDA || c == VistaJugador.AGUA;
                if (impacto && viejo[y][x] != c) {
                    resaltadas[y][x] = true;
                    hubo = true;
                }
            }
        }
        if (hubo) {
            quitarResaltado.restart();
        }
    }

    private void limpiarResaltado() {
        resaltadas = new boolean[mapa.length][mapa.length];
        lienzo.repaint();
    }

    /** El componente donde se dibuja la cuadrícula. */
    private class Lienzo extends JComponent {

        Lienzo() {
            setPreferredSize(new Dimension(380, 380));
            setMinimumSize(new Dimension(240, 240));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int n = mapa.length;
            //n celdas + 1 fila/columna para los números; cuadradas y centradas
            int celda = Math.min(getWidth(), getHeight()) / (n + 1);
            int origenX = (getWidth() - celda * (n + 1)) / 2;
            int origenY = (getHeight() - celda * (n + 1)) / 2;

            Font numeros = Tema.PEQUENA.deriveFont(Math.max(10f, celda * 0.38f));
            Font letras = Tema.NEGRITA.deriveFont(Math.max(11f, celda * 0.5f));

            //números de columna y de fila
            g2.setFont(numeros);
            g2.setColor(Tema.TEXTO_SUAVE);
            for (int i = 0; i < n; i++) {
                centrar(g2, String.valueOf(i), origenX + (i + 1) * celda, origenY, celda);
                centrar(g2, String.valueOf(i), origenX, origenY + (i + 1) * celda, celda);
            }

            //las celdas
            g2.setFont(letras);
            for (int y = 0; y < n; y++) {
                for (int x = 0; x < n; x++) {
                    int px = origenX + (x + 1) * celda;
                    int py = origenY + (y + 1) * celda;
                    boolean resaltada = y < resaltadas.length && resaltadas[y][x];
                    dibujarCelda(g2, mapa[y][x], px, py, celda, resaltada);
                }
            }
            g2.dispose();
        }

        private void dibujarCelda(Graphics2D g2, char simbolo, int px, int py, int celda, boolean resaltada) {
            int lado = celda - SEPARACION;
            int arco = Math.max(4, celda / 5);
            g2.setColor(Tema.colorCelda(simbolo));
            g2.fillRoundRect(px, py, lado, lado, arco, arco);

            int m = lado / 4;   //margen interior para los dibujos
            switch (simbolo) {
                case VistaJugador.VACIA:
                    break;
                case VistaJugador.OCULTA:
                    g2.setColor(Tema.TEXTO_SUAVE);
                    centrar(g2, "?", px, py, lado);
                    break;
                case VistaJugador.AGUA:
                    //un círculo: "o" = el dron cayó y no había nada
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(Math.max(2f, lado / 12f)));
                    g2.drawOval(px + m, py + m, lado - 2 * m, lado - 2 * m);
                    break;
                case VistaJugador.DESTRUIDA:
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(Math.max(2f, lado / 9f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(px + m, py + m, px + lado - m, py + lado - m);
                    g2.drawLine(px + lado - m, py + m, px + m, py + lado - m);
                    break;
                default:
                    //estructura activa: su letra (el depósito es amarillo, va con letra oscura)
                    g2.setColor(simbolo == 'D' ? Tema.FONDO : Color.WHITE);
                    centrar(g2, String.valueOf(simbolo), px, py, lado);
            }

            if (resaltada) {
                g2.setColor(Tema.AMARILLO);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(px + 1, py + 1, lado - 2, lado - 2, arco, arco);
            }
        }

        //escribe el texto centrado en el cuadro (x, y, lado, lado)
        private void centrar(Graphics2D g2, String texto, int x, int y, int lado) {
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (lado - fm.stringWidth(texto)) / 2;
            int ty = y + (lado - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(texto, tx, ty);
        }
    }
}
