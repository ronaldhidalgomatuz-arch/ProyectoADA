package com.mycompany.proyecto_analisis;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import javax.swing.JPanel;

/**
 * Panel donde se dibuja la ciudad.
 * SOLO dibuja: no calcula rutas ni modifica el grafo ni las sedes.
 */
public class PanelMapa extends JPanel {

    // ===== Datos que se dibujan (los pasa el MainFrame) =====
    private Grafo grafo;
    private Metodossedes metodosSedes;
    private MetodosEmergencias metodosEmergencias;

    // ===== Medidas =====
    private int radio = 16;   // radio del círculo de cada vértice

    // ===== Colores =====
    private Color colorUnaVia = new Color(110, 110, 110);     // gris
    private Color colorDobleVia = new Color(0, 128, 96);      // verde oscuro
    private Color colorHospital = new Color(210, 40, 40);     // rojo
    private Color colorBomberos = new Color(240, 140, 0);     // naranja
    private Color colorPolicia = new Color(40, 90, 200);      // azul

    // ===== Constructor =====
    public PanelMapa() {
        setBackground(Color.WHITE);
    }

    // ===== Recibe los datos que va a dibujar =====
    public void setDatos(Grafo grafo, Metodossedes metodosSedes, MetodosEmergencias metodosEmergencias) {
        this.grafo = grafo;
        this.metodosSedes = metodosSedes;
        this.metodosEmergencias = metodosEmergencias;
        repaint();   // pide que se vuelva a dibujar
    }

    // ===== Java llama a este método solo, cada vez que hay que redibujar =====
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);   // limpia el fondo

        // En el diseñador de NetBeans todavía no hay datos
        if (grafo == null || metodosSedes == null || metodosEmergencias == null) {
            g.setColor(Color.BLACK);
            g.drawString("Aquí se dibuja el mapa al ejecutar", 20, 20);
            return;
        }

        // El orden importa: lo último queda encima
        dibujarCalles(g);
        dibujarRutas(g);
        dibujarPesos(g);   // después de las rutas, para que no queden tapados
        dibujarSedes(g);
        dibujarVertices(g);
        dibujarEmergencias(g);
        dibujarUnidades(g);
        dibujarLeyenda(g);
    }

    // =====================================================================
    // ============================ CALLES =================================
    // =====================================================================

    private void dibujarCalles(Graphics g) {
        for (int i = 0; i < grafo.getCantidad(); i++) {
            for (int j = 0; j < grafo.getCantidad(); j++) {
                if (grafo.hayCalle(i, j)) {
                    boolean doble = grafo.hayCalle(j, i);
                    // Una calle doble se dibuja una sola vez (cuando i < j)
                    if (!doble || i < j) {
                        dibujarCalle(g, i, j, doble);
                    }
                }
            }
        }
    }

    private void dibujarCalle(Graphics g, int origen, int destino, boolean doble) {
        int x1 = grafo.getVertice(origen).getX();
        int y1 = grafo.getVertice(origen).getY();
        int x2 = grafo.getVertice(destino).getX();
        int y2 = grafo.getVertice(destino).getY();

        // Dirección: 1, -1 o 0 en cada eje (las calles son rectas)
        int dx = direccion(x1, x2);
        int dy = direccion(y1, y2);

        // Recortar la línea para que no se meta en los círculos
        int inicioX = x1 + dx * radio;
        int inicioY = y1 + dy * radio;
        int finX = x2 - dx * radio;
        int finY = y2 - dy * radio;

        // Línea (dos líneas pegadas para que se vea más gruesa)
        if (doble) {
            g.setColor(colorDobleVia);
        } else {
            g.setColor(colorUnaVia);
        }
        g.drawLine(inicioX, inicioY, finX, finY);
        g.drawLine(inicioX + dy, inicioY + dx, finX + dy, finY + dx);

        // Flechas
        dibujarFlecha(g, finX, finY, dx, dy);
        if (doble) {
            dibujarFlecha(g, inicioX, inicioY, -dx, -dy);
        }
    }

    // Peso de cada calle en su mitad, con fondo blanco para que se lea
    private void dibujarPesos(Graphics g) {
        for (int i = 0; i < grafo.getCantidad(); i++) {
            for (int j = 0; j < grafo.getCantidad(); j++) {
                if (grafo.hayCalle(i, j) && (!grafo.hayCalle(j, i) || i < j)) {
                    int medioX = (grafo.getVertice(i).getX() + grafo.getVertice(j).getX()) / 2;
                    int medioY = (grafo.getVertice(i).getY() + grafo.getVertice(j).getY()) / 2;
                    g.setColor(Color.WHITE);
                    g.fillRect(medioX - 7, medioY - 8, 14, 15);
                    g.setColor(Color.BLACK);
                    g.drawString(String.valueOf(grafo.getPeso(i, j)), medioX - 3, medioY + 4);
                }
            }
        }
    }

    // Devuelve 1 si b está después de a, -1 si está antes, 0 si es igual
    private int direccion(int a, int b) {
        if (b > a) {
            return 1;
        } else if (b < a) {
            return -1;
        } else {
            return 0;
        }
    }

    // Triángulo con la punta en (puntaX, puntaY) apuntando hacia (dx, dy)
    private void dibujarFlecha(Graphics g, int puntaX, int puntaY, int dx, int dy) {
        int baseX = puntaX - dx * 10;   // la base queda 10 px atrás de la punta
        int baseY = puntaY - dy * 10;

        int[] puntosX = {puntaX, baseX + dy * 5, baseX - dy * 5};
        int[] puntosY = {puntaY, baseY + dx * 5, baseY - dx * 5};
        g.fillPolygon(puntosX, puntosY, 3);
    }

    // =====================================================================
    // ============================ SEDES ==================================
    // =====================================================================

    private void dibujarSedes(Graphics g) {
        for (int i = 0; i < metodosSedes.getCantidadSedes(); i++) {
            Sede sede = metodosSedes.getSede(i);
            Vertice v = grafo.getVertice(sede.getVertice());
            int x = v.getX();
            int y = v.getY();

            g.setColor(colorDeTipo(sede.getTipo()));
            // Cuadro de color detrás del vértice
            g.fillRect(x - radio - 5, y - radio - 5, 2 * (radio + 5), 2 * (radio + 5));
            // Etiqueta con la letra, arriba a la derecha
            g.fillRect(x + radio - 2, y - radio - 19, 16, 16);
            g.setColor(Color.WHITE);
            g.drawString(letraDeTipo(sede.getTipo()), x + radio + 2, y - radio - 6);
        }
    }

    public Color colorDeTipo(String tipo) {
        if (tipo.equals("Hospital")) {
            return colorHospital;
        } else if (tipo.equals("Bomberos")) {
            return colorBomberos;
        } else {
            return colorPolicia;
        }
    }

    private String letraDeTipo(String tipo) {
        if (tipo.equals("Hospital")) {
            return "H";
        } else if (tipo.equals("Bomberos")) {
            return "B";
        } else {
            return "P";
        }
    }

    // =====================================================================
    // =========================== VÉRTICES ================================
    // =====================================================================

    private void dibujarVertices(Graphics g) {
        for (int i = 0; i < grafo.getCantidad(); i++) {
            Vertice v = grafo.getVertice(i);
            int x = v.getX();
            int y = v.getY();

            g.setColor(Color.WHITE);
            g.fillOval(x - radio, y - radio, 2 * radio, 2 * radio);
            g.setColor(Color.BLACK);
            g.drawOval(x - radio, y - radio, 2 * radio, 2 * radio);
            g.drawString(v.getNombre(), x - 7, y + 5);
        }
    }

    // =====================================================================
    // ========================= EMERGENCIAS ===============================
    // =====================================================================

    private void dibujarEmergencias(Graphics g) {
        ArrayList<Emergencia> activas = metodosEmergencias.copiaActivas();   // "foto" segura
        for (int i = 0; i < activas.size(); i++) {
            Emergencia e = activas.get(i);

            // Cuando la unidad ya va de regreso, la emergencia ya fue atendida:
            // el triángulo deja de dibujarse
            if (!e.getEstado().equals("Regresando")) {
                Vertice v = grafo.getVertice(grafo.buscarIndice(e.getUbicacion()));

                // Cada ID va en una esquina distinta, así no se enciman
                // si dos emergencias caen en el mismo vértice
                int centroX;
                int centroY;
                if (e.getId() == 1) {
                    centroX = v.getX() - 24;   // abajo a la izquierda
                    centroY = v.getY() + 24;
                } else if (e.getId() == 2) {
                    centroX = v.getX() + 24;   // abajo a la derecha
                    centroY = v.getY() + 24;
                } else {
                    centroX = v.getX() - 24;   // arriba a la izquierda
                    centroY = v.getY() - 24;
                }

                dibujarTriangulo(g, centroX, centroY, colorDeEmergencia(e.getTipo()));
                g.setColor(Color.WHITE);
                g.drawString(String.valueOf(e.getId()), centroX - 3, centroY + 7);
            }
        }
    }

    // Triángulo de alerta con centro en (centroX, centroY)
    private void dibujarTriangulo(Graphics g, int centroX, int centroY, Color color) {
        int[] puntosX = {centroX, centroX - 11, centroX + 11};
        int[] puntosY = {centroY - 11, centroY + 9, centroY + 9};
        g.setColor(color);
        g.fillPolygon(puntosX, puntosY, 3);
        g.setColor(Color.BLACK);
        g.drawPolygon(puntosX, puntosY, 3);
    }

    // Cada emergencia usa el color del servicio que la atiende
    public Color colorDeEmergencia(String tipoEmergencia) {
        if (tipoEmergencia.equals("Accidente")) {
            return colorHospital;
        } else if (tipoEmergencia.equals("Incendio")) {
            return colorBomberos;
        } else {
            return colorPolicia;
        }
    }

    // =====================================================================
    // ====================== RUTAS Y UNIDADES =============================
    // =====================================================================

    // Resalta el camino que está siguiendo cada unidad
    private void dibujarRutas(Graphics g) {
        ArrayList<Unidad> unidades = metodosEmergencias.copiaUnidades();   // "foto" segura
        for (int i = 0; i < unidades.size(); i++) {
            Unidad u = unidades.get(i);
            ArrayList<Integer> ruta = u.getRuta();
            g.setColor(colorDeTipo(u.getTipoSede()));

            for (int k = 0; k < ruta.size() - 1; k++) {
                Vertice a = grafo.getVertice(ruta.get(k));
                Vertice b = grafo.getVertice(ruta.get(k + 1));
                // Cinco líneas pegadas = línea gruesa
                for (int grosor = -2; grosor <= 2; grosor++) {
                    if (a.getX() == b.getX()) {
                        g.drawLine(a.getX() + grosor, a.getY(), b.getX() + grosor, b.getY());
                    } else {
                        g.drawLine(a.getX(), a.getY() + grosor, b.getX(), b.getY() + grosor);
                    }
                }
            }
        }
    }

    // Dibuja cada vehículo: círculo del color del servicio con su letra
    private void dibujarUnidades(Graphics g) {
        ArrayList<Unidad> unidades = metodosEmergencias.copiaUnidades();   // "foto" segura
        for (int i = 0; i < unidades.size(); i++) {
            Unidad u = unidades.get(i);
            int r = 11;

            // Se corre unos píxeles según su ID (1 -> -5, 2 -> 0, 3 -> +5)
            // para que dos unidades en la misma calle no queden encimadas
            int desplazamiento = (u.getId() - 2) * 5;
            int x = u.getX() + desplazamiento;
            int y = u.getY() + desplazamiento;

            g.setColor(colorDeTipo(u.getTipoSede()));
            g.fillOval(x - r, y - r, 2 * r, 2 * r);
            g.setColor(Color.BLACK);
            g.drawOval(x - r, y - r, 2 * r, 2 * r);
            g.setColor(Color.WHITE);
            g.drawString(letraDeVehiculo(u.getTipoSede()), x - 4, y + 5);
        }
    }

    // A = ambulancia, C = camión de bomberos, P = patrulla
    private String letraDeVehiculo(String tipoSede) {
        if (tipoSede.equals("Hospital")) {
            return "A";
        } else if (tipoSede.equals("Bomberos")) {
            return "C";
        } else {
            return "P";
        }
    }

    // =====================================================================
    // =========================== LEYENDA =================================
    // =====================================================================

    private void dibujarLeyenda(Graphics g) {
        int y = 605;

        dibujarCuadroLeyenda(g, 10, y, colorHospital, "Hospital");
        dibujarCuadroLeyenda(g, 88, y, colorBomberos, "Bomberos");
        dibujarCuadroLeyenda(g, 172, y, colorPolicia, "Policía");

        g.setColor(colorUnaVia);
        g.drawLine(245, y + 6, 270, y + 6);
        dibujarFlecha(g, 270, y + 6, 1, 0);
        g.setColor(Color.BLACK);
        g.drawString("Una vía", 276, y + 11);

        g.setColor(colorDobleVia);
        g.drawLine(333, y + 6, 358, y + 6);
        dibujarFlecha(g, 358, y + 6, 1, 0);
        dibujarFlecha(g, 333, y + 6, -1, 0);
        g.setColor(Color.BLACK);
        g.drawString("Doble vía", 364, y + 11);

        dibujarTriangulo(g, 440, y + 7, Color.LIGHT_GRAY);
        g.setColor(Color.BLACK);
        g.drawString("Emergencia", 456, y + 11);
    }

    private void dibujarCuadroLeyenda(Graphics g, int x, int y, Color color, String texto) {
        g.setColor(color);
        g.fillRect(x, y, 13, 13);
        g.setColor(Color.BLACK);
        g.drawString(texto, x + 18, y + 11);
    }
}
