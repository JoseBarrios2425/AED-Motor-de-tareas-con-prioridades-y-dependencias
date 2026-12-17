package g04.tests;

import g04.ds.TaskIds;
import g04.model.ContractException;

import static g04.tests.TestAssert.*;

public class S08Test {

    public static void main(String[] args) {
        testColisionUnicidadYBajaEnBucketCompartido();
        testConsultaAusenteYDeterminismo();
        testContratosDeEntrada();
        System.out.println("[OK] S08Test: 3/3 pruebas pasaron.");
    }

    private static void testColisionUnicidadYBajaEnBucketCompartido() {
        TaskIds ids = new TaskIds(8);
        String id1 = "T-Aa";
        String id2 = "T-BB";

        int bucket1 = ids.bucketOf(id1);
        int bucket2 = ids.bucketOf(id2);
        assertEquals(bucket1, bucket2, "ambos ids deben caer en el mismo bucket");
        assertTrue(bucket1 >= 0 && bucket1 < ids.bucketCount(), "bucket dentro de rango");

        assertTrue(ids.registerTicket(id1), "registra primer id");
        assertTrue(ids.registerTicket(id2), "colision no convierte id distinto en duplicado");
        assertTrue(!ids.registerTicket(id2), "rechaza id duplicado");
        assertEquals(2, ids.totalTickets(), "total debe ser 2");
        assertEquals(2, ids.bucketSize(bucket1), "bucket compartido debe tener 2 nodos");

        assertTrue(ids.releaseTicket(id1), "libera id en cola del bucket compartido");
        assertTrue(!ids.containsTicket(id1), "id1 ya no debe figurar");
        assertTrue(ids.containsTicket(id2), "id2 no debe perderse al liberar id1");
        assertEquals(1, ids.bucketSize(bucket1), "bucket queda con 1 nodo");
        assertEquals(1, ids.totalTickets(), "total baja a 1");

        assertTrue(ids.registerTicket(id1), "permite volver a registrar id liberado");
        assertTrue(ids.releaseTicket(id1), "libera id en cabeza del bucket compartido");
        assertTrue(!ids.containsTicket(id1), "id1 liberado desde cabeza");
        assertTrue(ids.containsTicket(id2), "id2 sigue intacto tras liberar cabeza");
        assertEquals(1, ids.bucketSize(bucket1), "bucket conserva 1 nodo");
    }

    private static void testConsultaAusenteYDeterminismo() {
        TaskIds a = new TaskIds(8);
        TaskIds b = new TaskIds(8);

        assertEquals(a.bucketOf("T-10"), b.bucketOf("T-10"), "dispersion determinista");
        assertTrue(a.registerTicket("T-10"), "registra T-10");
        assertTrue(a.containsTicket("T-10"), "encuentra T-10");
        assertTrue(!a.containsTicket("T-999"), "consulta de id ausente devuelve false");
        assertTrue(!a.releaseTicket("T-999"), "baja de id ausente devuelve false");
        assertEquals(1, a.totalTickets(), "tamano intacto tras baja ausente");
    }

    private static void testContratosDeEntrada() {
        TaskIds ids = new TaskIds(4);

        assertThrows(
                ContractException.class,
                () -> new TaskIds(0),
                "capacidad no positiva"
        );
        assertThrows(
                ContractException.class,
                () -> ids.registerTicket(null),
                "id nulo rechazado"
        );
        assertThrows(
                ContractException.class,
                () -> ids.registerTicket(""),
                "id vacio rechazado"
        );
    }
}

