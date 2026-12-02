/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_analisis;

/**
 *
 * @author emers
 */
public class Emergencia {

    // ===== Datos =====
    private int id;               // número de la emergencia: 1, 2, 3
    private String tipo;          // "Accidente", "Incendio" o "Asalto"
    private String ubicacion;     // nombre del vértice: "C3"
    private String sedeSalida;    // "Bomberos 1 (A2)"
    private String sedeRegreso;   // "Bomberos 2 (E4)"
    private String estado;        // "Atendida", "Sin ruta de ida", ...

    // ===== Punteros =====
    private Emergencia sig;
    private Emergencia ant;

    // ===== Constructor =====
    public Emergencia(int id, String tipo, String ubicacion, String sedeSalida,
            String sedeRegreso, String estado) {
        this.id = id;
        this.tipo = tipo;
        this.ubicacion = ubicacion;
        this.sedeSalida = sedeSalida;
        this.sedeRegreso = sedeRegreso;
        this.estado = estado;
        this.sig = null;
        this.ant = null;
    }

    // ===== Getters y setters =====
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getSedeSalida() {
        return sedeSalida;
    }

    public void setSedeSalida(String sedeSalida) {
        this.sedeSalida = sedeSalida;
    }

    public String getSedeRegreso() {
        return sedeRegreso;
    }

    public void setSedeRegreso(String sedeRegreso) {
        this.sedeRegreso = sedeRegreso;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Emergencia getSig() {
        return sig;
    }

    public void setSig(Emergencia sig) {
        this.sig = sig;
    }

    public Emergencia getAnt() {
        return ant;
    }

    public void setAnt(Emergencia ant) {
        this.ant = ant;
    }
}
