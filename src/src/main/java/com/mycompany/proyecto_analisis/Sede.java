/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_analisis;

/**
 *
 * @author emers
 */
public class Sede {

    // ===== Atributos =====
    private String nombre;   // "Hospital 1", "Bomberos 2", ...
    private String tipo;     // "Hospital", "Bomberos" o "Policia"
    private int vertice;     // índice del vértice donde está la sede

    // ===== Constructor =====
    public Sede(String nombre, String tipo, int vertice) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.vertice = vertice;
    }

    // ===== Getters y setters =====
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getVertice() {
        return vertice;
    }

    public void setVertice(int vertice) {
        this.vertice = vertice;
    }
}

