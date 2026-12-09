package g04.tests;

public final class TestAssert {

    private TestAssert() {
    }

    public static void assertEquals(long esperado, long actual, String mensaje) {
        if (esperado != actual) {
            throw new AssertionError(mensaje + " | esperado=" + esperado + ", actual=" + actual);
        }
    }

    public static void assertEquals(Object esperado, Object actual, String mensaje) {
        boolean iguales = (esperado == null) ? (actual == null) : esperado.equals(actual);
        if (!iguales) {
            throw new AssertionError(mensaje + " | esperado=" + esperado + ", actual=" + actual);
        }
    }

    public static void assertTrue(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("Se esperaba true: " + mensaje);
        }
    }

    public static void assertNull(Object actual, String mensaje) {
        if (actual != null) {
            throw new AssertionError(mensaje + " | se esperaba null, actual=" + actual);
        }
    }

    public static void assertThrows(Class<? extends Throwable> tipoEsperado, Runnable accion, String mensaje) {
        try {
            accion.run();
        } catch (Throwable ex) {
            if (tipoEsperado.isInstance(ex)) {
                return;
            }
            throw new AssertionError(
                    mensaje + " | esperado=" + tipoEsperado.getSimpleName() +
                            ", actual=" + ex.getClass().getSimpleName(), ex
            );
        }
        throw new AssertionError(mensaje + " | no lanzo " + tipoEsperado.getSimpleName());
    }
}