/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_analisis;

/**
 *
 * @author emers
 */
public class Historial {

    // synchronized = "candado": solo UN hilo a la vez puede estar dentro
    // de cualquiera de estos métodos. Así, si dos hilos terminan al mismo
    // tiempo, insertan uno después del otro y los punteros no se dañan.
    // Los métodos que LEEN también lo llevan, para que la ventana nunca
    // recorra la lista a mitad de una inserción.

    // ===== Punteros de la lista circular doble =====
    private Emergencia inicio;
    private Emergencia fin;

    // ===== Constructor =====
    public Historial() {
        inicio = null;
        fin = null;
    }

    // ===== ¿Está vacía? =====
    public synchronized boolean estaVacia() {
        return inicio == null;
    }

    // ===== Insertar al final =====
    public synchronized String insertar(Emergencia nueva) {
        if (estaVacia()) {
            // Caso 1: lista vacía -> el nodo se apunta a sí mismo
            inicio = nueva;
            fin = nueva;
            nueva.setSig(nueva);
            nueva.setAnt(nueva);
        } else {
            // Caso 2: la nueva va entre fin e inicio
            fin.setSig(nueva);       // 1. el viejo último apunta a la nueva
            nueva.setAnt(fin);       // 2. la nueva apunta hacia atrás
            nueva.setSig(inicio);    // 3. la nueva cierra el círculo
            inicio.setAnt(nueva);    // 4. el inicio apunta a la nueva
            fin = nueva;             // 5. la nueva es el nuevo último
        }
        return "Insertado";
    }

    // ===== Navegación (devuelven null si no hay nada) =====
    public synchronized Emergencia getPrimera() {
        return inicio;
    }

    public synchronized Emergencia getUltima() {
        return fin;
    }

    public synchronized Emergencia siguiente(Emergencia actual) {
        if (actual == null) {
            return null;
        }
        return actual.getSig();   // del último pasa al primero
    }

    public synchronized Emergencia anterior(Emergencia actual) {
        if (actual == null) {
            return null;
        }
        return actual.getAnt();   // del primero pasa al último
    }

    // ===== Cuántas emergencias hay =====
    public synchronized int contar() {
        if (estaVacia()) {
            return 0;
        }
        int total = 0;
        Emergencia aux = inicio;
        do {
            total++;
            aux = aux.getSig();
        } while (aux != inicio);
        return total;
    }

    // ===== En qué número va un nodo (1, 2, 3...). 0 si no está =====
    public synchronized int posicion(Emergencia actual) {
        if (estaVacia() || actual == null) {
            return 0;
        }
        int numero = 1;
        Emergencia aux = inicio;
        do {
            if (aux == actual) {
                return numero;
            }
            numero++;
            aux = aux.getSig();
        } while (aux != inicio);
        return 0;
    }

    // ===== Datos de un nodo, listos para mostrar =====
    public synchronized String mostrarDatos(Emergencia actual) {
        if (estaVacia() || actual == null) {
            return "Historial vacío";
        }
        return "Registro " + posicion(actual) + " de " + contar() + "\n"
                + "ID: " + actual.getId() + "\n"
                + "Tipo: " + actual.getTipo() + "\n"
                + "Ubicación: " + actual.getUbicacion() + "\n"
                + "Salió de: " + actual.getSedeSalida() + "\n"
                + "Regresó a: " + actual.getSedeRegreso() + "\n"
                + "Estado: " + actual.getEstado();
    }
}
