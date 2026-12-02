package com.mycompany.proyecto_analisis;

import java.util.ArrayList;

/**
 * Lógica de la generación de emergencias.
 * NUNCA toca la interfaz gráfica.
 *
 * Varios hilos usan este objeto a la vez (los HiloEmergencia agregan y
 * quitan; la ventana lee para dibujar), por eso los métodos que tocan
 * las listas o el contador llevan synchronized.
 */
public class MetodosEmergencias {

    // ===== Atributos =====
    private Grafo grafo;                    // la MISMA ciudad
    private Metodossedes metodosSedes;      // para sortear un vértice sin sede
    private int activaciones;               // cuántas veces se usó el botón (0 a 3)
    private int maximo = 3;                 // límite de activaciones por simulación
    private ArrayList<Emergencia> activas;  // emergencias en curso (para dibujarlas)
    private ArrayList<Unidad> unidades;     // vehículos en movimiento (para dibujarlos)

    // ===== Constructor =====
    public MetodosEmergencias(Grafo grafo, Metodossedes metodosSedes) {
        this.grafo = grafo;
        this.metodosSedes = metodosSedes;
        this.activaciones = 0;
        this.activas = new ArrayList<>();
        this.unidades = new ArrayList<>();
    }

    // ===== ¿Todavía se puede usar el botón? =====
    public synchronized boolean puedeGenerar() {
        return activaciones < maximo;
    }

    // ===== Tipo de emergencia al azar =====
    public String tipoAleatorio() {
        String[] tipos = {"Accidente", "Incendio", "Asalto"};
        return tipos[(int) (Math.random() * 3)];
    }

    // ===== Crea una emergencia nueva (null si ya se llegó al límite) =====
    public synchronized Emergencia generarEmergencia() {
        if (!puedeGenerar()) {
            return null;
        }

        int vertice = metodosSedes.verticeAleatorioSinSede();
        if (vertice == -1) {
            return null;   // no hay vértices libres (no pasa con 30 vértices y máximo 9 sedes)
        }

        activaciones++;   // el ID es el número de activación: 1, 2, 3
        String tipo = tipoAleatorio();
        String ubicacion = grafo.getVertice(vertice).getNombre();

        Emergencia nueva = new Emergencia(activaciones, tipo, ubicacion, "-", "-", "En curso");
        activas.add(nueva);
        return nueva;
    }

    // ===== Saca una emergencia del mapa (NO resta activaciones) =====
    public synchronized String quitarActiva(Emergencia emergencia) {
        if (!activas.contains(emergencia)) {
            return "No existe";
        }
        activas.remove(emergencia);
        return "Eliminada";
    }

    // ===== Unidades en movimiento =====
    public synchronized String agregarUnidad(Unidad unidad) {
        unidades.add(unidad);
        return "Insertado";
    }

    public synchronized String quitarUnidad(Unidad unidad) {
        if (!unidades.contains(unidad)) {
            return "No existe";
        }
        unidades.remove(unidad);
        return "Eliminada";
    }

    public synchronized int getCantidadUnidades() {
        return unidades.size();
    }

    public synchronized Unidad getUnidad(int posicion) {
        return unidades.get(posicion);
    }

    // ===== "Fotos" de las listas para dibujar =====
    // El panel recorre la COPIA: si un hilo agrega o quita algo
    // mientras se dibuja, la copia no cambia y no hay errores.
    public synchronized ArrayList<Emergencia> copiaActivas() {
        ArrayList<Emergencia> copia = new ArrayList<>();
        for (int i = 0; i < activas.size(); i++) {
            copia.add(activas.get(i));
        }
        return copia;
    }

    public synchronized ArrayList<Unidad> copiaUnidades() {
        ArrayList<Unidad> copia = new ArrayList<>();
        for (int i = 0; i < unidades.size(); i++) {
            copia.add(unidades.get(i));
        }
        return copia;
    }

    // ===== Getters =====
    public synchronized int getActivaciones() {
        return activaciones;
    }

    public int getMaximo() {
        return maximo;
    }

    public synchronized int getCantidadActivas() {
        return activas.size();
    }

    public synchronized Emergencia getActiva(int posicion) {
        return activas.get(posicion);
    }
}
