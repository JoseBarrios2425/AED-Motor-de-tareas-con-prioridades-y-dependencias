package g04.tests;

import g04.ds.DynamicArray;
import g04.ds.TaskLedger;
import g04.model.ContractException;
import g04.model.Status;
import g04.model.Task;

import static g04.tests.TestAssert.*;

public class S01Test {

    public static void main(String[] args) {
        debeDuplicarCapacidadAlSuperarLimite();
        debeLanzarExcepcionConIndiceInvalido();
        debeAgregarYConsultarTareaTrasRedimensionar();
        debeDevolverNullCuandoTareaNoExiste();
        debeDesempatarPorIdCuandoPrioridadEsIgual();
        debeRechazarEstadoListaEnCsvInicial();
        System.out.println("[OK] S01Test: 6/6 pruebas pasaron.");
    }

    private static void debeDuplicarCapacidadAlSuperarLimite() {
        // Arrange
        DynamicArray<String> arreglo = new DynamicArray<>(2);
        arreglo.add("A");
        arreglo.add("B");

        // Act
        arreglo.add("C");

        // Assert
        assertEquals(3, arreglo.size(), "tamano tras agregar");
        assertEquals(4, arreglo.capacity(), "capacidad duplicada 2x");
        assertEquals(1, arreglo.getContador(), "cantidad de resizes");
        assertEquals("C", arreglo.get(2), "elemento nuevo accesible");
    }

    private static void debeLanzarExcepcionConIndiceInvalido() {
        // Arrange
        DynamicArray<Integer> arreglo = new DynamicArray<>(2);
        arreglo.add(10);

        // Act & Assert
        assertThrows(
                IndexOutOfBoundsException.class,
                () -> arreglo.get(5),
                "acceso fuera de rango"
        );
    }

    private static void debeAgregarYConsultarTareaTrasRedimensionar() {
        // Arrange
        TaskLedger ledger = new TaskLedger(2);
        ledger.appendTask(new Task("T1", 1, Status.PENDIENTE));
        ledger.appendTask(new Task("T2", 2, Status.PENDIENTE));
        Task tareaNueva = new Task("T3", 1, Status.FINALIZADA);

        // Act
        int indice = ledger.appendTask(tareaNueva);
        Task encontrada = ledger.findByIdLinear("T3");

        // Assert
        assertEquals(2, indice, "indice asignado a T3");
        assertEquals(4, ledger.capacity(), "capacidad redimensionada");
        assertEquals(tareaNueva, encontrada, "T3 consultable inmediatamente");
    }

    private static void debeDevolverNullCuandoTareaNoExiste() {
        // Arrange
        TaskLedger ledger = new TaskLedger(2);
        ledger.appendTask(new Task("T1", 1, Status.PENDIENTE));

        // Act
        Task resultado = ledger.findByIdLinear("T99");

        // Assert
        assertNull(resultado, "busqueda de id inexistente");
    }

    private static void debeDesempatarPorIdCuandoPrioridadEsIgual() {
        // Arrange
        Task t2 = new Task("T2", 2, Status.PENDIENTE);
        Task t3 = new Task("T3", 2, Status.PENDIENTE);

        // Act
        int comparacion = t2.compareByPriority(t3);

        // Assert
        assertTrue(comparacion < 0, "T2 debe ir antes que T3");
    }

    private static void debeRechazarEstadoListaEnCsvInicial() {
        // Arrange
        String estadoInvalido = "lista";

        // Act & Assert
        assertThrows(
                ContractException.class,
                () -> Status.fromInitialCsv(estadoInvalido),
                "tasks.csv no debe aceptar 'lista'"
        );
    }
}