package g04.ds;

/**
 * Pila LIFO
 * Operaciones push, pop y peek en O(1).
 */
public class LinkedStack<T> {

    private static class Node<T> {
        T x;
        Node<T> next;

        Node(T x) {
            this.x = x;
        }
    }

    private Node<T> head;
    private int n;

    public int size() {
        return n;
    }

    public boolean isEmpty() {
        return n == 0;
    }

    public T push(T x) {
        Node<T> u = new Node<>(x);
        u.next = head;
        head = u;
        n++;
        return x;
    }

    public T pop() {
        if (n == 0) {
            return null;
        }
        T x = head.x;
        head = head.next;
        n--;
        return x;
    }

    public T peek() {
        return (n == 0) ? null : head.x;
    }
}