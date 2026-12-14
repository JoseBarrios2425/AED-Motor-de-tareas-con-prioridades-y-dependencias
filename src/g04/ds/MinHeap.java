package g04.ds;

import g04.model.ContractException;
import g04.model.Task;

public class MinHeap {

    private static final int CAPACIDAD_INICIAL = 4;

    private Task[] a;
    private int n;
    private int comparaciones;

    public MinHeap() {
        this.a = new Task[CAPACIDAD_INICIAL];
        this.n = 0;
        this.comparaciones = 0;
    }

    public MinHeap(Task[] tareas) {
        if (tareas == null) {
            throw new ContractException("El arreglo inicial no puede ser nulo");
        }
        int cap = Math.max(CAPACIDAD_INICIAL, tareas.length);
        this.a = new Task[cap];
        this.n = tareas.length;
        this.comparaciones = 0;

        for (int i = 0; i < tareas.length; i++) {
            if (tareas[i] == null) {
                throw new ContractException("No se permiten tareas nulas en heapify");
            }
            this.a[i] = tareas[i];
        }

        for (int i = n / 2 - 1; i >= 0; i--) {
            trickleDown(i);
        }
    }

    private int left(int i) {
        return 2 * i + 1;
    }

    private int right(int i) {
        return 2 * i + 2;
    }

    private int parent(int i) {
        return (i - 1) / 2;
    }

    private int comparar(Task t1, Task t2) {
        comparaciones++;
        return t1.compareByPriority(t2);
    }

    private void resize(int nuevaCapacidad) {
        Task[] nuevo = new Task[nuevaCapacidad];
        for (int i = 0; i < n; i++) {
            nuevo[i] = a[i];
        }
        a = nuevo;
    }

    private void swap(int i, int j) {
        Task temp = a[i];
        a[i] = a[j];
        a[j] = temp;
    }

    private void bubbleUp(int i) {
        while (i > 0) {
            int p = parent(i);
            if (comparar(a[i], a[p]) < 0) {
                swap(i, p);
                i = p;
            } else {
                break;
            }
        }
    }

    private void trickleDown(int i) {
        while (true) {
            int menor = i;
            int l = left(i);
            int r = right(i);

            if (l < n && comparar(a[l], a[menor]) < 0) {
                menor = l;
            }
            if (r < n && comparar(a[r], a[menor]) < 0) {
                menor = r;
            }
            if (menor == i) {
                return;
            }

            swap(i, menor);
            i = menor;
        }
    }

    public void add(Task tarea) {
        if (tarea == null) {
            throw new ContractException("La tarea no puede ser nula");
        }
        if (n == a.length) {
            resize(a.length * 2);
        }
        a[n] = tarea;
        n++;
        bubbleUp(n - 1);
    }

    public Task peek() {
        return n == 0 ? null : a[0];
    }

    public Task remove() {
        if (n == 0) {
            return null;
        }
        Task min = a[0];
        n--;
        a[0] = a[n];
        a[n] = null;

        if (n > 0) {
            trickleDown(0);
        }
        if (n > 0 && a.length >= 4 * n && a.length > CAPACIDAD_INICIAL) {
            resize(a.length / 2);
        }
        return min;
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

    public int getComparaciones() {
        return comparaciones;
    }

    public Task[] toArray() {
        Task[] copia = new Task[n];
        for (int i = 0; i < n; i++) {
            copia[i] = a[i];
        }
        return copia;
    }

    public boolean verificarInvarianteHeap() {
        for (int i = 0; i < n; i++) {
            if (a[i] == null) {
                return false;
            }
            int l = left(i);
            int r = right(i);
            if (l < n && a[i].compareByPriority(a[l]) > 0) {
                return false;
            }
            if (r < n && a[i].compareByPriority(a[r]) > 0) {
                return false;
            }
        }
        for (int i = n; i < a.length; i++) {
            if (a[i] != null) {
                return false;
            }
        }
        return true;
    }
}

