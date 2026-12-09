package g04.ds;

/**
 * Arreglo dinamico generico.
 *
 * Invariantes:
 *  - arreglo != null y arreglo.length >= 1
 *  - 0 <= size <= arreglo.length.
 *  - Los elementos validos ocupan exactamente los indices [0, size - 1].
 *  - Los indices [size, arreglo.length - 1] almacenan null.
 */
public class DynamicArray<T> {

    private static final int DEFAULT_CAPACITY = 4;

    private Object[] arreglo; // Antes: a / data
    private int size;
    private long contador;
    private long auxiliar;

    public DynamicArray() {
        this(DEFAULT_CAPACITY);
    }

    public DynamicArray(int initialCapacity) {
        if (initialCapacity < 1) {
            throw new IllegalArgumentException("La capacidad inicial debe ser >= 1: " + initialCapacity);
        }
        this.arreglo = new Object[initialCapacity];
        this.size = 0;
        this.contador = 0;
        this.auxiliar = 0;
    }

    /**
     * Agrega un elemento al final. Costo amortizado O(1); O(n) en redimensionado 2x.
     */
    public void add(T item) {
        if (size == arreglo.length) {
            resize(arreglo.length * 2);
        }
        arreglo[size] = item;
        size++;
    }

    @SuppressWarnings("unchecked")
    public T get(int index) {
        checkBounds(index);
        return (T) arreglo[index];
    }

    @SuppressWarnings("unchecked")
    public T set(int index, T item) {
        checkBounds(index);
        T elementoAnterior = (T) arreglo[index];
        arreglo[index] = item;
        return elementoAnterior;
    }

    /**
     * Retira y devuelve el ultimo elemento en O(1).
     */
    @SuppressWarnings("unchecked")
    public T removeLast() {
        if (size == 0) {
            throw new IllegalStateException("El arreglo dinamico esta vacio");
        }
        size--;
        T remove = (T) arreglo[size];
        arreglo[size] = null;
        return remove;
    }

    /**
     * Retira el elemento en 'index' preservando el orden relativo de los demas. Costo O(n).
     */
    @SuppressWarnings("unchecked")
    public T removeAt(int index) {
        checkBounds(index);
        T remove = (T) arreglo[index];
        for (int i = index; i < size - 1; i++) {
            arreglo[i] = arreglo[i + 1];
        }
        size--;
        arreglo[size] = null;
        return remove;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return arreglo.length;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public long getContador() {
        return contador;
    }

    public long getAuxiliar() {
        return auxiliar;
    }

    private void resize(int newCapacity) {
        Object[] b = new Object[newCapacity]; // Antes: next
        for (int i = 0; i < size; i++) {
            b[i] = arreglo[i];
        }
        auxiliar += size;
        contador++;
        arreglo = b;
    }

    private void checkBounds(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Indice fuera de rango: " + index + " (size=" + size + ")");
        }
    }
}