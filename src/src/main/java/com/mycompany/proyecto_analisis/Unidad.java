package com.mycompany.proyecto_analisis;

import java.util.ArrayList;

/**
 * Vehículo que se mueve por el mapa (ambulancia, camión o patrulla).
 * Solo guarda datos para dibujarlo.
 */
public class Unidad {

    // ===== Atributos =====
    private int id;                    // el mismo ID de su emergencia
    private String tipoSede;           // "Hospital", "Bomberos" o "Policia"
    private int x;                     // posición actual en píxeles
    private int y;
    private ArrayList<Integer> ruta;   // vértices del camino que está siguiendo

    // ===== Constructor =====
    public Unidad(int id, String tipoSede, int x, int y, ArrayList<Integer> ruta) {
        this.id = id;
        this.tipoSede = tipoSede;
        this.x = x;
        this.y = y;
        this.ruta = ruta;
    }

    // ===== Getters y setters =====
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTipoSede() {
        return tipoSede;
    }

    public void setTipoSede(String tipoSede) {
        this.tipoSede = tipoSede;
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

    public ArrayList<Integer> getRuta() {
        return ruta;
    }

    public void setRuta(ArrayList<Integer> ruta) {
        this.ruta = ruta;
    }
}
