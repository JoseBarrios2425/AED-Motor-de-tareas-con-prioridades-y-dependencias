package g04.ds;

import g04.model.ContractException;
import g04.model.Task;

public class AVLTree {

    public static class Node {
        public int x;
        public Task ticket;
        public int height = 1;
        public Node left;
        public Node right;

        public Node(int x, Task ticket) {
            this.x = x;
            this.ticket = ticket;
        }
    }

    private Node root;
    private int n;

    public int size() {
        return n;
    }

    public Node getRoot() {
        return root;
    }

    public int height() {
        return height(root);
    }

    private int height(Node u) {
        return u == null ? 0 : u.height;
    }

    private int balanceFactor(Node u) {
        return u == null ? 0 : height(u.left) - height(u.right);
    }

    private void updateHeight(Node u) {
        u.height = 1 + Math.max(height(u.left), height(u.right));
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node middle = x.right;

        x.right = y;
        y.left = middle;

        updateHeight(y);
        updateHeight(x);

        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node middle = y.left;

        y.left = x;
        x.right = middle;

        updateHeight(x);
        updateHeight(y);

        return y;
    }

    private Node rebalance(Node u) {
        int bf = balanceFactor(u);
        if (bf > 1) {
            if (balanceFactor(u.left) < 0) {
                u.left = rotateLeft(u.left);
            }
            return rotateRight(u);
        }
        if (bf < -1) {
            if (balanceFactor(u.right) > 0) {
                u.right = rotateRight(u.right);
            }
            return rotateLeft(u);
        }
        return u;
    }

    public boolean contains(int x) {
        return get(x) != null;
    }

    public Task get(int x) {
        Node w = root;
        while (w != null) {
            if (x < w.x) {
                w = w.left;
            } else if (x > w.x) {
                w = w.right;
            } else {
                return w.ticket;
            }
        }
        return null;
    }

    public boolean add(int x, Task ticket) {
        if (ticket == null) {
            throw new ContractException("El ticket no puede ser nulo");
        }
        if (contains(x)) {
            return false;
        }
        root = add(root, x, ticket);
        n++;
        return true;
    }

    private Node add(Node u, int x, Task ticket) {
        if (u == null) {
            return new Node(x, ticket);
        }
        if (x < u.x) {
            u.left = add(u.left, x, ticket);
        } else if (x > u.x) {
            u.right = add(u.right, x, ticket);
        }
        updateHeight(u);
        return rebalance(u);
    }

    public DynamicArray<Task> inorder() {
        DynamicArray<Task> resultado = new DynamicArray<>();
        inorder(root, resultado);
        return resultado;
    }

    private void inorder(Node u, DynamicArray<Task> resultado) {
        if (u == null) {
            return;
        }
        inorder(u.left, resultado);
        resultado.add(u.ticket);
        inorder(u.right, resultado);
    }

    public int alturaReal() {
        return alturaReal(root);
    }

    private int alturaReal(Node u) {
        if (u == null) {
            return 0;
        }
        return 1 + Math.max(alturaReal(u.left), alturaReal(u.right));
    }

    public boolean verificarInvariantes() {
        return esAvlValido(root, null, null) && contarNodos(root) == n;
    }

    private boolean esAvlValido(Node u, Integer min, Integer max) {
        if (u == null) {
            return true;
        }
        if ((min != null && u.x <= min) || (max != null && u.x >= max)) {
            return false;
        }
        int altIzq = alturaReal(u.left);
        int altDer = alturaReal(u.right);
        int alturaCalculada = 1 + Math.max(altIzq, altDer);
        int factorReal = altIzq - altDer;

        if (u.height != alturaCalculada || Math.abs(factorReal) > 1) {
            return false;
        }
        return esAvlValido(u.left, min, u.x) && esAvlValido(u.right, u.x, max);
    }

    private int contarNodos(Node u) {
        if (u == null) {
            return 0;
        }
        return 1 + contarNodos(u.left) + contarNodos(u.right);
    }
}