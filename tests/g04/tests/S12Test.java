package g04.tests;

import g04.ds.AdjacencyListGraph;
import g04.ds.AdjacencyMatrixGraph;
import g04.ds.DynamicArray;
import g04.ds.TaskGraph;

import static g04.tests.TestAssert.*;

public class S12Test {

    public static void main(String[] args) {
        testAristaABlackYAisladoSinCiclo();
        testCicloDirigidoConAristaABlackYAislado();
        testComponentesNoDirigidasYAislado();
        System.out.println("[OK] S12Test: 3/3 pruebas pasaron.");
    }

    private static void testAristaABlackYAisladoSinCiclo() {
        TaskGraph lista = new TaskGraph(new AdjacencyListGraph(5));
        TaskGraph matriz = new TaskGraph(new AdjacencyMatrixGraph(5));
        int[][] aristas = {{0, 1}, {0, 2}, {1, 3}, {2, 3}}; // vertice 4 aislado

        for (int[] e : aristas) {
            lista.addEdge(e[0], e[1]);
            matriz.addEdge(e[0], e[1]);
        }

        int[] entryEsp = {0, 1, 3, 2, 4};
        int[] exitEsp = {3, 1, 2, 0, 4};

        assertTrue(!lista.checkCycles(), "rombo con arista a BLACK no tiene ciclo (recursivo)");
        verificarTraza(lista, entryEsp, exitEsp, 3, 4);

        assertTrue(!lista.checkCyclesIterative(), "rombo sin ciclo (iterativo)");
        verificarTraza(lista, entryEsp, exitEsp, 3, 4);

        assertTrue(!matriz.checkCyclesIterative(), "matriz coincide sin ciclo");
        verificarTraza(matriz, entryEsp, exitEsp, 3, 4);

        // 3 termino antes de que entrara 2 -> arista 2->3 apunta a BLACK, no al camino activo
        assertTrue(
                pos(lista.lastExitOrder(), 3) < pos(lista.lastEntryOrder(), 2),
                "3 es BLACK antes de entrar a 2"
        );
    }

    private static void testCicloDirigidoConAristaABlackYAislado() {
        TaskGraph lista = new TaskGraph(new AdjacencyListGraph(5));
        TaskGraph matriz = new TaskGraph(new AdjacencyMatrixGraph(5));
        int[][] aristas = {{0, 1}, {0, 2}, {1, 3}, {2, 3}, {2, 0}}; // 2->3 a BLACK, 2->0 a GRAY, 4 aislado

        for (int[] e : aristas) {
            lista.addEdge(e[0], e[1]);
            matriz.addEdge(e[0], e[1]);
        }

        int[] entryEsp = {0, 1, 3, 2, 4};
        int[] exitEsp = {3, 1, 2, 0, 4};

        assertTrue(lista.checkCyclesRecursive(), "detecta ciclo dirigido (recursivo)");
        verificarTraza(lista, entryEsp, exitEsp, 3, 5);

        assertTrue(lista.checkCyclesIterative(), "detecta ciclo dirigido (iterativo)");
        verificarTraza(lista, entryEsp, exitEsp, 3, 5);

        assertTrue(matriz.checkCyclesRecursive(), "detecta ciclo dirigido en matriz");
        verificarTraza(matriz, entryEsp, exitEsp, 3, 5);

        // 0 sigue activo (GRAY) mientras 2 se procesa -> intervalo de 2 contenido en el de 0
        assertTrue(
                pos(lista.lastEntryOrder(), 0) < pos(lista.lastEntryOrder(), 2)
                        && pos(lista.lastExitOrder(), 2) < pos(lista.lastExitOrder(), 0),
                "0 esta en el camino activo durante 2"
        );
    }

    private static void testComponentesNoDirigidasYAislado() {
        TaskGraph g = new TaskGraph(new AdjacencyListGraph(6));
        g.addEdge(0, 1);
        g.addEdge(2, 1); // conecta 0, 1 y 2 solo en la vista no dirigida
        g.addEdge(3, 4);
        // vertice 5 aislado

        int[] label = g.connectedComponents();
        assertEquals(3, g.lastComponentCount(), "tres componentes incluyendo el aislado");
        assertTrue(label[0] == label[1] && label[1] == label[2], "{0,1,2} en la misma componente");
        assertTrue(label[3] == label[4], "{3,4} en la misma componente");
        assertTrue(
                label[0] != label[3] && label[0] != label[5] && label[3] != label[5],
                "componentes disjuntas"
        );

        TaskGraph vacio = new TaskGraph(new AdjacencyListGraph(0));
        assertEquals(0, vacio.connectedComponents().length, "grafo vacio sin etiquetas");
        assertEquals(0, vacio.lastComponentCount(), "grafo vacio tiene 0 componentes");
    }

    private static void verificarTraza(
            TaskGraph g,
            int[] entryEsp,
            int[] exitEsp,
            int maxDepthEsp,
            int edgesEsp
    ) {
        byte[] colors = g.lastColors();
        DynamicArray<Integer> entry = g.lastEntryOrder();
        DynamicArray<Integer> exit = g.lastExitOrder();

        assertEquals(entryEsp.length, colors.length, "longitud de colores");
        assertEquals(entryEsp.length, entry.size(), "cantidad en orden de entrada");
        assertEquals(exitEsp.length, exit.size(), "cantidad en orden de salida");
        assertEquals(maxDepthEsp, g.lastMaxDepth(), "profundidad maxima");
        assertEquals(edgesEsp, g.lastEdgesScanned(), "aristas acumuladas examinadas");

        for (int i = 0; i < entryEsp.length; i++) {
            assertEquals(TaskGraph.BLACK, colors[i], "estado final BLACK en vertice " + i);
            assertEquals(entryEsp[i], (int) entry.get(i), "orden de entrada en posicion " + i);
            assertEquals(exitEsp[i], (int) exit.get(i), "orden de salida en posicion " + i);
        }
    }

    private static int pos(DynamicArray<Integer> arr, int value) {
        for (int i = 0; i < arr.size(); i++) {
            if (arr.get(i) == value) {
                return i;
            }
        }
        return -1;
    }
}