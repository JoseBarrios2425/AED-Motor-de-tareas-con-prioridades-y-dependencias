package g04.ds;

/**
 * Cola FIFO, arreglo circular.
 */
public class ArrayQueue<T> {

    private static final int CAPACIDAD_INICIAL = 4;

    private T[] a;
    private int j;
    private int n;
    private int redimensionamientos;

    @SuppressWarnings("unchecked")
    public ArrayQueue() {
        this.a = (T[]) new Object[CAPACIDAD_INICIAL];
        this.j = 0;
        this.n = 0;
    }

    public int size() {
        return n;
    }

    public boolean isEmpty() {
        return n == 0;
    }

    public int capacity() {
        return a.length;
    }

    public int frontIndex() {
        return j;
    }

    public int getRedimensionamientos() {
        return redimensionamientos;
    }

    public int physicalIndex(int k) {
        if (k < 0 || k >= n) {
            throw new IndexOutOfBoundsException("indice logico fuera de rango: " + k + ", n=" + n);
        }
        return (j + k) % a.length;
    }

    public T get(int k) {
        return a[physicalIndex(k)];
    }

    public boolean add(T x) {
        if (n + 1 > a.length) {
            resize();
        }
        a[(j + n) % a.length] = x;
        n++;
        return true;
    }

    public T remove() {
        if (n == 0) {
            return null;
        }
        T x = a[j];
        a[j] = null;
        j = (j + 1) % a.length;
        n--;
        return x;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        T[] b = (T[]) new Object[Math.max(1, n * 2)];
        for (int k = 0; k < n; k++) {
            b[k] = a[(j + k) % a.length];
        }
        a = b;
        j = 0;
        redimensionamientos++;
    }
}
