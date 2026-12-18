package g04.tests;

import g04.ds.AdjacencyListGraph;
import g04.ds.AdjacencyMatrixGraph;
import g04.ds.DynamicArray;
import g04.ds.TaskGraph;

import static g04.tests.TestAssert.*;

public class S11Test {

    public static void main(String[] args) {
        testOperacionesEnAmbasRepresentaciones();
        testDiamanteTrazaYAlcanzabilidad();
        testMutacionNoDirigidaYSimetria();
        System.out.println("[OK] S11Test: 3/3 pruebas pasaron.");
    }

    private static void testOperacionesEnAmbasRepresentaciones() {
        TaskGraph[] grafos = {
                new TaskGraph(new AdjacencyListGraph(5)),
                new TaskGraph(new AdjacencyMatrixGraph(5))
        };

        for (TaskGraph g : grafos) {
            g.addEdge(0, 1);
            g.addEdge(0, 3);
            g.addEdge(3, 4);
            g.addEdge(0, 1); // idempotente

            assertTrue(g.hasEdge(0, 1), "arista directa 0->1 existe");
            assertTrue(!g.hasEdge(1, 0), "grafo dirigido no implica 1->0");
            assertTrue(!g.hasEdge(0, 4), "camino indirecto no es arista");
            assertEquals(2, g.outDegree(0), "grado de salida de 0 sin duplicados");
            assertEquals(0, g.outDegree(4), "grado de salida de 4 es 0");

            DynamicArray<Integer> vecinos = g.outEdges(0);
            assertEquals(2, vecinos.size(), "dos vecinos salientes");
            assertEquals(1, (int) vecinos.get(0), "primer vecino 1");
            assertEquals(3, (int) vecinos.get(1), "segundo vecino 3");

            g.removeEdge(0, 3);
            g.removeEdge(2, 4); // ausente, no altera estado
            assertTrue(!g.hasEdge(0, 3), "0->3 eliminada");
            assertTrue(g.hasEdge(0, 1), "0->1 intacta");
            assertEquals(1, g.outDegree(0), "grado de salida de 0 baja a 1");

            assertThrows(
                    IndexOutOfBoundsException.class,
                    () -> g.addEdge(0, 5),
                    "destino fuera de rango rechazado"
            );
            assertEquals(1, g.outDegree(0), "estado intacto tras excepcion");
        }
    }

    private static void testDiamanteTrazaYAlcanzabilidad() {
        TaskGraph lista = new TaskGraph(new AdjacencyListGraph(5));
        TaskGraph matriz = new TaskGraph(new AdjacencyMatrixGraph(5));
        int[][] aristas = {{0, 1}, {0, 2}, {1, 3}, {2, 3}}; // orden ascendente, vertice 4 aislado

        for (int[] e : aristas) {
            lista.addEdge(e[0], e[1]);
            matriz.addEdge(e[0], e[1]);
        }

        int[] distLista = lista.findBlockers(0);
        int[] distMatriz = matriz.findBlockers(0);
        int[] esperado = {0, 1, 1, 2, -1};

        for (int i = 0; i < esperado.length; i++) {
            assertEquals(esperado[i], distLista[i], "distancia en lista para vertice " + i);
            assertEquals(esperado[i], distMatriz[i], "distancia en matriz para vertice " + i);
        }

        assertEquals(4, lista.lastEnqueued(), "raiz comun no se encola dos veces (lista)");
        assertEquals(4, matriz.lastEnqueued(), "raiz comun no se encola dos veces (matriz)");

        DynamicArray<Integer> ordenLista = lista.lastOrder();
        DynamicArray<Integer> ordenMatriz = matriz.lastOrder();
        assertEquals(ordenLista.size(), ordenMatriz.size(), "mismo total de nodos visitados");
        for (int i = 0; i < ordenLista.size(); i++) {
            assertEquals((int) ordenLista.get(i), (int) ordenMatriz.get(i), "mismo orden de traza");
        }

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> lista.findBlockers(5),
                "origen fuera de rango rechazado"
        );
    }

    private static void testMutacionNoDirigidaYSimetria() {
        TaskGraph[] grafos = {
                new TaskGraph(new AdjacencyListGraph(4)),
                new TaskGraph(new AdjacencyMatrixGraph(4))
        };

        for (TaskGraph g : grafos) {
            g.addUndirectedEdge(1, 2);
            assertTrue(g.hasEdge(1, 2) && g.hasEdge(2, 1), "ambas orientaciones creadas");

            assertThrows(
                    IndexOutOfBoundsException.class,
                    () -> g.addUndirectedEdge(0, 4),
                    "extremo invalido en mutacion no dirigida"
            );
            assertEquals(0, g.outDegree(0), "no deja arista parcial si falla validacion");

            g.removeUndirectedEdge(1, 2);
            assertTrue(!g.hasEdge(1, 2) && !g.hasEdge(2, 1), "ambas orientaciones eliminadas");
        }
    }
}