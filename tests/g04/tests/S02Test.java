package g04.tests;

import g04.ds.DLList;
import g04.ds.ExecutionHistory;
import g04.ds.SLList;
import g04.model.ContractException;
import g04.model.Status;
import g04.model.Task;

import static g04.tests.TestAssert.*;

public class S02Test {

    public static void main(String[] args) {
        testMismaSecuenciaEnSLListYDLList();
        testLocalizacionDesdeExtremoCercanoEnDLList();
        testDropOperationInicialIntermediaYFinal();
        System.out.println("[OK] S02Test: 3/3 pruebas pasaron.");
    }

    private static void testMismaSecuenciaEnSLListYDLList() {
        // Arrange
        SLList<String> sll = new SLList<>();
        DLList<String> dll = new DLList<>();
        sll.add("A1");
        sll.add("A2");
        sll.push("A0");
        dll.add(0, "A1");
        dll.add(1, "A2");
        dll.add(0, "A0");

        // Act & Assert
        assertEquals(3, sll.size(), "tamano en SLList");
        assertEquals(3, dll.size(), "tamano en DLList");
        assertEquals("A0", sll.pop(), "frontal en SLList");
        assertEquals("A0", dll.remove(0), "frontal en DLList");
        assertEquals("A1", sll.pop(), "segundo en SLList");
        assertEquals("A1", dll.remove(0), "segundo en DLList");
        assertEquals("A2", sll.pop(), "ultimo en SLList");
        assertEquals("A2", dll.remove(0), "ultimo en DLList");
        assertNull(sll.pop(), "SLList vacia devuelve null");

        // Act
        sll.add("A3");

        // Assert
        assertEquals(1, sll.size(), "tail restablecido tras vaciar SLList");
        assertEquals("A3", sll.pop(), "extrae elemento reinsertado");
    }

    private static void testLocalizacionDesdeExtremoCercanoEnDLList() {
        // Arrange
        DLList<String> dll = new DLList<>();
        dll.add(0, "T0");
        dll.add(1, "T1");
        dll.add(2, "T2");
        dll.add(3, "T3");
        dll.add(4, "T4");

        // Act
        String ultimo = dll.get(4);
        long pasosUltimo = dll.getPasosRecorrido();
        String penultimo = dll.get(3);
        long pasosPenultimo = dll.getPasosRecorrido();

        // Assert
        assertEquals("T4", ultimo, "accede al ultimo elemento");
        assertEquals(0, pasosUltimo, "parte desde dummy.prev sin saltos");
        assertEquals("T3", penultimo, "accede al penultimo elemento");
        assertEquals(1, pasosPenultimo, "solo da un salto desde dummy.prev");

        // Act & Assert
        assertThrows(
                IndexOutOfBoundsException.class,
                () -> dll.get(8),
                "indice fuera de rango"
        );
    }

    private static void testDropOperationInicialIntermediaYFinal() {
        // Arrange
        ExecutionHistory historial = new ExecutionHistory();
        Task t1 = new Task("T1", 1, Status.FINALIZADA);
        Task t2 = new Task("T2", 2, Status.PENDIENTE);
        Task t3 = new Task("T3", 1, Status.FINALIZADA);
        Task t4 = new Task("T4", 3, Status.PENDIENTE);
        historial.registrar(t1);
        historial.registrar(t2);
        historial.registrar(t3);
        historial.registrar(t4);

        // Act
        Task retiradaIntermedia = historial.dropOperation(1);
        Task retiradaInicial = historial.dropOperation(0);
        Task retiradaFinal = historial.dropOperation(1);

        // Assert
        assertEquals(t2, retiradaIntermedia, "retira operacion intermedia");
        assertEquals(t1, retiradaInicial, "retira operacion inicial");
        assertEquals(t4, retiradaFinal, "retira operacion final");
        assertEquals(1, historial.size(), "queda solo T3 en el historial");
        assertEquals(t3, historial.dropOperation(0), "T3 conservada en orden");

        // Act & Assert
        assertThrows(
                ContractException.class,
                () -> historial.registrar(null),
                "rechaza registro nulo"
        );
    }
}
