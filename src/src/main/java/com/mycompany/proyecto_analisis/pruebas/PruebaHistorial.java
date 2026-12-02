/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_analisis.pruebas;

import com.mycompany.proyecto_analisis.Emergencia;
import com.mycompany.proyecto_analisis.Historial;

/**
 *
 * @author emers
 */
public class PruebaHistorial {

    // Contadores de pruebas
    static int total = 0;
    static int correctas = 0;

    public static void main(String[] args) {

        // ================= A. Lista vacía =================
        System.out.println("===== A. Lista vacía =====");
        Historial historial = new Historial();
        verificar("1. estaVacia -> true", historial.estaVacia());
        verificar("2. contar -> 0", historial.contar() == 0);
        verificar("3. getPrimera y getUltima -> null",
                historial.getPrimera() == null && historial.getUltima() == null);
        verificar("4. siguiente(null) y anterior(null) -> null sin caerse",
                historial.siguiente(null) == null && historial.anterior(null) == null);
        verificar("5. mostrarDatos(null) -> Historial vacío",
                historial.mostrarDatos(null).equals("Historial vacío"));
        verificar("6. posicion(null) -> 0", historial.posicion(null) == 0);

        // ================= B. Un elemento =================
        System.out.println();
        System.out.println("===== B. Un elemento =====");
        Emergencia e2 = new Emergencia(2, "Incendio", "C3", "Bomberos 1 (A2)", "Bomberos 2 (E4)", "Atendida");
        verificar("7. insertar -> Insertado", historial.insertar(e2).equals("Insertado"));
        verificar("8. sig y ant apuntan a sí mismo", e2.getSig() == e2 && e2.getAnt() == e2);
        verificar("9. primera == última == E2",
                historial.getPrimera() == e2 && historial.getUltima() == e2);
        verificar("10. siguiente y anterior devuelven el mismo",
                historial.siguiente(e2) == e2 && historial.anterior(e2) == e2);
        verificar("11. contar -> 1, estaVacia -> false",
                historial.contar() == 1 && !historial.estaVacia());
        verificar("12. Círculo cerrado (fin.sig == inicio, inicio.ant == fin)", circuloCerrado(historial));

        // ================= C. Tres elementos =================
        // Terminan en orden E2, E3, E1 (no por ID)
        System.out.println();
        System.out.println("===== C. Tres elementos =====");
        Emergencia e3 = new Emergencia(3, "Asalto", "B5", "Policia 1 (D2)", "Policia 1 (D2)", "Atendida");
        historial.insertar(e3);
        verificar("13. Círculo cerrado tras insertar E3", circuloCerrado(historial));
        Emergencia e1 = new Emergencia(1, "Accidente", "B1", "Hospital 1 (A1)", "Hospital 2 (C1)", "Atendida");
        historial.insertar(e1);
        verificar("14. Círculo cerrado tras insertar E1", circuloCerrado(historial));

        Emergencia aux = historial.getPrimera();
        boolean ordenBien = aux.getId() == 2;
        aux = historial.siguiente(aux);
        ordenBien = ordenBien && aux.getId() == 3;
        aux = historial.siguiente(aux);
        ordenBien = ordenBien && aux.getId() == 1;
        verificar("15. Orden con siguiente: E2, E3, E1", ordenBien);

        verificar("16. getUltima -> E1", historial.getUltima() == e1);
        verificar("17. siguiente(última) -> primera (circular)",
                historial.siguiente(historial.getUltima()) == historial.getPrimera());
        verificar("18. anterior(primera) -> última (circular)",
                historial.anterior(historial.getPrimera()) == historial.getUltima());

        aux = e3;
        for (int i = 0; i < 3; i++) {
            aux = historial.siguiente(aux);
        }
        verificar("19. 3 veces siguiente vuelve al mismo", aux == e3);
        aux = e3;
        for (int i = 0; i < 3; i++) {
            aux = historial.anterior(aux);
        }
        verificar("20. 3 veces anterior vuelve al mismo", aux == e3);

        verificar("21. contar -> 3", historial.contar() == 3);
        verificar("22. posicion: E2=1, E3=2, E1=3",
                historial.posicion(e2) == 1 && historial.posicion(e3) == 2 && historial.posicion(e1) == 3);
        Emergencia fuera = new Emergencia(9, "Asalto", "A1", "-", "-", "-");
        verificar("23. posicion de un nodo que no está -> 0", historial.posicion(fuera) == 0);
        verificar("24. Enlaces consistentes (n.sig.ant == n y n.ant.sig == n)", enlacesBien(historial));

        System.out.println();
        System.out.println("   Así se ve mostrarDatos(E3):");
        System.out.println(historial.mostrarDatos(e3));
        verificar("25. mostrarDatos empieza con 'Registro 2 de 3'",
                historial.mostrarDatos(e3).startsWith("Registro 2 de 3"));

        // ================= D. Masiva: 50 elementos =================
        System.out.println();
        System.out.println("===== D. Masiva (50 elementos) =====");
        Historial grande = new Historial();
        boolean siempreCerrado = true;
        for (int i = 1; i <= 50; i++) {
            grande.insertar(new Emergencia(i, "Accidente", "A1", "-", "-", "Atendida"));
            if (!circuloCerrado(grande) || grande.contar() != i) {
                siempreCerrado = false;
            }
        }
        verificar("26. Tras cada inserción: círculo cerrado y contar correcto", siempreCerrado);
        verificar("27. Enlaces consistentes en los 50", enlacesBien(grande));

        // Vuelta completa hacia adelante: IDs 1..50 y regresa al inicio
        boolean adelanteBien = true;
        aux = grande.getPrimera();
        for (int i = 1; i <= 50; i++) {
            if (aux.getId() != i) {
                adelanteBien = false;
            }
            aux = grande.siguiente(aux);
        }
        verificar("28. Vuelta hacia adelante: 1..50 y regresa al primero",
                adelanteBien && aux == grande.getPrimera());

        // Vuelta completa hacia atrás: IDs 50..1 y regresa al último
        boolean atrasBien = true;
        aux = grande.getUltima();
        for (int i = 50; i >= 1; i--) {
            if (aux.getId() != i) {
                atrasBien = false;
            }
            aux = grande.anterior(aux);
        }
        verificar("29. Vuelta hacia atrás: 50..1 y regresa al último",
                atrasBien && aux == grande.getUltima());

        // ================= Total =================
        System.out.println();
        System.out.println("===== Pruebas: " + correctas + "/" + total + " OK =====");
    }

    // ¿fin.sig == inicio y inicio.ant == fin?
    public static boolean circuloCerrado(Historial h) {
        if (h.estaVacia()) {
            return true;
        }
        return h.getUltima().getSig() == h.getPrimera()
                && h.getPrimera().getAnt() == h.getUltima();
    }

    // Recorre todos: n.sig.ant == n y n.ant.sig == n
    public static boolean enlacesBien(Historial h) {
        if (h.estaVacia()) {
            return true;
        }
        Emergencia aux = h.getPrimera();
        do {
            if (aux.getSig().getAnt() != aux || aux.getAnt().getSig() != aux) {
                return false;
            }
            aux = aux.getSig();
        } while (aux != h.getPrimera());
        return true;
    }

    // Imprime una prueba con [OK] o [FALLÓ] y la cuenta
    public static void verificar(String descripcion, boolean condicion) {
        total++;
        if (condicion) {
            correctas++;
            System.out.println(descripcion + "   [OK]");
        } else {
            System.out.println(descripcion + "   [FALLÓ]");
        }
    }
}
