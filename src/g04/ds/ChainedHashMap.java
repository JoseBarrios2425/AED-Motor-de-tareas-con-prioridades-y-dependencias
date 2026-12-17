package g04.ds;

import g04.model.ContractException;

public class ChainedHashMap<K, V> {

    private static final int W = 32;
    private static final int Z = 0x9E3779B9;

    private static class Node<K, V> {
        final K key;
        V value;
        Node<K, V> next;

        Node(K key, V value, Node<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Node<K, V>[] buckets;
    private int d;
    private int size;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public ChainedHashMap(int capacity) {
        if (capacity <= 0) {
            throw new ContractException("La capacidad debe ser positiva");
        }
        this.d = dimensionFor(capacity - 1);
        this.buckets = new Node[1 << d];
    }

    private static int dimensionFor(int n) {
        int dim = 1;
        while ((1L << dim) <= n) {
            dim++;
        }
        return dim;
    }

    private int hash(Object key) {
        return (Z * key.hashCode()) >>> (W - d);
    }

    private Node<K, V> findNode(Object key) {
        if (key == null) {
            return null;
        }
        Node<K, V> current = buckets[hash(key)];
        while (current != null) {
            if (current.key.equals(key)) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    public V get(Object key) {
        Node<K, V> node = findNode(key);
        return node == null ? null : node.value;
    }

    public boolean containsKey(Object key) {
        return findNode(key) != null;
    }

    public V put(K key, V value) {
        if (key == null) {
            throw new ContractException("La clave no puede ser nula");
        }
        Node<K, V> existing = findNode(key);
        if (existing != null) {
            V previous = existing.value;
            existing.value = value;
            return previous;
        }
        if (size + 1 > buckets.length) {
            resize();
        }
        int j = hash(key);
        buckets[j] = new Node<>(key, value, buckets[j]);
        size++;
        return null;
    }

    public int size() {
        return size;
    }

    public Object[] keys() {
        Object[] result = new Object[size];
        int index = 0;
        for (int i = 0; i < buckets.length; i++) {
            Node<K, V> current = buckets[i];
            while (current != null) {
                result[index++] = current.key;
                current = current.next;
            }
        }
        return result;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void resize() {
        if (size >= (1 << 30)) {
            throw new ContractException("Capacidad maxima excedida");
        }
        int newD = dimensionFor(size);
        Node<K, V>[] newer = new Node[1 << newD];
        for (int i = 0; i < buckets.length; i++) {
            Node<K, V> current = buckets[i];
            while (current != null) {
                int j = (Z * current.key.hashCode()) >>> (W - newD);
                newer[j] = new Node<>(current.key, current.value, newer[j]);
                current = current.next;
            }
        }
        d = newD;
        buckets = newer;
    }
}
