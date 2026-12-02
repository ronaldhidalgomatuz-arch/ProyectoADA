package com.mycompany.proyecto_analisis.pruebas;

import com.mycompany.proyecto_analisis.Grafo;
import com.mycompany.proyecto_analisis.Metodossedes;
import com.mycompany.proyecto_analisis.Emergencia;
import com.mycompany.proyecto_analisis.MetodosEmergencias;

public class PruebaEmergencias {

    // Contadores de pruebas
    static int total = 0;
    static int correctas = 0;

    public static void main(String[] args) {
        Grafo grafo = new Grafo();
        grafo.construirCiudad();
        Metodossedes metodosSedes = new Metodossedes(grafo);
        metodosSedes.generarSedes();
        MetodosEmergencias metodos = new MetodosEmergencias(grafo, metodosSedes);

        // ================= A. Límite de 3 =================
        System.out.println("===== A. Límite de 3 activaciones =====");
        Emergencia e1 = metodos.generarEmergencia();
        Emergencia e2 = metodos.generarEmergencia();
        Emergencia e3 = metodos.generarEmergencia();
        verificar("1. Las 3 primeras se crean con IDs 1, 2, 3",
                e1 != null && e2 != null && e3 != null
                && e1.getId() == 1 && e2.getId() == 2 && e3.getId() == 3);
        verificar("2. activaciones = 3 y puedeGenerar = false",
                metodos.getActivaciones() == 3 && !metodos.puedeGenerar());
        verificar("3. La 4ª devuelve null", metodos.generarEmergencia() == null);
        verificar("4. Después de la 4ª, activaciones sigue en 3", metodos.getActivaciones() == 3);
        verificar("5. Hay 3 activas", metodos.getCantidadActivas() == 3);
        verificar("6. Estado inicial = En curso", e1.getEstado().equals("En curso"));

        System.out.println("   Generadas:");
        System.out.println("   E1: " + e1.getTipo() + " en " + e1.getUbicacion());
        System.out.println("   E2: " + e2.getTipo() + " en " + e2.getUbicacion());
        System.out.println("   E3: " + e3.getTipo() + " en " + e3.getUbicacion());

        // ================= B. Quitar =================
        System.out.println();
        System.out.println("===== B. quitarActiva =====");
        verificar("7. quitarActiva(E2) -> Eliminada", metodos.quitarActiva(e2).equals("Eliminada"));
        verificar("8. Quedan 2 activas", metodos.getCantidadActivas() == 2);
        verificar("9. Quitar E2 otra vez -> No existe", metodos.quitarActiva(e2).equals("No existe"));
        verificar("10. Después de quitar, la 4ª SIGUE bloqueada", metodos.generarEmergencia() == null);

        // ================= C. Sorteo (300 simulaciones) =================
        System.out.println();
        System.out.println("===== C. Sorteo (300 simulaciones x 3 emergencias) =====");
        boolean tiposValidos = true;
        boolean nuncaEnSede = true;
        boolean ubicacionValida = true;
        boolean salioAccidente = false;
        boolean salioIncendio = false;
        boolean salioAsalto = false;
        boolean huboMismoVertice = false;

        for (int sim = 0; sim < 300; sim++) {
            metodosSedes.generarSedes();
            MetodosEmergencias m = new MetodosEmergencias(grafo, metodosSedes);
            String[] lugares = new String[3];

            for (int k = 0; k < 3; k++) {
                Emergencia e = m.generarEmergencia();
                String tipo = e.getTipo();
                if (tipo.equals("Accidente")) {
                    salioAccidente = true;
                } else if (tipo.equals("Incendio")) {
                    salioIncendio = true;
                } else if (tipo.equals("Asalto")) {
                    salioAsalto = true;
                } else {
                    tiposValidos = false;
                }

                int v = grafo.buscarIndice(e.getUbicacion());
                if (v == -1) {
                    ubicacionValida = false;
                } else if (metodosSedes.hayVerticeConSede(v)) {
                    nuncaEnSede = false;
                }
                lugares[k] = e.getUbicacion();
            }
            if (lugares[0].equals(lugares[1]) || lugares[0].equals(lugares[2]) || lugares[1].equals(lugares[2])) {
                huboMismoVertice = true;
            }
        }
        verificar("11. Tipos siempre válidos", tiposValidos);
        verificar("12. Salieron los 3 tipos", salioAccidente && salioIncendio && salioAsalto);
        verificar("13. Ubicación siempre es un vértice válido", ubicacionValida);
        verificar("14. Nunca cae en un vértice con sede", nuncaEnSede);
        verificar("15. A veces dos caen en el mismo vértice (decisión 3 permitido)", huboMismoVertice);

        // ================= Total =================
        System.out.println();
        System.out.println("===== Pruebas: " + correctas + "/" + total + " OK =====");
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
