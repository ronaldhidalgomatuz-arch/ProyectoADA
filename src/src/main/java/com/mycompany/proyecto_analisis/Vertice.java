/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_analisis;

/**
 *
 * @author emers
 */
public class Vertice {
    
    // ===== Atributos =====
    private String nombre;   // nombre de la intersección: "A1", "C2", ...
    private int x;           // posición horizontal en el panel (píxeles)
    private int y;           // posición vertical en el panel (píxeles)
 
    // ===== Constructor =====
    public Vertice(String nombre, int x, int y) {
        this.nombre = nombre;
        this.x = x;
        this.y = y;
    }
 
    // ===== Getters y setters =====
    public String getNombre() {
        return nombre;
    }
 
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
 
    public int getX() {
        return x;
    }
 
    public void setX(int x) {
        this.x = x;
    }
 
    public int getY() {
        return y;
    }
 
    public void setY(int y) {
        this.y = y;
    }
}

