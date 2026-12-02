/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_analisis.pruebas;

import com.mycompany.proyecto_analisis.Grafo;
import com.mycompany.proyecto_analisis.Sede;
import com.mycompany.proyecto_analisis.Metodossedes;

/**
 *
 * @author emers
 */
    
    public class Pruebasedes {

    // Contadores de pruebas
    static int total = 0;
    static int correctas = 0;

    public static void main(String[] args) {
        Grafo grafo = new Grafo();
        grafo.construirCiudad();
        Metodossedes metodos = new Metodossedes(grafo);

        int a1 = grafo.buscarIndice("A1");
        int b1 = grafo.buscarIndice("B1");
        int c1 = grafo.buscarIndice("C1");
        int c3 = grafo.buscarIndice("C3");
        int c4 = grafo.buscarIndice("C4");
        int d4 = grafo.buscarIndice("D4");

        // ================= A. agregarSede =================
        System.out.println("===== A. agregarSede =====");
        verificar("1. Hospital en A1 -> Insertado",
                metodos.agregarSede("Hospital 1", "Hospital", a1).equals("Insertado"));
        verificar("2. Otra sede en A1 -> Repetido",
                metodos.agregarSede("Policia 1", "Policia", a1).equals("Repetido"));
        verificar("3. Vértice 99 y -1 -> No existe",
                metodos.agregarSede("X", "Hospital", 99).equals("No existe")
                && metodos.agregarSede("X", "Hospital", -1).equals("No existe"));
        verificar("4. Tipo Bomberitos -> Tipo inválido",
                metodos.agregarSede("X", "Bomberitos", b1).equals("Tipo inválido"));

        // ================= B. generarSedes (100 veces) =================
        System.out.println();
        System.out.println("===== B. generarSedes (100 vueltas) =====");
        boolean rangoBien = true;
        boolean sinRepetidos = true;
        boolean verticesValidos = true;
        boolean maximoNueve = true;
        boolean salio1 = false;
        boolean salio2 = false;
        boolean salio3 = false;
        String[] tipos = {"Hospital", "Bomberos", "Policia"};

        for (int vuelta = 0; vuelta < 100; vuelta++) {
            metodos.generarSedes();

            for (int t = 0; t < tipos.length; t++) {
                int cant = metodos.contarSedesDeTipo(tipos[t]);
                if (cant < 1 || cant > 3) {
                    rangoBien = false;
                }
                if (cant == 1) {
                    salio1 = true;
                } else if (cant == 2) {
                    salio2 = true;
                } else if (cant == 3) {
                    salio3 = true;
                }
            }

            if (metodos.getCantidadSedes() > 9) {
                maximoNueve = false;
            }

            for (int i = 0; i < metodos.getCantidadSedes(); i++) {
                int v = metodos.getSede(i).getVertice();
                if (!grafo.esIndiceValido(v)) {
                    verticesValidos = false;
                }
                for (int j = i + 1; j < metodos.getCantidadSedes(); j++) {
                    if (metodos.getSede(j).getVertice() == v) {
                        sinRepetidos = false;
                    }
                }
            }
        }
        verificar("5. Siempre de 1 a 3 sedes por tipo", rangoBien);
        verificar("6. Nunca hay vértices repetidos", sinRepetidos);
        verificar("7. Todos los vértices entre 0 y 29", verticesValidos);
        verificar("8. Borra las anteriores (nunca más de 9)", maximoNueve);
        verificar("9. Salieron cantidades 1, 2 y 3", salio1 && salio2 && salio3);

        System.out.println("   Ejemplo de la última vuelta:");
        System.out.print(metodos.mostrarSedes());

        // ================= C. Vértices y tipos =================
        System.out.println();
        System.out.println("===== C. Vértices y tipos =====");
        int verticeConSede = metodos.getSede(0).getVertice();
        int verticeSinSede = metodos.verticeAleatorioSinSede();
        verificar("10. hayVerticeConSede en vértice con sede -> true",
                metodos.hayVerticeConSede(verticeConSede));
        verificar("11. hayVerticeConSede en vértice sin sede -> false",
                !metodos.hayVerticeConSede(verticeSinSede));

        boolean nuncaEnSede = true;
        for (int i = 0; i < 1000; i++) {
            int v = metodos.verticeAleatorioSinSede();
            if (!grafo.esIndiceValido(v) || metodos.hayVerticeConSede(v)) {
                nuncaEnSede = false;
            }
        }
        verificar("12. verticeAleatorioSinSede x1000 nunca cae en sede", nuncaEnSede);
        verificar("13. Accidente -> Hospital", metodos.tipoSedeSegunEmergencia("Accidente").equals("Hospital"));
        verificar("14. Incendio -> Bomberos", metodos.tipoSedeSegunEmergencia("Incendio").equals("Bomberos"));
        verificar("15. Asalto -> Policia", metodos.tipoSedeSegunEmergencia("Asalto").equals("Policia"));
        verificar("16. Terremoto -> Ninguno", metodos.tipoSedeSegunEmergencia("Terremoto").equals("Ninguno"));

        // ================= D. Ida y regreso (casos fijos) =================
        System.out.println();
        System.out.println("===== D. Ida y regreso =====");

        // 17-18: Hospitales en A1 y C1, accidente en B1
        metodos.limpiarSedes();
        metodos.agregarSede("Hospital A1", "Hospital", a1);
        metodos.agregarSede("Hospital C1", "Hospital", c1);
        int ida = metodos.buscarSedeIda("Hospital", b1);
        int regreso = metodos.buscarSedeRegreso("Hospital", b1);
        verificar("17. Accidente B1: ida = Hospital A1 (costo 4)",
                ida != -1 && metodos.getSede(ida).getNombre().equals("Hospital A1")
                && grafo.distanciaMinima(a1, b1) == 4);
        verificar("18. Accidente B1: regreso = Hospital C1 (costo 6)",
                regreso != -1 && metodos.getSede(regreso).getNombre().equals("Hospital C1")
                && grafo.distanciaMinima(b1, c1) == 6);

        // 19-20: Un solo hospital
        metodos.limpiarSedes();
        metodos.agregarSede("Hospital C1", "Hospital", c1);
        verificar("19. Un solo hospital: ida = ese hospital",
                metodos.buscarSedeIda("Hospital", b1) == 0);
        verificar("20. Un solo hospital: regreso = ese hospital",
                metodos.buscarSedeRegreso("Hospital", b1) == 0);

        // 21: Policía más cerca, pero es accidente -> debe elegir hospital
        metodos.limpiarSedes();
        metodos.agregarSede("Policia A1", "Policia", a1);    // costo 4 a B1
        metodos.agregarSede("Hospital C1", "Hospital", c1);  // costo 20 a B1
        ida = metodos.buscarSedeIda("Hospital", b1);
        verificar("21. Policía más cerca pero elige Hospital C1",
                ida != -1 && metodos.getSede(ida).getNombre().equals("Hospital C1"));

        // 22-23: No hay bomberos
        verificar("22. Incendio sin bomberos: ida = -1",
                metodos.buscarSedeIda("Bomberos", b1) == -1);
        verificar("23. Incendio sin bomberos: regreso = -1",
                metodos.buscarSedeRegreso("Bomberos", b1) == -1);

        // 24-25: Sin ruta (grafo chiquito X ---5---> Y)
        Grafo chiquito = new Grafo();
        chiquito.agregarVertice("X", 0, 0);
        chiquito.agregarVertice("Y", 0, 0);
        chiquito.agregarCalle(0, 1, 5);
        Metodossedes metodosChiquito = new Metodossedes(chiquito);
        metodosChiquito.agregarSede("Hospital Y", "Hospital", 1);
        verificar("24. Sin ruta de ida (Y no llega a X) -> -1",
                metodosChiquito.buscarSedeIda("Hospital", 0) == -1);
        verificar("25. Regreso sí existe (X llega a Y) -> Hospital Y",
                metodosChiquito.buscarSedeRegreso("Hospital", 0) == 0);

        // 26: Empate. C3 y D4 están a costo 5 de C4 (ida y regreso)
        metodos.limpiarSedes();
        metodos.agregarSede("Hospital C3", "Hospital", c3);
        metodos.agregarSede("Hospital D4", "Hospital", d4);
        boolean empate1 = metodos.buscarSedeIda("Hospital", c4) == 0
                && metodos.buscarSedeRegreso("Hospital", c4) == 0;
        metodos.limpiarSedes();
        metodos.agregarSede("Hospital D4", "Hospital", d4);
        metodos.agregarSede("Hospital C3", "Hospital", c3);
        boolean empate2 = metodos.buscarSedeIda("Hospital", c4) == 0
                && metodos.buscarSedeRegreso("Hospital", c4) == 0;
        verificar("26. Empate: se queda con la primera de la lista", empate1 && empate2);

        // 27: Emergencia en vértice inexistente
        verificar("27. Emergencia en vértice 99 -> -1 sin caerse",
                metodos.buscarSedeIda("Hospital", 99) == -1
                && metodos.buscarSedeRegreso("Hospital", 99) == -1);

        // ================= E. Verificación masiva =================
        System.out.println();
        System.out.println("===== E. Verificación masiva (5 rondas x 30 vértices x 3 tipos) =====");
        for (int ronda = 1; ronda <= 5; ronda++) {
            metodos.generarSedes();
            boolean todoCoincide = true;

            for (int e = 0; e < grafo.getCantidad(); e++) {
                for (int t = 0; t < tipos.length; t++) {
                    // Resultado del método
                    int idaMetodo = metodos.buscarSedeIda(tipos[t], e);
                    int regresoMetodo = metodos.buscarSedeRegreso(tipos[t], e);

                    // Cálculo "a lo bruto": el menor costo entre todas las sedes del tipo
                    int menorIda = -1;
                    int menorRegreso = -1;
                    for (int i = 0; i < metodos.getCantidadSedes(); i++) {
                        Sede s = metodos.getSede(i);
                        if (s.getTipo().equals(tipos[t])) {
                            int ci = grafo.distanciaMinima(s.getVertice(), e);
                            int cr = grafo.distanciaMinima(e, s.getVertice());
                            if (ci != -1 && (menorIda == -1 || ci < menorIda)) {
                                menorIda = ci;
                            }
                            if (cr != -1 && (menorRegreso == -1 || cr < menorRegreso)) {
                                menorRegreso = cr;
                            }
                        }
                    }

                    // Comparar costos
                    int costoIdaMetodo = -1;
                    if (idaMetodo != -1) {
                        costoIdaMetodo = grafo.distanciaMinima(metodos.getSede(idaMetodo).getVertice(), e);
                    }
                    int costoRegresoMetodo = -1;
                    if (regresoMetodo != -1) {
                        costoRegresoMetodo = grafo.distanciaMinima(e, metodos.getSede(regresoMetodo).getVertice());
                    }

                    if (costoIdaMetodo != menorIda || costoRegresoMetodo != menorRegreso) {
                        todoCoincide = false;
                    }
                }
            }
            verificar((27 + ronda) + ". Ronda " + ronda + ": 180 comparaciones coinciden", todoCoincide);
        }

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

