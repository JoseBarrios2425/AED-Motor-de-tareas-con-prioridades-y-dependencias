package g04.tests;

import g04.ds.BalancedTickets;
import g04.ds.DynamicArray;
import g04.model.Status;
import g04.model.Task;

import static g04.tests.TestAssert.*;

public class S06Test {

    public static void main(String[] args) {
        testCuatroRotacionesLLRRLRRL();
        testCuatroOrdenesDeImportacionYClavesRepetidas();
        System.out.println("[OK] S06Test: 2/2 pruebas pasaron.");
    }

    private static void testCuatroRotacionesLLRRLRRL() {
        int[][] secuencias = {
                {30, 20, 10},
                {10, 20, 30},
                {30, 10, 20},
                {10, 30, 20}
        };

        for (int[] ids : secuencias) {
            BalancedTickets indice = new BalancedTickets();
            Task[] tickets = crearTickets(ids);
            indice.indexTickets(ids, tickets);

            assertEquals(20, indice.getAvl().getRoot().x, "la raiz tras rotar debe ser 20");
            assertEquals(2, indice.alturaAlmacenada(), "altura almacenada debe ser 2");
            assertEquals(indice.alturaAlmacenada(), indice.alturaReal(), "altura almacenada coincide con altura real");
            assertTrue(indice.verificarOraculo(), "alturas y |factor| <= 1 validos");
        }
    }

    private static void testCuatroOrdenesDeImportacionYClavesRepetidas() {
        int[][] ordenes = {
                {10, 20, 30, 40, 50, 60, 70},
                {70, 60, 50, 40, 30, 20, 10},
                {40, 20, 60, 10, 30, 50, 70},
                {10, 70, 20, 60, 30, 50, 40}
        };

        DynamicArray<Task> esperado = null;

        for (int[] lote : ordenes) {
            BalancedTickets indice = new BalancedTickets();
            int nuevos = indice.indexTickets(lote, crearTickets(lote));
            int repetidos = indice.indexTickets(new int[] {20, 50}, crearTickets(new int[] {20, 50}));

            assertEquals(7, nuevos, "importa los 7 tickets del corte");
            assertEquals(0, repetidos, "ignora claves repetidas");
            assertEquals(7, indice.totalTickets(), "n debe mantenerse en 7");
            assertTrue(indice.alturaAlmacenada() <= 4, "altura AVL para 7 nodos debe ser <= 4");
            assertEquals(indice.alturaAlmacenada(), indice.alturaReal(), "altura real coincide");
            assertEquals("T40", indice.findTicket(40).getId(), "consulta id existente");
            assertNull(indice.findTicket(99), "consulta id ausente");
            assertTrue(indice.verificarOraculo(), "auditoria local valida");

            if (esperado == null) {
                esperado = indice.listarPorId();
            } else {
                DynamicArray<Task> actual = indice.listarPorId();
                for (int i = 0; i < 7; i++) {
                    assertEquals(esperado.get(i).getId(), actual.get(i).getId(), "mismo orden inorder");
                }
            }
        }

        BalancedTickets corrupto = new BalancedTickets();
        corrupto.indexTickets(new int[] {20, 10, 30}, crearTickets(new int[] {20, 10, 30}));
        corrupto.getAvl().getRoot().height = 9;
        assertTrue(!corrupto.verificarOraculo(), "el verificador detecta altura almacenada corrupta");
    }

    private static Task[] crearTickets(int[] ids) {
        Task[] tickets = new Task[ids.length];
        for (int i = 0; i < ids.length; i++) {
            tickets[i] = new Task("T" + ids[i], 1, Status.PENDIENTE);
        }
        return tickets;
    }
}