package g04.ds;

public interface Deque<T> {
    int size();
    void addFirst(T x);
    void addLast(T x);
    T removeFirst();
    T removeLast();
    T peekFirst();
    T peekLast();
}