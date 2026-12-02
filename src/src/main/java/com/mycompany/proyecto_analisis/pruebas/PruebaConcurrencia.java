package com.mycompany.proyecto_analisis.pruebas;

import com.mycompany.proyecto_analisis.Grafo;
import com.mycompany.proyecto_analisis.Metodossedes;
import com.mycompany.proyecto_analisis.Emergencia;
import com.mycompany.proyecto_analisis.Historial;
import com.mycompany.proyecto_analisis.MetodosEmergencias;
import com.mycompany.proyecto_analisis.HiloEmergencia;

public class PruebaConcurrencia {

    // Contadores de pruebas
    static int total = 0;
    static int correctas = 0;

    public static void main(String[] args) {

        // ================= 1-2. 10 hilos insertando a la vez =================
        System.out.println("===== 1-2. 10 hilos x 1000 inserciones al mismo tiempo =====");
        Historial historial = new Historial();
        HiloPrueba[] insertadores = new HiloPrueba[10];
        for (int i = 0; i < 10; i++) {
            insertadores[i] = new HiloPrueba("insertarHistorial", 1000, i * 1000, historial, null);
        }
        for (int i = 0; i < 10; i++) {
            insertadores[i].start();   // arrancan todos casi al mismo tiempo
        }
        esperarTodos(insertadores);

        verificar("1. contar() = 10000 exactos (no se perdió ninguno)", historial.contar() == 10000);
        verificar("2. Enlaces correctos en los 10000 y círculo cerrado", enlacesBien(historial));

        // ================= 3. Insertar y leer a la vez =================
        System.out.println();
        System.out.println("===== 3. Un hilo inserta mientras otros leen =====");
        Historial h2 = new Historial();
        h2.insertar(new Emergencia(0, "Asalto", "B2", "-", "-", "Atendida"));
        HiloPrueba[] mezcla = new HiloPrueba[4];
        mezcla[0] = new HiloPrueba("insertarHistorial", 3000, 1, h2, null);
        mezcla[1] = new HiloPrueba("leerHistorial", 3000, 0, h2, null);
        mezcla[2] = new HiloPrueba("leerHistorial", 3000, 0, h2, null);
        mezcla[3] = new HiloPrueba("leerHistorial", 3000, 0, h2, null);
        for (int i = 0; i < 4; i++) {
            mezcla[i].start();
        }
        esperarTodos(mezcla);
        verificar("3. Cero errores leyendo mientras se inserta",
                !hayError(mezcla) && h2.contar() == 3001 && enlacesBien(h2));

        // ================= 4. Unidades: agregar/quitar y dibujar a la vez =================
        System.out.println();
        System.out.println("===== 4. Agregar/quitar unidades mientras se 'dibuja' =====");
        Grafo grafo = new Grafo();
        grafo.construirCiudad();
        Metodossedes metodosSedes = new Metodossedes(grafo);
        metodosSedes.generarSedes();
        MetodosEmergencias me = new MetodosEmergencias(grafo, metodosSedes);
        HiloPrueba[] unidades = new HiloPrueba[6];
        for (int i = 0; i < 3; i++) {
            unidades[i] = new HiloPrueba("moverUnidades", 5000, i * 5000, null, me);
            unidades[i + 3] = new HiloPrueba("leerUnidades", 5000, 0, null, me);
        }
        for (int i = 0; i < 6; i++) {
            unidades[i].start();
        }
        esperarTodos(unidades);
        verificar("4. Cero errores y al final 0 unidades",
                !hayError(unidades) && me.getCantidadUnidades() == 0);

        // ================= 5. 3 HiloEmergencia simultáneos =================
        System.out.println();
        System.out.println("===== 5. 3 emergencias simultáneas (200 rondas rápidas + 20 animadas) =====");
        boolean todoBien = true;
        for (int ronda = 0; ronda < 220; ronda++) {
            metodosSedes.generarSedes();
            MetodosEmergencias m = new MetodosEmergencias(grafo, metodosSedes);
            Historial h = new Historial();

            HiloEmergencia[] hilos = new HiloEmergencia[3];
            for (int k = 0; k < 3; k++) {
                Emergencia e = m.generarEmergencia();
                hilos[k] = new HiloEmergencia(e, grafo, metodosSedes, m, h, null, null);
                hilos[k].setTiempoAtencion(0);
                if (ronda < 200) {
                    hilos[k].setPausa(0);   // rápidas: chocan mucho al final
                } else {
                    hilos[k].setPausa(1);   // animadas: se cruzan durante el viaje
                }
            }
            if (m.generarEmergencia() != null) {   // la 4ª debe estar bloqueada
                todoBien = false;
            }
            for (int k = 0; k < 3; k++) {
                hilos[k].start();
            }
            esperarTodos(hilos);

            if (h.contar() != 3 || !enlacesBien(h)
                    || m.copiaActivas().size() != 0 || m.copiaUnidades().size() != 0) {
                todoBien = false;
            }
            Emergencia aux = h.getPrimera();
            for (int k = 0; k < 3; k++) {
                if (!aux.getEstado().equals("Atendida")) {
                    todoBien = false;
                }
                aux = h.siguiente(aux);
            }
        }
        verificar("5. Siempre: 3 en el historial, todas Atendida, nada colgado, 4ª bloqueada", todoBien);

        // ================= Total =================
        System.out.println();
        System.out.println("===== Pruebas: " + correctas + "/" + total + " OK =====");
    }

    // Espera a que todos los hilos terminen. join() = "esperá aquí hasta que ese hilo acabe"
    public static void esperarTodos(Thread[] hilos) {
        for (int i = 0; i < hilos.length; i++) {
            try {
                hilos[i].join();
            } catch (InterruptedException e) {
                // no pasa en estas pruebas
            }
        }
    }

    public static boolean hayError(HiloPrueba[] hilos) {
        for (int i = 0; i < hilos.length; i++) {
            if (hilos[i].isHuboError()) {
                return true;
            }
        }
        return false;
    }

    // Revisa los punteros de toda la lista circular
    public static boolean enlacesBien(Historial h) {
        if (h.estaVacia()) {
            return true;
        }
        if (h.getUltima().getSig() != h.getPrimera() || h.getPrimera().getAnt() != h.getUltima()) {
            return false;
        }
        int pasos = 0;
        Emergencia aux = h.getPrimera();
        do {
            if (aux.getSig() == null || aux.getAnt() == null
                    || aux.getSig().getAnt() != aux || aux.getAnt().getSig() != aux) {
                return false;
            }
            aux = aux.getSig();
            pasos++;
        } while (aux != h.getPrimera() && pasos <= h.contar());
        return pasos == h.contar();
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
