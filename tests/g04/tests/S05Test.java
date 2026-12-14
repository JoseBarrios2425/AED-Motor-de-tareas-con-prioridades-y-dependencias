package g04.tests;

import g04.ds.BinarySearchTree;
import g04.ds.DynamicArray;
import g04.ds.TicketOrder;
import g04.model.Status;
import g04.model.Task;

import static g04.tests.TestAssert.*;

public class S05Test {

    public static void main(String[] args) {
        testAusenteHojaYNodoUnario();
        testDosHijosYRaiz();
        System.out.println("[OK] S05Test: 2/2 pruebas pasaron.");
    }

    private static void testAusenteHojaYNodoUnario() {
        TicketOrder orden = new TicketOrder();
        int[] ids = {40, 20, 60, 10, 50, 70, 55};
        for (int id : ids) {
            orden.registrarTicket(id, new Task("T" + id, 1, Status.PENDIENTE));
        }

        assertTrue(!orden.removeTicket(99), "id ausente devuelve false");
        assertEquals(7, orden.totalTickets(), "n no cambia con id ausente");

        assertTrue(orden.removeTicket(10), "elimina hoja 10");
        assertNull(orden.findTicket(10), "hoja 10 ya no existe");
        assertEquals(6, orden.totalTickets(), "n baja a 6 tras hoja");
        assertTrue(orden.verificarOraculo(), "invariantes validos tras hoja");

        assertTrue(orden.removeTicket(50), "elimina nodo unario 50");
        assertNull(orden.findTicket(50), "nodo 50 ya no existe");
        assertEquals(5, orden.totalTickets(), "n baja a 5 tras nodo unario");
        assertEquals(60, orden.getBst().getRoot().right.left.parent.x, "hijo 55 apunta al padre 60");
        assertTrue(orden.verificarOraculo(), "invariantes validos tras nodo unario");
    }

    private static void testDosHijosYRaiz() {
        TicketOrder orden = new TicketOrder();
        int[] ids = {40, 20, 60, 10, 30, 50, 70, 55};
        for (int id : ids) {
            orden.registrarTicket(id, new Task("T" + id, 1, Status.PENDIENTE));
        }

        assertTrue(orden.removeTicket(60), "elimina nodo 60 con dos hijos");
        assertNull(orden.findTicket(60), "nodo 60 eliminado");
        assertEquals(7, orden.totalTickets(), "n baja una sola vez a 7");
        assertEquals(70, orden.getBst().getRoot().right.x, "sucesor 70 ocupa el lugar de 60");
        assertTrue(orden.verificarOraculo(), "invariantes validos tras nodo con dos hijos");

        assertTrue(orden.removeTicket(40), "elimina raiz 40 con dos hijos");
        assertNull(orden.findTicket(40), "raiz anterior 40 eliminada");
        assertEquals(6, orden.totalTickets(), "n baja una sola vez a 6");

        BinarySearchTree.Node nuevaRaiz = orden.getBst().getRoot();
        assertEquals(50, nuevaRaiz.x, "sucesor 50 es la nueva raiz");
        assertEquals("T50", nuevaRaiz.ticket.getId(), "ticket de la nueva raiz corresponde al sucesor");
        assertNull(nuevaRaiz.parent, "parent de la raiz es null");
        assertEquals(50, nuevaRaiz.left.parent.x, "hijo izquierdo apunta a nueva raiz");
        assertEquals(50, nuevaRaiz.right.parent.x, "hijo derecho apunta a nueva raiz");
        assertTrue(orden.verificarOraculo(), "invariantes validos tras eliminar raiz");

        DynamicArray<Task> lista = orden.listarPorId();
        assertEquals(6, lista.size(), "inorder lista los 6 tickets restantes");
        assertEquals("T50", lista.get(3).getId(), "sucesor aparece una sola vez en inorder");
    }
}