package g04.ds;

import g04.model.ContractException;

public class ChainedHashSet<T> {

    private static final int W = 32;
    private static final int Z = 0x9E3779B9;

    private static class Node<T> {
        T value;
        Node<T> next;

        Node(T value, Node<T> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<T>[] buckets;
    private int d;
    private int size;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public ChainedHashSet(int capacity) {
        if (capacity <= 0) {
            throw new ContractException("La capacidad debe ser positiva");
        }
        this.d = dimensionFor(capacity - 1);
        this.buckets = new Node[1 << d];
    }

    private static int dimensionFor(int n) {
        int d = 1;
        while ((1L << d) <= n) {
            d++;
        }
        return d;
    }

    public static double loadFactor(int size, int capacity) {
        if (capacity <= 0) {
            throw new ContractException("La capacidad debe ser positiva");
        }
        return (double) size / capacity;
    }

    public static boolean shouldGrow(int size, int capacity) {
        return loadFactor(size + 1, capacity) > 1.0;
    }

    public double loadFactor() {
        return loadFactor(size, buckets.length);
    }

    public boolean shouldGrow() {
        return shouldGrow(size, buckets.length);
    }

    public int hash(Object value) {
        return (Z * value.hashCode()) >>> (W - d);
    }

    public int size() {
        return size;
    }

    public int bucketCount() {
        return buckets.length;
    }

    public int bucketSize(int index) {
        int count = 0;
        Node<T> current = buckets[index];
        while (current != null) {
            count++;
            current = current.next;
        }
        return count;
    }

    public T find(Object value) {
        if (value == null) {
            return null;
        }
        Node<T> current = buckets[hash(value)];
        while (current != null) {
            if (current.value.equals(value)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    public boolean contains(Object value) {
        return find(value) != null;
    }

    public boolean add(T value) {
        if (value == null) {
            throw new ContractException("El valor no puede ser nulo");
        }
        if (find(value) != null) {
            return false;
        }
        if (shouldGrow()) {
            resize();
        }
        int j = hash(value);
        buckets[j] = new Node<>(value, buckets[j]);
        size++;
        return true;
    }

    public boolean remove(T value) {
        if (value == null) {
            return false;
        }
        int j = hash(value);
        Node<T> prev = null;
        Node<T> current = buckets[j];
        while (current != null) {
            if (current.value.equals(value)) {
                if (prev == null) {
                    buckets[j] = current.next;
                } else {
                    prev.next = current.next;
                }
                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void resize() {
        if (size >= (1 << 30)) {
            throw new ContractException("Capacidad maxima excedida");
        }
        int newD = dimensionFor(size);
        Node<T>[] newer = new Node[1 << newD];

        for (int i = 0; i < buckets.length; i++) {
            Node<T> current = buckets[i];
            while (current != null) {
                int j = (Z * current.value.hashCode()) >>> (W - newD);
                newer[j] = new Node<>(current.value, newer[j]);
                current = current.next;
            }
        }

        d = newD;
        buckets = newer;
    }
}