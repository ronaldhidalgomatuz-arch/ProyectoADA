package com.mycompany.proyecto_analisis;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import javax.swing.JPanel;

/**
 * Muestra en vivo el estado de las emergencias en curso.
 * Se DIBUJA (no usa labels), así los hilos solo necesitan llamar a repaint().
 */
public class PanelEstado extends JPanel {

    // ===== Datos que se muestran =====
    private MetodosEmergencias metodosEmergencias;
    private Historial historial;

    // ===== Colores (los mismos del mapa) =====
    private Color colorHospital = new Color(210, 40, 40);
    private Color colorBomberos = new Color(240, 140, 0);
    private Color colorPolicia = new Color(40, 90, 200);

    // ===== Constructor =====
    public PanelEstado() {
        setBackground(Color.WHITE);
    }

    public void setDatos(MetodosEmergencias metodosEmergencias, Historial historial) {
        this.metodosEmergencias = metodosEmergencias;
        this.historial = historial;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.GRAY);
        g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);

        if (metodosEmergencias == null || historial == null) {
            g.setColor(Color.BLACK);
            g.drawString("Estado de las emergencias", 8, 18);
            return;
        }

        g.setColor(Color.BLACK);
        g.drawString("En curso:", 8, 18);

        ArrayList<Emergencia> activas = metodosEmergencias.copiaActivas();   // "foto" segura
        int y = 38;
        if (activas.size() == 0) {
            g.setColor(Color.GRAY);
            g.drawString("Ninguna", 8, y);
        }
        for (int i = 0; i < activas.size(); i++) {
            Emergencia e = activas.get(i);

            g.setColor(colorDeEmergencia(e.getTipo()));
            g.fillRect(8, y - 10, 10, 10);
            g.setColor(Color.BLACK);
            g.drawString(e.getId() + ". " + e.getTipo() + " en " + e.getUbicacion()
                    + ": " + e.getEstado(), 24, y);
            y += 18;
        }

        g.setColor(Color.BLACK);
        g.drawString("Historial: " + historial.contar() + " registro(s)", 8, getHeight() - 8);
    }

    private Color colorDeEmergencia(String tipoEmergencia) {
        if (tipoEmergencia.equals("Accidente")) {
            return colorHospital;
        } else if (tipoEmergencia.equals("Incendio")) {
            return colorBomberos;
        } else {
            return colorPolicia;
        }
    }
}
