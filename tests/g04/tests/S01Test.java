package g04.tests;

import g04.ds.DynamicArray;
import g04.ds.TaskLedger;
import g04.model.ContractException;
import g04.model.Status;
import g04.model.Task;

import static g04.tests.TestAssert.*;

public class S01Test {

    public static void main(String[] args) {
        testArregloDinamicoCapacidadYTamano();
        testAppendTaskAlLlenarCapacidadYConsulta();
        testContratosEIndicesInvalidos();
        System.out.println("[OK] S01Test: 3/3 pruebas pasaron.");
    }

    private static void testArregloDinamicoCapacidadYTamano() {
        // Arrange
        DynamicArray<String> arreglo = new DynamicArray<>(2);
        assertTrue(arreglo.size() >= 0 && arreglo.size() <= arreglo.capacity(), "invariante inicial");
        arreglo.add("A");
        arreglo.add("B");
        assertEquals(2, arreglo.size(), "tamano al llenar capacidad");
        assertEquals(2, arreglo.capacity(), "capacidad aun no crece");

        // Act
        arreglo.add("C");

        // Assert
        assertEquals(3, arreglo.size(), "tamano tras superar capacidad");
        assertEquals(4, arreglo.capacity(), "capacidad duplicada 2x");
        assertEquals(1, arreglo.getContador(), "un solo redimensionamiento");
        assertEquals("A", arreglo.get(0), "conserva indice 0 al crecer");
        assertEquals("C", arreglo.get(2), "nuevo elemento accesible");
    }

    private static void testAppendTaskAlLlenarCapacidadYConsulta() {
        // Arrange
        TaskLedger ledger = new TaskLedger(2);
        Task t1 = new Task("T1", 1, Status.PENDIENTE);
        Task t2 = new Task("T2", 2, Status.FINALIZADA);
        Task t3 = new Task("T3", 1, Status.PENDIENTE);
        assertEquals(0, ledger.appendTask(t1), "indice logico de T1");
        assertEquals(1, ledger.appendTask(t2), "indice logico de T2");
        assertEquals(2, ledger.capacity(), "capacidad llena antes de T3");

        // Act
        int indiceT3 = ledger.appendTask(t3);
        Task encontrada = ledger.findByIdLinear("T3");

        // Assert
        assertEquals(2, indiceT3, "indice asignado tras crecer");
        assertEquals(4, ledger.capacity(), "capacidad crece al doble");
        assertEquals(t3, encontrada, "T3 se puede consultar justo despues de llenar capacidad");
        assertEquals(Status.PENDIENTE, ledger.findByIdLinear("T1").getStatus(), "preserva estado de T1");
        assertEquals(Status.FINALIZADA, ledger.findByIdLinear("T2").getStatus(), "preserva estado de T2");
        assertNull(ledger.findByIdLinear("T99"), "id ausente devuelve null");
    }

    private static void testContratosEIndicesInvalidos() {
        // Arrange
        DynamicArray<String> arreglo = new DynamicArray<>(2);
        arreglo.add("T1");

        // Act & Assert
        assertThrows(
                IndexOutOfBoundsException.class,
                () -> arreglo.get(4),
                "acceso fuera de rango"
        );

        assertThrows(
                ContractException.class,
                () -> Status.fromInitialCsv("lista"),
                "no acepta estado lista en carga inicial"
        );
    }
}