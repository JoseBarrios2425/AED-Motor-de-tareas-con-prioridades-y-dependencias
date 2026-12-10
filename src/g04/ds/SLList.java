package g04.ds;
/*
 * CC-232 - Semana 2, lunes: SLList como pila y cola.
 * Adaptación didáctica de Open Data Structures, Pat Morin.
 * Invariante: n==0 implica head==null y tail==null.
 */
public class SLList<T> {

    //Caracteristicas del Nodo
    private static class Node<T>{
        T x;
        Node<T> next;
        Node(T x){ this.x = x;}
    }

    //Caracteristicas de la estructura
    private Node<T> head;
    private Node<T> tail;
    private int n;

    public int size() {
        return n;
    }

    public boolean add(T x) {
        Node<T> u = new Node<>(x);
        if (n == 0) {
            head = u;
        } else {
            tail.next = u;
        }
        tail = u;
        n++;
        return true;
    }

    public T push(T x) {
        Node<T> u = new Node<>(x);
        u.next = head;
        head = u;
        if (n == 0) {
            tail = u;
        }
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
        if (n == 0) {
            tail = null;
        }
        return x;
    }

}
