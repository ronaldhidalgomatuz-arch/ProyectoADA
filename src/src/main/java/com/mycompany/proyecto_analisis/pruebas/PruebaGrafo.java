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
public class PruebaGrafo {

    public static void main(String[] args) {
        Grafo grafo = new Grafo();
        grafo.construirCiudad();

        int a1 = grafo.buscarIndice("A1");
        int b1 = grafo.buscarIndice("B1");
        int a2 = grafo.buscarIndice("A2");
        int a4 = grafo.buscarIndice("A4");
        int b4 = grafo.buscarIndice("B4");
        int c2 = grafo.buscarIndice("C2");

        System.out.println("===== PRUEBAS FASE 1 =====");
        System.out.println("Vertices (30): " + grafo.getCantidad());
        System.out.println("Conexiones (58): " + grafo.contarConexiones());
        System.out.println("Indice 0 (A1): " + grafo.getVertice(0).getNombre());
        System.out.println("Indice 29 (E6): " + grafo.getVertice(29).getNombre());
        System.out.println("C2 en x,y (280, 150): " + grafo.getVertice(c2).getX() + ", " + grafo.getVertice(c2).getY());
        System.out.println("A1 -> B1 (true): " + grafo.hayCalle(a1, b1));
        System.out.println("B1 -> A1 (false): " + grafo.hayCalle(b1, a1));
        System.out.println("A4 -> B4 (true): " + grafo.hayCalle(a4, b4));
        System.out.println("B4 -> A4 (true): " + grafo.hayCalle(b4, a4));
        System.out.println("A1 -> A2 (false): " + grafo.hayCalle(a1, a2));
        System.out.println("A2 -> A1 (true): " + grafo.hayCalle(a2, a1));
        System.out.println("Buscar Z9 (-1): " + grafo.buscarIndice("Z9"));

        System.out.println();
        System.out.println("===== TODAS LAS CALLES =====");
        System.out.println(grafo.mostrarCalles());
    }
}

