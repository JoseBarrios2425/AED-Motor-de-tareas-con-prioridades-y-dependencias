package g04.tests;

import g04.ds.TaskIds;
import g04.model.ContractException;

import static g04.tests.TestAssert.*;

public class S09Test {

    public static void main(String[] args) {
        testCrecimientoYDuplicadoAlLlenarCapacidad();
        testRehashPreservaCorrespondenciasYReubicaBuckets();
        System.out.println("[OK] S09Test: 2/2 pruebas pasaron.");
    }

    private static void testCrecimientoYDuplicadoAlLlenarCapacidad() {
        TaskIds ids = new TaskIds(4);
        assertEquals(4, ids.bucketCount(), "capacidad inicial potencia de dos");

        assertTrue(ids.growCatalog("T1", 0), "inserta T1");
        assertTrue(ids.growCatalog("T2", 1), "inserta T2");
        assertTrue(ids.growCatalog("T3", 2), "inserta T3");
        assertTrue(ids.growCatalog("T4", 3), "inserta T4 llegando a n=m");

        assertEquals(4, ids.totalTickets(), "n debe ser 4");
        assertEquals(4, ids.bucketCount(), "al llegar a n=m sin exceso no crece");
        assertTrue(Math.abs(ids.loadFactor() - 1.0) < 1e-9, "factor de carga igual a 1.0");
        assertTrue(ids.shouldGrow(), "una clave nueva si excede capacidad");

        assertTrue(!ids.growCatalog("T1", 99), "rechaza duplicado");
        assertEquals(4, ids.totalTickets(), "duplicado no cambia n");
        assertEquals(4, ids.bucketCount(), "duplicado no cambia capacidad");
        assertEquals(Integer.valueOf(0), ids.positionOf("T1"), "duplicado no altera posicion original");

        assertTrue(ids.growCatalog("T5", 4), "inserta T5 produciendo n+1>m");
        assertEquals(5, ids.totalTickets(), "n debe ser 5");
        assertEquals(8, ids.bucketCount(), "capacidad crece de 4 a 8");
        assertTrue(Math.abs(ids.loadFactor() - 0.625) < 1e-9, "nuevo factor de carga 5/8");
        assertTrue(!ids.shouldGrow(), "tras crecer no requiere otro rehash inmediato");
    }

    private static void testRehashPreservaCorrespondenciasYReubicaBuckets() {
        TaskIds ids = new TaskIds(4);
        String[] claves = {"T1", "T2", "T3", "T4", "T5"};
        int[] bucketsAntes = new int[4];

        for (int i = 0; i < 4; i++) {
            ids.growCatalog(claves[i], i);
            bucketsAntes[i] = ids.bucketOf(claves[i]);
        }

        ids.growCatalog(claves[4], 4);
        assertEquals(8, ids.bucketCount(), "capacidad duplicada tras crecer");

        boolean algunoCambioDeBucket = false;
        for (int i = 0; i < 4; i++) {
            int bucketDespues = ids.bucketOf(claves[i]);
            assertTrue(bucketDespues >= 0 && bucketDespues < 8, "nuevo bucket en rango");
            if (bucketDespues != bucketsAntes[i]) {
                algunoCambioDeBucket = true;
            }
        }
        assertTrue(algunoCambioDeBucket, "rehash recalcula indices en vez de copiar buckets");

        int sumaNodos = 0;
        for (int b = 0; b < ids.bucketCount(); b++) {
            sumaNodos += ids.bucketSize(b);
        }
        assertEquals(ids.totalTickets(), sumaNodos, "sin perdidas ni duplicados tras rehash");

        for (int i = 0; i < claves.length; i++) {
            assertTrue(ids.containsTicket(claves[i]), "clave sigue consultable en su nuevo bucket");
            assertEquals(Integer.valueOf(i), ids.positionOf(claves[i]), "preserva correspondencia id -> posicion");
        }

        assertThrows(
                ContractException.class,
                () -> ids.growCatalog("T6", -1),
                "rechaza posicion de catalogo negativa"
        );
    }
}
