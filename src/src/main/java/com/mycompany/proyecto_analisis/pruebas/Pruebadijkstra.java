/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_analisis.pruebas;

import com.mycompany.proyecto_analisis.Grafo;

/**
 *
 * @author emers
 */
public class Pruebadijkstra {
    
    public static void main(String[] args) {
        Grafo grafo = new Grafo();
        grafo.construirCiudad();
 
        System.out.println("===== PRUEBAS FASE 2: DIJKSTRA =====");
        probar(grafo, "A1", "B1", 4);
        probar(grafo, "B1", "A1", 13);
        probar(grafo, "A1", "E6", 35);
        probar(grafo, "E6", "A1", 38);
        probar(grafo, "D2", "B5", 24);
        probar(grafo, "B5", "D2", 22);
        probar(grafo, "C3", "C3", 0);
 
        // ===== Caso SIN RUTA: grafo chiquito aparte =====
        // X ---5---> Y        Z (sin calles)
        System.out.println();
        System.out.println("===== CASO SIN RUTA =====");
        Grafo chiquito = new Grafo();
        chiquito.agregarVertice("X", 0, 0);
        chiquito.agregarVertice("Y", 0, 0);
        chiquito.agregarVertice("Z", 0, 0);
        chiquito.agregarCalle(0, 1, 5);
 
        probar(chiquito, "X", "Y", 5);
        probar(chiquito, "Y", "X", -1);
        probar(chiquito, "X", "Z", -1);
    }
 
    // Imprime una prueba y dice si salió bien o mal
    public static void probar(Grafo grafo, String nombreOrigen, String nombreDestino, int esperado) {
        int origen = grafo.buscarIndice(nombreOrigen);
        int destino = grafo.buscarIndice(nombreDestino);
        int obtenido = grafo.distanciaMinima(origen, destino);
 
        String resultado;
        if (obtenido == esperado) {
            resultado = "OK";
        } else {
            resultado = "FALLÓ (esperado " + esperado + ")";
        }
 
        System.out.println(nombreOrigen + " -> " + nombreDestino + ": "
                + grafo.caminoComoTexto(origen, destino) + "   [" + resultado + "]");
    }
}
