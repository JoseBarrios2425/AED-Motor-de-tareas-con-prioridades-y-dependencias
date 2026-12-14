package g04.tests;

import g04.ds.ReadyTasks;
import g04.model.Status;
import g04.model.Task;

import static g04.tests.TestAssert.*;

public class S07Test {

    public static void main(String[] args) {
        testEmpatesCancelacionYMulticonjunto();
        testHeapifyVsAltasSucesivas();
        System.out.println("[OK] S07Test: 2/2 pruebas pasaron.");
    }

    private static void testEmpatesCancelacionYMulticonjunto() {
        ReadyTasks cola = new ReadyTasks();
        cola.encolarLista(new Task("T3", 2, Status.PENDIENTE));
        cola.encolarLista(new Task("T2", 1, Status.PENDIENTE));
        cola.encolarLista(new Task("T1", 1, Status.PENDIENTE));
        cola.encolarLista(new Task("T4", 1, Status.FINALIZADA));

        assertTrue(cola.verificarOraculo(), "invariante padre <= hijos antes de extraer");
        assertEquals("T1", cola.getHeap().peek().getId(), "desempate total ubica T1 en la raiz");

        cola.cancelarCandidata("T1");

        Task[] antes = cola.getHeap().toArray();
        Task primeraElegible = cola.takeNext();
        Task[] despues = cola.getHeap().toArray();

        assertEquals("T2", primeraElegible.getId(), "descarta T1 cancelada y extrae T2");
        assertTrue(cola.verificarOraculo(), "invariante padre <= hijos tras extraer");
        assertTrue(
                mismoMulticonjunto(antes, despues, new String[] {"T1", "T2"}),
                "multiconjunto conservado tras descartar T1 y extraer T2"
        );

        assertEquals("T3", cola.takeNext().getId(), "extrae T3 de prioridad 2 y omite T4 no pendiente");
        assertNull(cola.takeNext(), "sin mas tareas elegibles devuelve null");
    }

    private static void testHeapifyVsAltasSucesivas() {
        Task[] lote1 = {
                new Task("T07", 4, Status.PENDIENTE),
                new Task("T02", 1, Status.PENDIENTE),
                new Task("T05", 3, Status.PENDIENTE),
                new Task("T01", 1, Status.PENDIENTE),
                new Task("T06", 3, Status.PENDIENTE),
                new Task("T03", 2, Status.PENDIENTE),
                new Task("T04", 2, Status.PENDIENTE)
        };

        Task[] lote2 = {
                new Task("T07", 4, Status.PENDIENTE),
                new Task("T02", 1, Status.PENDIENTE),
                new Task("T05", 3, Status.PENDIENTE),
                new Task("T01", 1, Status.PENDIENTE),
                new Task("T06", 3, Status.PENDIENTE),
                new Task("T03", 2, Status.PENDIENTE),
                new Task("T04", 2, Status.PENDIENTE)
        };

        ReadyTasks viaHeapify = new ReadyTasks(lote1);
        int compHeapify = viaHeapify.comparacionesConstruccion();

        ReadyTasks viaAltas = new ReadyTasks();
        for (Task t : lote2) {
            viaAltas.encolarLista(t);
        }
        int compAltas = viaAltas.comparacionesConstruccion();

        assertTrue(viaHeapify.verificarOraculo(), "heapify cumple padre <= hijos");
        assertTrue(viaAltas.verificarOraculo(), "altas sucesivas cumplen padre <= hijos");
        assertTrue(
                mismoMulticonjunto(viaHeapify.getHeap().toArray(), viaAltas.getHeap().toArray(), new String[0]),
                "ambos metodos construyen el mismo multiconjunto"
        );
        assertTrue(compHeapify <= compAltas, "heapify O(n) no supera comparaciones de altas O(n log n)");

        String[] ordenEsperado = {"T01", "T02", "T03", "T04", "T05", "T06", "T07"};
        for (String idEsperado : ordenEsperado) {
            Task a = viaHeapify.takeNext();
            Task b = viaAltas.takeNext();
            assertEquals(idEsperado, a.getId(), "orden total en heapify");
            assertEquals(idEsperado, b.getId(), "orden total en altas sucesivas");
        }
    }

    private static boolean mismoMulticonjunto(Task[] antes, Task[] despues, String[] extraidos) {
        if (antes.length != despues.length + extraidos.length) {
            return false;
        }
        for (Task t : antes) {
            String id = t.getId();
            int cuentaAntes = contarId(antes, id);
            int cuentaDespues = contarId(despues, id) + contarString(extraidos, id);
            if (cuentaAntes != cuentaDespues) {
                return false;
            }
        }
        return true;
    }

    private static int contarId(Task[] arreglo, String id) {
        int c = 0;
        for (Task t : arreglo) {
            if (t.getId().equals(id)) {
                c++;
            }
        }
        return c;
    }

    private static int contarString(String[] arreglo, String id) {
        int c = 0;
        for (String s : arreglo) {
            if (s.equals(id)) {
                c++;
            }
        }
        return c;
    }
}