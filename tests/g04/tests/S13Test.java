package g04.tests;

import g04.ds.TaskEngine;
import g04.ds.TaskEngine.Transition;
import g04.model.ContractException;
import g04.model.Status;
import g04.model.Task;

import static g04.tests.TestAssert.*;

public class S13Test {

    public static void main(String[] args) {
        testFinalizarPrerrequisitoYAtenderEmpatada();
        testCancelarPrerrequisitoActivoYOperacionInvalida();
        System.out.println("[OK] S13Test: 2/2 pruebas pasaron.");
    }

    private static void testFinalizarPrerrequisitoYAtenderEmpatada() {
        Task[] tasks = {
                new Task("T1", 2, Status.PENDIENTE),
                new Task("T2", 1, Status.PENDIENTE),
                new Task("T3", 1, Status.PENDIENTE),
                new Task("T4", 3, Status.PENDIENTE)
        };
        int[][] deps = {{1, 0}, {2, 0}}; // T2 y T3 dependen de T1

        TaskEngine engine = new TaskEngine(tasks, deps);
        assertEquals(0, engine.revision(), "revision inicial 0");
        assertEquals(Status.LISTA, engine.statusOf("T1"), "T1 inicia LISTA");
        assertEquals(Status.PENDIENTE, engine.statusOf("T2"), "T2 inicia PENDIENTE");
        assertEquals("T1", engine.peekNext().getId(), "T1 es siguiente candidata");
        assertTrue(engine.verifyInvariants(), "invariantes iniciales validos");

        engine.commitTransition("T1", Transition.FINALIZAR);
        assertEquals(1, engine.revision(), "revision avanza a 1");
        assertEquals(Status.FINALIZADA, engine.statusOf("T1"), "T1 finalizada");
        assertEquals(0, engine.orderOf("T1"), "orden asignado a T1");
        assertEquals(Status.LISTA, engine.statusOf("T2"), "T2 desbloqueada");
        assertEquals(Status.LISTA, engine.statusOf("T3"), "T3 desbloqueada");
        assertEquals(0, engine.countOf(Status.PENDIENTE), "0 pendientes");
        assertEquals(3, engine.countOf(Status.LISTA), "3 listas");
        assertEquals(1, engine.countOf(Status.FINALIZADA), "1 finalizada");
        assertTrue(engine.isFinishedSynced("T1"), "finalizacion sincronizada en Sets");
        assertTrue(engine.verifyInvariants(), "invariantes tras finalizar prerrequisito");

        Task atendida = engine.attendNext();
        assertEquals("T2", atendida.getId(), "desempate por menor id entre T2 y T3");
        assertEquals(2, engine.revision(), "revision avanza a 2");
        assertEquals(1, engine.orderOf("T2"), "orden asignado a T2");
        assertEquals("T3", engine.peekNext().getId(), "T3 queda como siguiente");
        assertEquals(2, engine.finishedCountHash(), "2 finalizadas en hash Set");
        assertEquals(2, engine.finishedCountAvl(), "2 finalizadas en AVL Set");
        assertTrue(engine.verifyInvariants(), "invariantes tras atender empatada");
    }

    private static void testCancelarPrerrequisitoActivoYOperacionInvalida() {
        Task[] tasks = {
                new Task("T1", 2, Status.PENDIENTE),
                new Task("T2", 1, Status.PENDIENTE),
                new Task("T3", 1, Status.PENDIENTE)
        };
        int[][] deps = {{1, 0}}; // T2 depende de T1; T3 es hoja

        TaskEngine engine = new TaskEngine(tasks, deps);

        assertThrows(
                ContractException.class,
                () -> engine.commitTransition("T1", Transition.CANCELAR),
                "rechaza cancelar prerrequisito activo"
        );
        verificarEstadoIntacto(engine, 0, "T3");

        assertThrows(
                ContractException.class,
                () -> engine.commitTransition("T2", Transition.FINALIZAR),
                "rechaza finalizar tarea con prerrequisito pendiente"
        );
        verificarEstadoIntacto(engine, 0, "T3");

        assertThrows(
                ContractException.class,
                () -> engine.commitTransition("T99", Transition.CANCELAR),
                "rechaza id inexistente"
        );
        verificarEstadoIntacto(engine, 0, "T3");

        // Cancelar hoja si es valido y se omite al atender
        engine.commitTransition("T3", Transition.CANCELAR);
        assertEquals(1, engine.revision(), "revision avanza al cancelar hoja");
        assertTrue(engine.isCanceled("T3"), "T3 marcada como cancelada");
        assertEquals("T1", engine.peekNext().getId(), "peekNext omite T3 cancelada");
        assertTrue(engine.verifyInvariants(), "invariantes tras cancelar hoja");

        assertEquals("T1", engine.attendNext().getId(), "atiende T1 y desbloquea T2");
        assertEquals(2, engine.revision(), "revision avanza a 2");
        assertEquals("T2", engine.peekNext().getId(), "T2 queda lista");

        assertThrows(
                ContractException.class,
                () -> engine.commitTransition("T1", Transition.FINALIZAR),
                "rechaza volver a finalizar T1"
        );
        assertEquals(2, engine.revision(), "revision no cambia tras rechazo");
        assertTrue(engine.verifyInvariants(), "invariantes intactos tras rechazo");
    }

    private static void verificarEstadoIntacto(TaskEngine engine, int revEsperada, String nextEsperado) {
        assertEquals(revEsperada, engine.revision(), "revision conservada");
        assertEquals(Status.LISTA, engine.statusOf("T1"), "T1 sigue LISTA");
        assertEquals(Status.PENDIENTE, engine.statusOf("T2"), "T2 sigue PENDIENTE");
        assertEquals(Status.LISTA, engine.statusOf("T3"), "T3 sigue LISTA");
        assertTrue(!engine.isCanceled("T1"), "T1 no cancelada");
        assertEquals(-1, engine.orderOf("T2"), "T2 sin orden asignado");
        assertEquals(1, engine.countOf(Status.PENDIENTE), "conteo PENDIENTE intacto");
        assertEquals(2, engine.countOf(Status.LISTA), "conteo LISTA intacto");
        assertEquals(0, engine.countOf(Status.FINALIZADA), "conteo FINALIZADA intacto");
        assertEquals(0, engine.finishedCountHash(), "hash Set vacio");
        assertEquals(0, engine.finishedCountAvl(), "AVL Set vacio");
        assertEquals(nextEsperado, engine.peekNext().getId(), "vista ready intacta");
        assertTrue(engine.verifyInvariants(), "todos los invariantes conservados");
    }
}
