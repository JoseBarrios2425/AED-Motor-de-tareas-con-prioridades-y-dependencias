package g04.ds;
/*
 * CC-232 - Semana 2, viernes: DLList con nodo centinela.
 * Adaptación didáctica de Open Data Structures, Pat Morin.
 * Invariante: dummy.next.prev==dummy y dummy.prev.next==dummy.
 */
public class DLList<T> implements Deque<T> {

    private static class Node<T> {
        T x;
        Node<T> prev;
        Node<T> next;

        Node(T x) {
            this.x = x;
        }
    }

    private final Node<T> dummy = new Node<>(null);
    private int n;
    private long pasosRecorrido;

    public DLList() {
        dummy.next = dummy;
        dummy.prev = dummy;
    }

    public int size() {
        return n;
    }

    public long getPasosRecorrido() {
        return pasosRecorrido;
    }

    private Node<T> getNode(int i) {
        if (i < 0 || i >= n) {
            throw new IndexOutOfBoundsException("i no pertenece al rango logico");
        }
        Node<T> p;
        if (i < n / 2) {
            p = dummy.next;
            for (int j = 0; j < i; j++) {
                p = p.next;
                pasosRecorrido++;
            }
        } else {
            p = dummy.prev;
            for (int j = n - 1; j > i; j--) {
                p = p.prev;
                pasosRecorrido++;
            }
        }
        return p;
    }

    public T get(int i) {
        return getNode(i).x;
    }

    private Node<T> addBefore(Node<T> w, T x) {
        Node<T> u = new Node<>(x);
        u.prev = w.prev;
        u.next = w;
        u.next.prev = u;
        u.prev.next = u;
        n++;
        return u;
    }

    public void add(int i, T x) {
        if (i < 0 || i > n) {
            throw new IndexOutOfBoundsException("posicion=" + i + ", tamano=" + n);
        }
        addBefore(i == n ? dummy : getNode(i), x);
    }

    public T remove(int i) {
        Node<T> w = getNode(i);
        T x = w.x;
        w.prev.next = w.next;
        w.next.prev = w.prev;
        n--;
        return x;
    }

    @Override
    public void addFirst(T x) {
        addBefore(dummy.next, x);
    }

    @Override
    public void addLast(T x) {
        addBefore(dummy, x);
    }

    @Override
    public T removeFirst() {
        return (n == 0) ? null : remove(0);
    }

    @Override
    public T removeLast() {
        return (n == 0) ? null : remove(n - 1);
    }

    @Override
    public T peekFirst() {
        return (n == 0) ? null : dummy.next.x;
    }

    @Override
    public T peekLast() {
        return (n == 0) ? null : dummy.prev.x;
    }
}


