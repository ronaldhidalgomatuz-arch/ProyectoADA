package com.mycompany.proyecto_analisis;

import java.util.ArrayList;

/**
 * Hilo que atiende UNA emergencia de principio a fin:
 * elige la sede, va, atiende, regresa y la guarda en el historial.
 *
 * Regla de seguridad con Swing: este hilo NUNCA toca labels ni botones.
 * Solo cambia datos (posición de la unidad, estado) y llama a repaint(),
 * que Swing permite llamar desde cualquier hilo.
 */
public class HiloEmergencia extends Thread {

    // ===== Datos (los MISMOS objetos del MainFrame) =====
    private Emergencia emergencia;
    private Grafo grafo;
    private Metodossedes metodosSedes;
    private MetodosEmergencias metodosEmergencias;
    private Historial historial;
    private PanelMapa panelMapa;       // solo para repaint()
    private PanelEstado panelEstado;   // solo para repaint()

    // ===== Velocidad =====
    private int pausa = 30;             // milisegundos entre cada paso de la animación
    private int pasosPorPeso = 5;       // una calle de peso 4 se recorre en 20 pasos
    private int tiempoAtencion = 1500;  // milisegundos atendiendo la emergencia

    // ===== Recorridos hechos (para pruebas y revisión) =====
    private String recorridoIda = "";
    private String recorridoRegreso = "";

    // ===== Constructor =====
    public HiloEmergencia(Emergencia emergencia, Grafo grafo, Metodossedes metodosSedes,
            MetodosEmergencias metodosEmergencias, Historial historial,
            PanelMapa panelMapa, PanelEstado panelEstado) {
        this.emergencia = emergencia;
        this.grafo = grafo;
        this.metodosSedes = metodosSedes;
        this.metodosEmergencias = metodosEmergencias;
        this.historial = historial;
        this.panelMapa = panelMapa;
        this.panelEstado = panelEstado;
    }

    // ===== LO QUE HACE EL HILO (Java lo llama al hacer start()) =====
    public void run() {
        int verticeEmergencia = grafo.buscarIndice(emergencia.getUbicacion());
        String tipoSede = metodosSedes.tipoSedeSegunEmergencia(emergencia.getTipo());

        // ---------- 1. IDA ----------
        int posIda = metodosSedes.buscarSedeIda(tipoSede, verticeEmergencia);

        if (posIda == -1) {
            emergencia.setEstado("Sin ruta de ida");
        } else {
            Sede salida = metodosSedes.getSede(posIda);
            emergencia.setSedeSalida(describirSede(salida));

            ArrayList<Integer> caminoIda = grafo.obtenerCamino(salida.getVertice(), verticeEmergencia);
            Vertice inicio = grafo.getVertice(salida.getVertice());
            Unidad unidad = new Unidad(emergencia.getId(), tipoSede, inicio.getX(), inicio.getY(), caminoIda);
            metodosEmergencias.agregarUnidad(unidad);

            emergencia.setEstado("En camino");
            recorridoIda = mover(unidad, caminoIda);

            // ---------- 2. ATENDER ----------
            emergencia.setEstado("Atendiendo");
            unidad.setRuta(new ArrayList<>());   // ya no sigue ninguna ruta
            actualizarPantalla();
            esperar(tiempoAtencion);

            // ---------- 3. REGRESO (se recalcula desde la emergencia) ----------
            int posRegreso = metodosSedes.buscarSedeRegreso(tipoSede, verticeEmergencia);

            if (posRegreso == -1) {
                emergencia.setEstado("Sin ruta de regreso");
            } else {
                Sede regreso = metodosSedes.getSede(posRegreso);
                emergencia.setSedeRegreso(describirSede(regreso));

                ArrayList<Integer> caminoRegreso = grafo.obtenerCamino(verticeEmergencia, regreso.getVertice());
                unidad.setRuta(caminoRegreso);

                emergencia.setEstado("Regresando");
                recorridoRegreso = mover(unidad, caminoRegreso);
                emergencia.setEstado("Atendida");
            }

            metodosEmergencias.quitarUnidad(unidad);
        }

        // ---------- 4. TERMINAR ----------
        metodosEmergencias.quitarActiva(emergencia);
        historial.insertar(emergencia);
        actualizarPantalla();
    }

    // ===== Mueve la unidad por el camino, tramo por tramo =====
    // Devuelve el recorrido hecho: "B1 -> B2 -> A2"
    private String mover(Unidad unidad, ArrayList<Integer> camino) {
        String recorrido = grafo.getVertice(camino.get(0)).getNombre();

        for (int i = 0; i < camino.size() - 1; i++) {
            int origen = camino.get(i);
            int destino = camino.get(i + 1);
            Vertice a = grafo.getVertice(origen);
            Vertice b = grafo.getVertice(destino);

            // Más peso = más pasos = tarda más
            int pasos = grafo.getPeso(origen, destino) * pasosPorPeso;

            for (int paso = 1; paso <= pasos; paso++) {
                // Regla de tres: qué tan avanzado va en el tramo
                unidad.setX(a.getX() + (b.getX() - a.getX()) * paso / pasos);
                unidad.setY(a.getY() + (b.getY() - a.getY()) * paso / pasos);
                actualizarPantalla();
                esperar(pausa);
            }
            recorrido += " -> " + b.getNombre();
        }
        return recorrido;
    }

    // ===== "Hospital 1 (A2)" =====
    private String describirSede(Sede sede) {
        return sede.getNombre() + " (" + grafo.getVertice(sede.getVertice()).getNombre() + ")";
    }

    // ===== Pide redibujar (seguro desde cualquier hilo) =====
    private void actualizarPantalla() {
        if (panelMapa != null) {
            panelMapa.repaint();
        }
        if (panelEstado != null) {
            panelEstado.repaint();
        }
    }

    // ===== Pausa ESTE hilo (no la ventana) =====
    private void esperar(int milisegundos) {
        if (milisegundos > 0) {
            try {
                Thread.sleep(milisegundos);
            } catch (InterruptedException e) {
                // Si alguien interrumpe el hilo, simplemente sigue
            }
        }
    }

    // ===== Para las pruebas (0 = sin animación) =====
    public void setPausa(int pausa) {
        this.pausa = pausa;
    }

    public void setTiempoAtencion(int tiempoAtencion) {
        this.tiempoAtencion = tiempoAtencion;
    }

    public String getRecorridoIda() {
        return recorridoIda;
    }

    public String getRecorridoRegreso() {
        return recorridoRegreso;
    }
}
