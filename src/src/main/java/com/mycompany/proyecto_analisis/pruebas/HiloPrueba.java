package com.mycompany.proyecto_analisis.pruebas;

import com.mycompany.proyecto_analisis.Emergencia;
import com.mycompany.proyecto_analisis.Historial;
import com.mycompany.proyecto_analisis.MetodosEmergencias;
import com.mycompany.proyecto_analisis.Unidad;

import java.util.ArrayList;

/**
 * Hilo SOLO PARA PRUEBAS de concurrencia.
 * Según el modo, hace muchas veces la misma operación para forzar choques.
 */
public class HiloPrueba extends Thread {

    private String modo;                          // qué hace este hilo
    private int repeticiones;                     // cuántas veces
    private int idBase;                           // para que los IDs no se repitan
    private Historial historial;
    private MetodosEmergencias metodosEmergencias;
    private boolean huboError;                    // true si saltó alguna excepción

    public HiloPrueba(String modo, int repeticiones, int idBase,
            Historial historial, MetodosEmergencias metodosEmergencias) {
        this.modo = modo;
        this.repeticiones = repeticiones;
        this.idBase = idBase;
        this.historial = historial;
        this.metodosEmergencias = metodosEmergencias;
        this.huboError = false;
    }

    public void run() {
        try {
            for (int i = 0; i < repeticiones; i++) {

                if (modo.equals("insertarHistorial")) {
                    historial.insertar(new Emergencia(idBase + i, "Accidente", "A1", "-", "-", "Atendida"));

                } else if (modo.equals("leerHistorial")) {
                    historial.contar();
                    Emergencia e = historial.getPrimera();
                    for (int k = 0; k < 5; k++) {
                        e = historial.siguiente(e);
                        historial.posicion(e);
                    }

                } else if (modo.equals("moverUnidades")) {
                    Unidad u = new Unidad(idBase + i, "Hospital", 0, 0, new ArrayList<>());
                    metodosEmergencias.agregarUnidad(u);
                    metodosEmergencias.quitarUnidad(u);

                } else if (modo.equals("leerUnidades")) {
                    ArrayList<Unidad> copia = metodosEmergencias.copiaUnidades();
                    for (int k = 0; k < copia.size(); k++) {
                        copia.get(k).getX();
                    }
                }
            }
        } catch (Exception e) {
            huboError = true;
        }
    }

    public boolean isHuboError() {
        return huboError;
    }
}
