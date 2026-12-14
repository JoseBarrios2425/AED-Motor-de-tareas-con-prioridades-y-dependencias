package g04.tests;

import g04.ds.ArrayQueue;
import g04.ds.DLList;
import g04.ds.Deque;
import g04.ds.TaskQueue;
import g04.model.ContractException;
import g04.model.Status;
import g04.model.Task;

import static g04.tests.TestAssert.*;

public class S03Test {

    public static void main(String[] args) {
        colaCircularDebeCruzarFinFisicoVolverIndiceInicialYCrecer();
        taskQueueDebeRespetarFifoYRechazarCicloConInversionLifo();
        dequeSobreDLListDebeOperarEnAmbosExtremos();
        System.out.println("[OK] S03Test: 3/3 pruebas pasaron.");
    }

    private static void colaCircularDebeCruzarFinFisicoVolverIndiceInicialYCrecer() {
        ArrayQueue<String> cola = new ArrayQueue<>();
        cola.add("C1");
        cola.add("C2");
        cola.add("C3");
        cola.add("C4");

        assertEquals("C1", cola.remove(), "FIFO 1");
        assertEquals("C2", cola.remove(), "FIFO 2");
        assertEquals("C3", cola.remove(), "FIFO 3");
        assertEquals(3, cola.frontIndex(), "indice inicial j en el extremo fisico 3");

        cola.add("C5");
        cola.add("C6");

        assertEquals(0, cola.physicalIndex(1), "k=1 cruza al indice fisico 0");
        assertEquals("C5", cola.get(1), "lectura logica k=1 mediante indice modular");
        assertEquals("C4", cola.remove(), "FIFO 4");
        assertEquals(0, cola.frontIndex(), "indice inicial j dio la vuelta completa a 0");
        assertEquals(0, cola.getRedimensionamientos(), "no redimensiona mientras haya huecos");

        cola.add("C7");
        cola.add("C8");
        cola.add("C9");

        assertEquals(1, cola.getRedimensionamientos(), "debe crecer una vez");
        assertEquals(8, cola.capacity(), "capacidad duplicada a 8");
        assertEquals("C5", cola.remove(), "mantiene orden FIFO tras crecer");
    }

    private static void taskQueueDebeRespetarFifoYRechazarCicloConInversionLifo() {
        TaskQueue cola = new TaskQueue();
        cola.encolarTarea(new Task("T1", 1, Status.PENDIENTE));
        cola.encolarTarea(new Task("T2", 2, Status.PENDIENTE));
        cola.encolarDependencia("T1", "T2");
        cola.replayRequests();

        assertEquals("TASK:T1", cola.getConsumidoFifo(0), "primer comando FIFO");
        assertEquals("EDGE:T1->T2", cola.getConsumidoFifo(2), "tercer comando FIFO");

        cola.encolarTarea(new Task("T3", 1, Status.PENDIENTE));
        cola.encolarDependencia("T2", "T3");
        cola.encolarDependencia("T3", "T1");

        assertThrows(
                ContractException.class,
                cola::replayRequests,
                "debe rechazar la arista T3->T1 por formar ciclo"
        );

        assertEquals(2, cola.totalReversionLifo(), "revierte los 2 cambios parciales del lote");
        assertEquals("EDGE:T2->T3", cola.getReversionLifo(0), "primero deshace la ultima arista (LIFO)");
        assertEquals("TASK:T3", cola.getReversionLifo(1), "luego deshace la tarea T3 (LIFO)");
        assertEquals(2, cola.totalTareas(), "conserva solo T1 y T2");
        assertEquals(1, cola.totalAristas(), "conserva solo T1->T2");
        assertTrue(cola.existeArista("T1", "T2"), "estado previo observable intacto");
        assertTrue(!cola.existeTarea("T3"), "T3 revertida");
    }

    private static void dequeSobreDLListDebeOperarEnAmbosExtremos() {
        Deque<String> deque = new DLList<>();
        deque.addLast("T2");
        deque.addFirst("T1");
        deque.addLast("T3");

        assertEquals("T1", deque.removeFirst(), "retira por el frente en O(1)");
        assertEquals("T3", deque.removeLast(), "retira por el final en O(1)");
        assertEquals("T2", deque.peekFirst(), "queda T2 en el extremo");
    }
}