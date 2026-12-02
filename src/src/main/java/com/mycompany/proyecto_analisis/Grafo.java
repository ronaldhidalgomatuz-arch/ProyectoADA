/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_analisis;
import java.util.ArrayList;
/**
 *
 * @author emers
 */
public class Grafo {

    // ===== Tamaño del mapa =====
    private int columnas = 5;   // A, B, C, D, E
    private int filas = 6;      // 1, 2, 3, 4, 5, 6

    // ===== Estructura principal =====
    private Vertice[] vertices;   // las 30 intersecciones
    private int[][] matriz;       // matriz de adyacencia: matriz[origen][destino] = peso (0 = no hay calle)
    private int cantidad;         // cuántos vértices se han agregado
    private int infinito = 999999;

    // ===== Dirección de las calles =====
    // Filas:     1 = derecha (->)   -1 = izquierda (<-)   0 = doble vía
    private int[] direccionFilas = {1, -1, 1, 0, 1, -1};
    // Columnas:  1 = abajo          -1 = arriba           0 = doble vía
    private int[] direccionColumnas = {-1, 1, 0, -1, 1};

    // ===== Pesos fijos (distancias) =====
    // [fila][tramo]   tramos: A-B, B-C, C-D, D-E
    private int[][] pesosHorizontales = {
        {4, 6, 3, 5},   // fila 1
        {5, 2, 7, 4},   // fila 2
        {3, 8, 4, 6},   // fila 3
        {6, 4, 5, 3},   // fila 4
        {2, 5, 6, 7},   // fila 5
        {7, 3, 4, 5}    // fila 6
    };

    // [tramo][columna]   columnas: A, B, C, D, E
    private int[][] pesosVerticales = {
        {5, 3, 4, 6, 2},   // entre fila 1 y 2
        {4, 6, 3, 5, 7},   // entre fila 2 y 3
        {6, 2, 5, 3, 4},   // entre fila 3 y 4
        {3, 7, 4, 6, 5},   // entre fila 4 y 5
        {5, 4, 6, 2, 3}    // entre fila 5 y 6
    };

    // ===== Constructor =====
    public Grafo() {
        vertices = new Vertice[columnas * filas];
        matriz = new int[columnas * filas][columnas * filas];
        cantidad = 0;
    }

    // ===== Agregar un vértice =====
    public String agregarVertice(String nombre, int x, int y) {
        if (cantidad == vertices.length) {
            return "Lleno";
        }
        for (int i = 0; i < cantidad; i++) {
            if (vertices[i].getNombre().equals(nombre)) {
                return "Repetido";
            }
        }
        vertices[cantidad] = new Vertice(nombre, x, y);
        cantidad++;
        return "Insertado";
    }

    // ===== Calle de UNA sola vía: origen -> destino =====
    public String agregarCalle(int origen, int destino, int peso) {
        if (origen < 0 || origen >= cantidad || destino < 0 || destino >= cantidad) {
            return "No existe";
        }
        if (origen == destino || peso <= 0) {
            return "Inválido";
        }
        matriz[origen][destino] = peso;
        return "Insertado";
    }

    // ===== Calle de DOBLE vía: son dos calles de una vía =====
    public String agregarCalleDoble(int a, int b, int peso) {
        String resultado = agregarCalle(a, b, peso);
        if (!resultado.equals("Insertado")) {
            return resultado;
        }
        return agregarCalle(b, a, peso);
    }

    // ===== Convierte (fila, columna) en el índice del vértice =====
    public int calcularIndice(int fila, int columna) {
        return fila * columnas + columna;
    }

    // ===== Arma el mapa fijo de 5 columnas x 6 filas =====
    public void construirCiudad() {
        String letras = "ABCDE";

        // PASO 1: crear los 30 vértices
        for (int fila = 0; fila < filas; fila++) {
            for (int col = 0; col < columnas; col++) {
                String nombre = String.valueOf(letras.charAt(col)) + (fila + 1);
                int x = 60 + col * 110;
                int y = 50 + fila * 100;
                agregarVertice(nombre, x, y);
            }
        }

        // PASO 2: calles horizontales (6 filas x 4 tramos = 24)
        for (int fila = 0; fila < filas; fila++) {
            for (int t = 0; t < columnas - 1; t++) {
                int izquierda = calcularIndice(fila, t);
                int derecha = calcularIndice(fila, t + 1);
                int peso = pesosHorizontales[fila][t];

                if (direccionFilas[fila] == 1) {
                    agregarCalle(izquierda, derecha, peso);
                } else if (direccionFilas[fila] == -1) {
                    agregarCalle(derecha, izquierda, peso);
                } else {
                    agregarCalleDoble(izquierda, derecha, peso);
                }
            }
        }

        // PASO 3: calles verticales (5 tramos x 5 columnas = 25)
        for (int t = 0; t < filas - 1; t++) {
            for (int col = 0; col < columnas; col++) {
                int arriba = calcularIndice(t, col);
                int abajo = calcularIndice(t + 1, col);
                int peso = pesosVerticales[t][col];

                if (direccionColumnas[col] == 1) {
                    agregarCalle(arriba, abajo, peso);
                } else if (direccionColumnas[col] == -1) {
                    agregarCalle(abajo, arriba, peso);
                } else {
                    agregarCalleDoble(arriba, abajo, peso);
                }
            }
        }
    }

    // ===== Consultas =====
    public boolean hayCalle(int origen, int destino) {
        return matriz[origen][destino] > 0;
    }

    public int getPeso(int origen, int destino) {
        return matriz[origen][destino];
    }

    public int getCantidad() {
        return cantidad;
    }
    
    public int getInfinito() {
        return infinito;
    }

    public Vertice getVertice(int indice) {
        return vertices[indice];
    }

    // Busca un vértice por nombre ("C2"). Devuelve -1 si no existe
    public int buscarIndice(String nombre) {
        for (int i = 0; i < cantidad; i++) {
            if (vertices[i].getNombre().equalsIgnoreCase(nombre)) {
                return i;
            }
        }
        return -1;
    }

    // Cuenta cuántas casillas de la matriz tienen calle (debe dar 58)
    public int contarConexiones() {
        int total = 0;
        for (int i = 0; i < cantidad; i++) {
            for (int j = 0; j < cantidad; j++) {
                if (matriz[i][j] > 0) {
                    total++;
                }
            }
        }
        return total;
    }

    // Texto con todas las calles, para revisar en consola
    public String mostrarCalles() {
        String texto = "";
        for (int i = 0; i < cantidad; i++) {
            for (int j = 0; j < cantidad; j++) {
                if (matriz[i][j] > 0) {
                    texto += vertices[i].getNombre() + " -> " + vertices[j].getNombre()
                            + " (" + matriz[i][j] + ")\n";
                }
            }
        }
        return texto;
    }
        // =====================================================================
        // ============================ FASE 2 =================================
        // =====================================================================
 
        // ¿El índice corresponde a un vértice que existe?
        public boolean esIndiceValido(int indice) {
            return indice >= 0 && indice < cantidad;
        }

        // ===== DIJKSTRA =====
        // Llena distancias[] y anteriores[] desde el origen.
        // Los arreglos vienen de afuera para que cada hilo tenga los suyos.
        public void dijkstra(int origen, int[] distancias, int[] anteriores) {
            boolean[] visitados = new boolean[cantidad];

            // 1. Valores iniciales
            for (int i = 0; i < cantidad; i++) {
                distancias[i] = infinito;
                anteriores[i] = -1;
                visitados[i] = false;
            }
            distancias[origen] = 0;

            // 2. Una vuelta por cada vértice
            for (int vuelta = 0; vuelta < cantidad; vuelta++) {

                // a. Buscar el NO visitado más cercano
                int actual = -1;
                for (int i = 0; i < cantidad; i++) {
                    if (!visitados[i] && distancias[i] < infinito) {
                        if (actual == -1 || distancias[i] < distancias[actual]) {
                            actual = i;
                        }
                    }
                }

                // Si no queda ninguno alcanzable, terminamos
                if (actual == -1) {
                    return;
                }

                // b. Ya es definitivo
                visitados[actual] = true;

                // c. Revisar sus vecinos (calles que SALEN de actual)
                for (int vecino = 0; vecino < cantidad; vecino++) {
                    if (hayCalle(actual, vecino) && !visitados[vecino]) {
                        int nuevaDistancia = distancias[actual] + matriz[actual][vecino];
                        if (nuevaDistancia < distancias[vecino]) {
                            distancias[vecino] = nuevaDistancia;
                            anteriores[vecino] = actual;
                        }
                    }
                }
            }
        }

        // ===== Costo mínimo de origen a destino (-1 si no hay ruta) =====
        public int distanciaMinima(int origen, int destino) {
            if (!esIndiceValido(origen) || !esIndiceValido(destino)) {
                return -1;
            }
            int[] distancias = new int[cantidad];
            int[] anteriores = new int[cantidad];
            dijkstra(origen, distancias, anteriores);

            if (distancias[destino] == infinito) {
                return -1;
            }
            return distancias[destino];
        }

        // ===== Camino de origen a destino (lista vacía si no hay ruta) =====
        public ArrayList<Integer> obtenerCamino(int origen, int destino) {
            ArrayList<Integer> camino = new ArrayList<>();
            if (!esIndiceValido(origen) || !esIndiceValido(destino)) {
                return camino;
            }
            int[] distancias = new int[cantidad];
            int[] anteriores = new int[cantidad];
            dijkstra(origen, distancias, anteriores);

            if (distancias[destino] == infinito) {
                return camino;   // vacía = sin ruta
            }

            // Se recorre al revés con anteriores[] y se mete cada paso AL INICIO
            int paso = destino;
            while (paso != -1) {
                camino.add(0, paso);
                paso = anteriores[paso];
            }
            return camino;
        }

        // ===== Camino como texto: "B1 -> B2 -> A2 -> A1 (13)" o "Sin ruta" =====
        public String caminoComoTexto(int origen, int destino) {
            ArrayList<Integer> camino = obtenerCamino(origen, destino);
            if (camino.isEmpty()) {
                return "Sin ruta";
            }

            String texto = "";
            int costo = 0;
            for (int i = 0; i < camino.size(); i++) {
                texto += vertices[camino.get(i)].getNombre();
                if (i < camino.size() - 1) {
                    texto += " -> ";
                    costo += matriz[camino.get(i)][camino.get(i + 1)];
                }
            }
            return texto + " (" + costo + ")";
        }
}

