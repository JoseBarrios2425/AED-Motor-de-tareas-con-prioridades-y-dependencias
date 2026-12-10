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
        sllistDebeSoportarAddPushYPop();
        sllistDebeRestablecerTailAlVaciarYReinsertar();
        dllistDebeInsertarYRemoverEnPosicionIntermedia();
        dllistDebeRecorrerDesdeElExtremoMasCercano();
        dllistDebeLanzarExcepcionConIndiceInvalido();
        historialDebeRetirarRegistroProvisionalIntermedio();
        System.out.println("[OK] S02Test: 6/6 pruebas pasaron.");
    }

    private static void sllistDebeSoportarAddPushYPop() {
        // Arrange
        SLList<String> lista = new SLList<>();
        lista.add("T2");
        lista.add("T3");

        // Act
        lista.push("T1");
        String primero = lista.pop();
        String segundo = lista.pop();
        String tercero = lista.pop();

        // Assert
        assertEquals("T1", primero, "pop debe retirar la cabeza insertada con push");
        assertEquals("T2", segundo, "segundo elemento en orden FIFO");
        assertEquals("T3", tercero, "ultimo elemento conservado en tail");
        assertEquals(0, lista.size(), "lista vacia tras extraer todos");
    }

    private static void sllistDebeRestablecerTailAlVaciarYReinsertar() {
        // Arrange
        SLList<Integer> lista = new SLList<>();
        lista.push(10);

        // Act
        Integer extraido = lista.pop();
        Integer vacio = lista.pop();
        lista.add(20);
        lista.add(30);

        // Assert
        assertEquals(Integer.valueOf(10), extraido, "unico elemento extraido");
        assertNull(vacio, "pop en lista vacia devuelve null");
        assertEquals(2, lista.size(), "tamano tras reinsertar dos elementos");
        assertEquals(Integer.valueOf(20), lista.pop(), "head actualizado tras vaciado");
        assertEquals(Integer.valueOf(30), lista.pop(), "tail enlazado correctamente al segundo add");
    }

    private static void dllistDebeInsertarYRemoverEnPosicionIntermedia() {
        // Arrange
        DLList<String> lista = new DLList<>();
        lista.add(0, "T1");
        lista.add(1, "T3");
        lista.add(1, "T2");

        // Act
        String eliminado = lista.remove(1);

        // Assert
        assertEquals("T2", eliminado, "elemento removido en indice 1");
        assertEquals(2, lista.size(), "tamano tras remover");
        assertEquals("T1", lista.get(0), "indice 0");
        assertEquals("T3", lista.get(1), "indice 1 tras remover");
    }

    private static void dllistDebeRecorrerDesdeElExtremoMasCercano() {
        // Arrange
        DLList<Integer> lista = new DLList<>();
        for (int i = 0; i < 10; i++) {
            lista.add(lista.size(), i);
        }

        // Act
        Integer ultimo = lista.get(9);
        long pasosAlUltimo = lista.getPasosRecorrido();
        Integer penultimo = lista.get(8);
        long pasosTotales = lista.getPasosRecorrido();

        // Assert
        assertEquals(Integer.valueOf(9), ultimo, "ultimo elemento");
        assertEquals(0, pasosAlUltimo, "acceso al ultimo debe partir de dummy.prev sin saltos");
        assertEquals(Integer.valueOf(8), penultimo, "penultimo elemento");
        assertEquals(1, pasosTotales, "acceso al penultimo debe dar solo 1 salto");
    }

    private static void dllistDebeLanzarExcepcionConIndiceInvalido() {
        // Arrange
        DLList<String> lista = new DLList<>();
        lista.add(0, "T1");

        // Act & Assert
        assertThrows(
                IndexOutOfBoundsException.class,
                () -> lista.get(3),
                "get fuera de rango"
        );
    }

    private static void historialDebeRetirarRegistroProvisionalIntermedio() {
        // Arrange
        ExecutionHistory historial = new ExecutionHistory();
        Task t1 = new Task("T1", 1, Status.FINALIZADA);
        Task t2Provisional = new Task("T2", 2, Status.PENDIENTE);
        Task t3 = new Task("T3", 1, Status.FINALIZADA);
        historial.registrar(t1);
        historial.registrar(t2Provisional);
        historial.registrar(t3);

        // Act
        Task retirada = historial.dropOperation(1);

        // Assert
        assertEquals(t2Provisional, retirada, "debe retirar el registro provisional en indice 1");
        assertEquals(2, historial.size(), "tamano tras retirar provisional");
        assertEquals(t1, historial.dropOperation(0), "primer registro conservado en orden");
        assertEquals(t3, historial.dropOperation(0), "ultimo registro enlazado sin huecos");
        assertEquals(0, historial.size(), "historial vacio tras retirar los restantes");
        assertThrows(
                ContractException.class,
                () -> historial.registrar(null),
                "no debe aceptar tarea nula"
        );
    }
}
