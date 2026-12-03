package com.mycompany.dron_attack.vista;

import com.mycompany.dron_attack.config.GameConfig;
import com.mycompany.dron_attack.red.models.VistaJugador;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Un mapa dibujado como cuadrícula: cada celda es un JLabel con color y su letra,
 * con los números de columna arriba y de fila a la izquierda.
 *
 * Es abstracto: cada subclase solo dice QUÉ mapa de la vista dibuja
 * (el propio o el enemigo). Todo lo demás es igual para los dos.
 *
 * @author dylnr
 */
public abstract class PanelMapa extends JPanel implements ObservadorEstado {
    private static final int TAMANO_CELDA = 30;
    private static final Font LETRA = new Font(Font.MONOSPACED, Font.BOLD, 14);
    private static final Color FONDO_NUMEROS = new Color(235, 235, 235);

    private JLabel[][] celdas = new JLabel[0][0];

    protected PanelMapa(String titulo, char inicial) {
        setBorder(BorderFactory.createTitledBorder(titulo));
        setFocusable(false);
        //antes de conectarse: el tamaño de la configuración, todo vacío u oculto
        int n = GameConfig.getInstance().getTamanoMapa();
        char[][] vacio = new char[n][n];
        for (char[] fila : vacio) {
            java.util.Arrays.fill(fila, inicial);
        }
        dibujar(vacio);
    }

    // lo que cambia entre subclases: qué mapa de la vista se dibuja
    protected abstract char[][] elegirMapa(VistaJugador vista);

    @Override
    public void actualizar(VistaJugador vista) {
        dibujar(elegirMapa(vista));
    }

    private void dibujar(char[][] mapa) {
        int n = mapa.length;
        if (celdas.length != n) {
            construir(n);   //solo la primera vez (o si el servidor usa otro tamaño)
        }
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                pintar(celdas[y][x], mapa[y][x]);
            }
        }
    }

    //arma la cuadrícula de (n+1) x (n+1): la fila y la columna extra son los números
    private void construir(int n) {
        removeAll();
        setLayout(new GridLayout(n + 1, n + 1, 1, 1));
        celdas = new JLabel[n][n];
        add(etiqueta(""));
        for (int x = 0; x < n; x++) {
            add(etiqueta(String.valueOf(x)));
        }
        for (int y = 0; y < n; y++) {
            add(etiqueta(String.valueOf(y)));
            for (int x = 0; x < n; x++) {
                JLabel celda = new JLabel("", SwingConstants.CENTER);
                celda.setOpaque(true);
                celda.setFont(LETRA);
                celda.setPreferredSize(new Dimension(TAMANO_CELDA, TAMANO_CELDA));
                celdas[y][x] = celda;
                add(celda);
            }
        }
        revalidate();
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setOpaque(true);
        l.setBackground(FONDO_NUMEROS);
        l.setPreferredSize(new Dimension(TAMANO_CELDA, TAMANO_CELDA));
        return l;
    }

    //color de fondo, color de letra y texto de cada símbolo
    private void pintar(JLabel celda, char simbolo) {
        Color fondo;
        Color letra = Color.WHITE;
        String texto = String.valueOf(simbolo);
        switch (simbolo) {
            case VistaJugador.OCULTA:
                fondo = new Color(90, 90, 90);
                letra = new Color(170, 170, 170);
                break;
            case VistaJugador.VACIA:
                fondo = new Color(222, 232, 240);
                texto = "";
                break;
            case VistaJugador.AGUA:
                fondo = new Color(74, 144, 217);
                texto = "~";
                break;
            case VistaJugador.DESTRUIDA:
                fondo = new Color(192, 57, 43);
                break;
            case 'C':
                fondo = new Color(230, 126, 34);
                break;
            case 'R':
                fondo = new Color(39, 174, 96);
                break;
            case 'T':
                fondo = new Color(142, 68, 173);
                break;
            case 'D':
                fondo = new Color(241, 196, 15);
                letra = Color.BLACK;
                break;
            default:
                fondo = Color.LIGHT_GRAY;
                letra = Color.BLACK;
        }
        celda.setBackground(fondo);
        celda.setForeground(letra);
        celda.setText(texto);
    }
}
