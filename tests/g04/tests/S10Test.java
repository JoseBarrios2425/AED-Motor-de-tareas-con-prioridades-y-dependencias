package g04.tests;

import g04.ds.ChainedHashMap;
import g04.ds.TaskStats;

import static g04.tests.TestAssert.*;

public class S10Test {

    public static void main(String[] args) {
        testPutGetContainsKeyYActualizacion();
        testTransicionYFrecuencias();
        testFinalizarDosVecesYCompararSets();
        System.out.println("[OK] S10Test: 3/3 pruebas pasaron.");
    }

    private static void testPutGetContainsKeyYActualizacion() {
        ChainedHashMap<String, Integer> map = new ChainedHashMap<>(4);

        assertTrue(map.put("T-Aa", 1) == null, "put nuevo devuelve null");
        assertTrue(map.put("T-BB", 2) == null, "colision conserva clave distinta");
        assertEquals(Integer.valueOf(1), map.get("T-Aa"), "get T-Aa");
        assertEquals(Integer.valueOf(2), map.get("T-BB"), "get T-BB");
        assertTrue(!map.containsKey("T-C#"), "ausente en mismo bucket");
        assertTrue(map.get("T-C#") == null, "get ausente devuelve null");

        assertEquals(Integer.valueOf(1), map.put("T-Aa", 10), "actualizacion devuelve previo");
        assertEquals(2, map.size(), "actualizacion no duplica clave");
        assertEquals(Integer.valueOf(10), map.get("T-Aa"), "valor actualizado");

        assertTrue(map.put("NULA", null) == null, "acepta valor null");
        assertTrue(map.containsKey("NULA"), "containsKey true con valor null");
        assertTrue(map.get("NULA") == null, "get null con valor null");
        assertTrue(!map.containsKey("AUSENTE"), "containsKey false si no existe");
    }

    private static void testTransicionYFrecuencias() {
        TaskStats stats = new TaskStats(4);

        assertTrue(stats.updateStatus("T-1", "PENDIENTE") == null, "alta T-1");
        assertTrue(stats.updateStatus("T-2", "PENDIENTE") == null, "alta T-2");
        assertTrue(stats.updateStatus("T-3", "EN_CURSO") == null, "alta T-3");

        assertEquals("PENDIENTE", stats.updateStatus("T-1", "EN_CURSO"), "retorna estado previo");
        assertEquals(3, stats.totalTasks(), "transicion no crea segunda clave");
        assertEquals("EN_CURSO", stats.statusOf("T-1"), "nuevo estado guardado");
        assertEquals(1, stats.countOf("PENDIENTE"), "baja conteo origen");
        assertEquals(2, stats.countOf("EN_CURSO"), "sube conteo destino");

        ChainedHashMap<String, Integer> freqs = stats.countStatuses();
        assertEquals(Integer.valueOf(1), freqs.get("PENDIENTE"), "frecuencia PENDIENTE");
        assertEquals(Integer.valueOf(2), freqs.get("EN_CURSO"), "frecuencia EN_CURSO");
        assertTrue(!freqs.containsKey("FINALIZADA"), "estado ausente");
        assertTrue(!stats.hasTask("T-999"), "id ausente");
    }

    private static void testFinalizarDosVecesYCompararSets() {
        TaskStats stats = new TaskStats(4);
        stats.updateStatus("T-1", "PENDIENTE");
        stats.updateStatus("T-2", "PENDIENTE");

        assertTrue(stats.finalizeTask("T-1"), "primera finalizacion");
        assertTrue(!stats.finalizeTask("T-1"), "segunda finalizacion rechazada");
        assertTrue(stats.finalizeTask("T-3"), "finaliza T-3");

        assertEquals(3, stats.totalTasks(), "sin claves duplicadas");
        assertEquals(1, stats.countOf("PENDIENTE"), "queda 1 pendiente");
        assertEquals(2, stats.countOf(TaskStats.ESTADO_FINALIZADA), "2 finalizadas");
        assertEquals(2, stats.finishedCountHash(), "unicidad en hash Set");
        assertEquals(2, stats.finishedCountAvl(), "unicidad en AVL Set");

        String[] consulta = {"T-1", "T-2", "T-3", "T-99"};
        for (int i = 0; i < consulta.length; i++) {
            String id = consulta[i];
            assertTrue(
                    stats.isFinishedInHash(id) == stats.isFinishedInAvl(id),
                    "misma membresia en ambos Sets"
            );
        }
        assertTrue(stats.isFinishedInHash("T-1"), "T-1 finalizada");
        assertTrue(!stats.isFinishedInHash("T-2"), "T-2 no finalizada");
        assertTrue(!stats.isFinishedInHash("T-99"), "T-99 ausente");
    }
}