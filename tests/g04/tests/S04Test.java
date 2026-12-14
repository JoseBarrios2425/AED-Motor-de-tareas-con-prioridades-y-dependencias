package g04.tests;

import g04.ds.BinarySearchTree;
import g04.ds.DynamicArray;
import g04.ds.TicketOrder;
import g04.model.Status;
import g04.model.Task;

import static g04.tests.TestAssert.*;

public class S04Test {

    public static void main(String[] args) {
        testIdsCrecientesVsPermutadosYAltura();
        testBusquedaAusenteYClaveDuplicada();
        testOraculoDetectaViolacionDeOrdenGlobal();
        System.out.println("[OK] S04Test: 3/3 pruebas pasaron.");
    }

    private static void testIdsCrecientesVsPermutadosYAltura() {
        TicketOrder creciente = new TicketOrder();
        int[] idsCrecientes = {10, 20, 30, 40, 50};
        for (int id : idsCrecientes) {
            creciente.registrarTicket(id, new Task("T" + id, 1, Status.PENDIENTE));
        }

        TicketOrder permutado = new TicketOrder();
        int[] idsPermutados = {30, 10, 40, 20, 50};
        for (int id : idsPermutados) {
            permutado.registrarTicket(id, new Task("T" + id, 1, Status.PENDIENTE));
        }

        DynamicArray<Task> listaCreciente = creciente.listarPorId();
        DynamicArray<Task> listaPermutada = permutado.listarPorId();

        assertEquals(5, creciente.totalTickets(), "n debe ser 5");
        assertEquals(4, creciente.altura(), "alta creciente genera altura n-1 = 4");
        assertEquals(2, permutado.altura(), "alta permutada reduce altura a 2");
        assertEquals(30, permutado.getBst().getRoot().x, "raiz debe ser 30");
        assertEquals(30, permutado.getBst().getRoot().left.parent.x, "parent del hijo izquierdo apunta a raiz");
        assertTrue(creciente.verificarOraculo(), "invariantes validos en alta creciente");
        assertTrue(permutado.verificarOraculo(), "invariantes validos en alta permutada");

        for (int i = 0; i < 5; i++) {
            assertEquals(listaCreciente.get(i).getId(), listaPermutada.get(i).getId(), "inorder identico");
        }
    }

    private static void testBusquedaAusenteYClaveDuplicada() {
        TicketOrder orden = new TicketOrder();
        Task t20 = new Task("T20", 1, Status.PENDIENTE);
        orden.registrarTicket(20, t20);
        orden.registrarTicket(10, new Task("T10", 1, Status.PENDIENTE));
        orden.registrarTicket(30, new Task("T30", 1, Status.PENDIENTE));

        assertEquals(t20, orden.findTicket(20), "findTicket encuentra el ticket 20");
        assertNull(orden.findTicket(25), "id ausente entre presentes devuelve null");
        assertTrue(!orden.registrarTicket(20, new Task("DUP", 2, Status.PENDIENTE)), "rechaza clave duplicada");
        assertEquals(3, orden.totalTickets(), "n no cambia tras clave duplicada");
    }

    private static void testOraculoDetectaViolacionDeOrdenGlobal() {
        TicketOrder orden = new TicketOrder();
        orden.registrarTicket(20, new Task("T20", 1, Status.PENDIENTE));
        orden.registrarTicket(10, new Task("T10", 1, Status.PENDIENTE));
        orden.registrarTicket(15, new Task("T15", 1, Status.PENDIENTE));

        BinarySearchTree.Node nodo15 = orden.getBst().getRoot().left.right;
        nodo15.x = 25;

        assertTrue(!orden.verificarOraculo(), "el oraculo debe detectar violacion de orden global");
    }
}