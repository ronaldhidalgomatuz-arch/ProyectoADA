package com.mycompany.proyecto_analisis.pruebas;

import com.mycompany.proyecto_analisis.Grafo;
import com.mycompany.proyecto_analisis.Sede;
import com.mycompany.proyecto_analisis.Metodossedes;
import com.mycompany.proyecto_analisis.Emergencia;
import com.mycompany.proyecto_analisis.Historial;
import com.mycompany.proyecto_analisis.MetodosEmergencias;
import com.mycompany.proyecto_analisis.HiloEmergencia;

import java.util.ArrayList;

public class PruebaHilo {

    // Contadores de pruebas
    static int total = 0;
    static int correctas = 0;

    public static void main(String[] args) {
        Grafo grafo = new Grafo();
        grafo.construirCiudad();
        Metodossedes metodosSedes = new Metodossedes(grafo);
        MetodosEmergencias metodosEmergencias = new MetodosEmergencias(grafo, metodosSedes);
        Historial historial = new Historial();

        // OJO: en estas pruebas llamamos a run() DIRECTO a propósito,
        // para que todo pase en orden y poder revisar el resultado al final.
        // En el programa real SIEMPRE se usa start().

        // ================= A. Ejemplo fijo de la Fase 3 =================
        System.out.println("===== A. Hospitales en A1 y C1, accidente en B1 =====");
        metodosSedes.limpiarSedes();
        metodosSedes.agregarSede("Hospital A1", "Hospital", grafo.buscarIndice("A1"));
        metodosSedes.agregarSede("Hospital C1", "Hospital", grafo.buscarIndice("C1"));

        Emergencia e = new Emergencia(1, "Accidente", "B1", "-", "-", "En curso");
        HiloEmergencia hilo = crearHilo(e, grafo, metodosSedes, metodosEmergencias, historial);
        hilo.run();

        verificar("1. Salió de Hospital A1 (A1)", e.getSedeSalida().equals("Hospital A1 (A1)"));
        verificar("2. Regresó a Hospital C1 (C1)", e.getSedeRegreso().equals("Hospital C1 (C1)"));
        verificar("3. Estado = Atendida", e.getEstado().equals("Atendida"));
        verificar("4. Recorrido de ida = A1 -> B1", hilo.getRecorridoIda().equals("A1 -> B1"));
        verificar("5. Recorrido de regreso = B1 -> C1", hilo.getRecorridoRegreso().equals("B1 -> C1"));
        verificar("6. Quedó en el historial (1 registro)", historial.contar() == 1 && historial.getUltima() == e);
        verificar("7. No quedan unidades en el mapa", metodosEmergencias.getCantidadUnidades() == 0);

        // ================= B. 30 emergencias al azar =================
        System.out.println();
        System.out.println("===== B. 30 emergencias al azar, una tras otra =====");
        boolean sedesBien = true;
        boolean recorridosBien = true;
        boolean todasAtendidas = true;
        String[] tipos = {"Accidente", "Incendio", "Asalto"};

        for (int k = 0; k < 30; k++) {
            metodosSedes.generarSedes();
            int v = metodosSedes.verticeAleatorioSinSede();
            String tipo = tipos[k % 3];
            Emergencia em = new Emergencia(100 + k, tipo, grafo.getVertice(v).getNombre(), "-", "-", "En curso");

            // Lo que DEBERÍA pasar, calculado aparte
            String tipoSede = metodosSedes.tipoSedeSegunEmergencia(tipo);
            Sede esperadaIda = metodosSedes.getSede(metodosSedes.buscarSedeIda(tipoSede, v));
            Sede esperadaRegreso = metodosSedes.getSede(metodosSedes.buscarSedeRegreso(tipoSede, v));

            HiloEmergencia h = crearHilo(em, grafo, metodosSedes, metodosEmergencias, historial);
            h.run();

            if (!em.getSedeSalida().startsWith(esperadaIda.getNombre() + " (")
                    || !em.getSedeRegreso().startsWith(esperadaRegreso.getNombre() + " (")) {
                sedesBien = false;
            }
            if (!h.getRecorridoIda().equals(nombres(grafo, grafo.obtenerCamino(esperadaIda.getVertice(), v)))
                    || !h.getRecorridoRegreso().equals(nombres(grafo, grafo.obtenerCamino(v, esperadaRegreso.getVertice())))) {
                recorridosBien = false;
            }
            if (!em.getEstado().equals("Atendida")) {
                todasAtendidas = false;
            }
        }
        verificar("8. Sedes de ida y regreso = las de buscarSedeIda / buscarSedeRegreso", sedesBien);
        verificar("9. La unidad pasa EXACTAMENTE por el camino de Dijkstra (ida y regreso)", recorridosBien);
        verificar("10. Las 30 quedan Atendida", todasAtendidas);
        verificar("11. Historial = 31 registros", historial.contar() == 31);
        verificar("12. Sin unidades ni emergencias colgadas",
                metodosEmergencias.getCantidadUnidades() == 0 && metodosEmergencias.getCantidadActivas() == 0);

        // ================= C. Sin ruta =================
        System.out.println();
        System.out.println("===== C. Sin ruta (grafo chiquito X ---5---> Y) =====");
        Grafo chiquito = new Grafo();
        chiquito.agregarVertice("X", 0, 0);
        chiquito.agregarVertice("Y", 0, 0);
        chiquito.agregarCalle(0, 1, 5);
        Metodossedes sedesChiquito = new Metodossedes(chiquito);
        MetodosEmergencias emChiquito = new MetodosEmergencias(chiquito, sedesChiquito);
        Historial histChiquito = new Historial();

        // Hospital en Y, accidente en X: Y no puede llegar a X
        sedesChiquito.agregarSede("Hospital Y", "Hospital", 1);
        Emergencia sinIda = new Emergencia(1, "Accidente", "X", "-", "-", "En curso");
        crearHilo(sinIda, chiquito, sedesChiquito, emChiquito, histChiquito).run();
        verificar("13. Sin ruta de ida -> estado 'Sin ruta de ida'", sinIda.getEstado().equals("Sin ruta de ida"));
        verificar("14. Igual entra al historial", histChiquito.contar() == 1);

        // Hospital en X, accidente en Y: va bien, pero Y no puede volver a X
        sedesChiquito.limpiarSedes();
        sedesChiquito.agregarSede("Hospital X", "Hospital", 0);
        Emergencia sinRegreso = new Emergencia(2, "Accidente", "Y", "-", "-", "En curso");
        crearHilo(sinRegreso, chiquito, sedesChiquito, emChiquito, histChiquito).run();
        verificar("15. Sin ruta de regreso -> estado 'Sin ruta de regreso'",
                sinRegreso.getEstado().equals("Sin ruta de regreso"));
        verificar("16. Salió de Hospital X (X) y regreso queda '-'",
                sinRegreso.getSedeSalida().equals("Hospital X (X)") && sinRegreso.getSedeRegreso().equals("-"));
        verificar("17. Entra al historial y no deja unidades colgadas",
                histChiquito.contar() == 2 && emChiquito.getCantidadUnidades() == 0);

        // ================= Total =================
        System.out.println();
        System.out.println("===== Pruebas: " + correctas + "/" + total + " OK =====");
    }

    // Crea un hilo SIN animación (pausa 0) y sin paneles
    public static HiloEmergencia crearHilo(Emergencia e, Grafo grafo, Metodossedes ms,
            MetodosEmergencias me, Historial h) {
        HiloEmergencia hilo = new HiloEmergencia(e, grafo, ms, me, h, null, null);
        hilo.setPausa(0);
        hilo.setTiempoAtencion(0);
        return hilo;
    }

    // "A1 -> B1 -> C1" a partir de una lista de índices
    public static String nombres(Grafo grafo, ArrayList<Integer> camino) {
        String texto = "";
        for (int i = 0; i < camino.size(); i++) {
            if (i > 0) {
                texto += " -> ";
            }
            texto += grafo.getVertice(camino.get(i)).getNombre();
        }
        return texto;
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
