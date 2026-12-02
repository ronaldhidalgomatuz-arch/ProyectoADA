/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_analisis;

/**
 *
 * @author emers
 */
import java.util.ArrayList;

public class Metodossedes {

    // ===== Atributos =====
    private ArrayList<Sede> sedes;   // todas las sedes de la ciudad
    private Grafo grafo;             // el MISMO grafo de la ciudad (para usar Dijkstra)

    // ===== Constructor =====
    public Metodossedes(Grafo grafo) {
        this.grafo = grafo;
        this.sedes = new ArrayList<>();
    }

    // ===== Borra todas las sedes =====
    public void limpiarSedes() {
        sedes = new ArrayList<>();
    }

    // ===== ¿Es uno de los 3 tipos permitidos? =====
    public boolean esTipoValido(String tipo) {
        return tipo.equals("Hospital") || tipo.equals("Bomberos") || tipo.equals("Policia");
    }

    // ===== ¿Ya hay una sede en ese vértice? =====
    public boolean hayVerticeConSede(int vertice) {
        for (int i = 0; i < sedes.size(); i++) {
            if (sedes.get(i).getVertice() == vertice) {
                return true;
            }
        }
        return false;
    }

    // ===== Agrega una sede en un vértice exacto =====
    public String agregarSede(String nombre, String tipo, int vertice) {
        if (!grafo.esIndiceValido(vertice)) {
            return "No existe";
        }
        if (!esTipoValido(tipo)) {
            return "Tipo inválido";
        }
        if (hayVerticeConSede(vertice)) {
            return "Repetido";
        }
        sedes.add(new Sede(nombre, tipo, vertice));
        return "Insertado";
    }

    // ===== Sortea un vértice que NO tenga sede (-1 si todos están ocupados) =====
    public int verticeAleatorioSinSede() {
        if (sedes.size() >= grafo.getCantidad()) {
            return -1;
        }
        int vertice;
        do {
            vertice = (int) (Math.random() * grafo.getCantidad());
        } while (hayVerticeConSede(vertice));
        return vertice;
    }

    // ===== Genera de 1 a 3 sedes de cada tipo en vértices al azar =====
    public String generarSedes() {
        limpiarSedes();
        String[] tipos = {"Hospital", "Bomberos", "Policia"};
        String resumen = "";

        for (int t = 0; t < tipos.length; t++) {
            int cantidadTipo = 1 + (int) (Math.random() * 3);   // 1, 2 o 3
            for (int i = 1; i <= cantidadTipo; i++) {
                int vertice = verticeAleatorioSinSede();
                agregarSede(tipos[t] + " " + i, tipos[t], vertice);
            }
            resumen += tipos[t] + ": " + cantidadTipo + "\n";
        }
        return resumen;
    }

    // ===== Cuántas sedes hay de un tipo =====
    public int contarSedesDeTipo(String tipo) {
        int total = 0;
        for (int i = 0; i < sedes.size(); i++) {
            if (sedes.get(i).getTipo().equals(tipo)) {
                total++;
            }
        }
        return total;
    }

    // ===== Qué tipo de sede atiende cada emergencia =====
    public String tipoSedeSegunEmergencia(String tipoEmergencia) {
        if (tipoEmergencia.equals("Accidente")) {
            return "Hospital";
        } else if (tipoEmergencia.equals("Incendio")) {
            return "Bomberos";
        } else if (tipoEmergencia.equals("Asalto")) {
            return "Policia";
        } else {
            return "Ninguno";
        }
    }

    // ===== IDA: sede con menor costo SEDE -> EMERGENCIA =====
    // Corre Dijkstra desde cada sede del tipo. Devuelve la posición en la lista o -1.
    public int buscarSedeIda(String tipoSede, int verticeEmergencia) {
        if (!grafo.esIndiceValido(verticeEmergencia)) {
            return -1;
        }
        int mejor = -1;
        int mejorCosto = 0;

        for (int i = 0; i < sedes.size(); i++) {
            Sede sede = sedes.get(i);
            if (sede.getTipo().equals(tipoSede)) {
                int costo = grafo.distanciaMinima(sede.getVertice(), verticeEmergencia);
                if (costo != -1 && (mejor == -1 || costo < mejorCosto)) {
                    mejor = i;
                    mejorCosto = costo;
                }
            }
        }
        return mejor;
    }

    // ===== REGRESO: sede con menor costo EMERGENCIA -> SEDE =====
    // UN SOLO Dijkstra desde la emergencia. Devuelve la posición en la lista o -1.
    public int buscarSedeRegreso(String tipoSede, int verticeEmergencia) {
        if (!grafo.esIndiceValido(verticeEmergencia)) {
            return -1;
        }
        int[] distancias = new int[grafo.getCantidad()];
        int[] anteriores = new int[grafo.getCantidad()];
        grafo.dijkstra(verticeEmergencia, distancias, anteriores);

        int mejor = -1;
        int mejorCosto = 0;

        for (int i = 0; i < sedes.size(); i++) {
            Sede sede = sedes.get(i);
            if (sede.getTipo().equals(tipoSede)) {
                int costo = distancias[sede.getVertice()];
                if (costo != grafo.getInfinito() && (mejor == -1 || costo < mejorCosto)) {
                    mejor = i;
                    mejorCosto = costo;
                }
            }
        }
        return mejor;
    }

    // ===== Getters para la interfaz =====
    public Sede getSede(int posicion) {
        return sedes.get(posicion);
    }

    public int getCantidadSedes() {
        return sedes.size();
    }

    // ===== Texto con todas las sedes, para revisar =====
    public String mostrarSedes() {
        String texto = "";
        for (int i = 0; i < sedes.size(); i++) {
            Sede sede = sedes.get(i);
            texto += sede.getNombre() + " en " + grafo.getVertice(sede.getVertice()).getNombre() + "\n";
        }
        return texto;
    }
}

