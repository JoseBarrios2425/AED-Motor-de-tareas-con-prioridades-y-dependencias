package g04.ds;

import g04.model.ContractException;
import g04.model.Task;

/**
 * BST(adaptacion de Semana04_BST0 - Pat Morin, ODS).
 */
public class BinarySearchTree {

    public static class Node {
        public int x;
        public Task ticket;
        public Node left;
        public Node right;
        public Node parent;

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

    private Node findLast(int x) {
        Node w = root;
        Node prev = null;

        while (w != null) {
            prev = w;
            if (x < w.x) {
                w = w.left;
            } else if (x > w.x) {
                w = w.right;
            } else {
                return w;
            }
        }
        return prev;
    }

    public boolean contains(int x) {
        Node p = findLast(x);
        return p != null && p.x == x;
    }

    public Task get(int x) {
        Node p = findLast(x);
        return (p != null && p.x == x) ? p.ticket : null;
    }

    public boolean add(int x, Task ticket) {
        if (ticket == null) {
            throw new ContractException("El ticket no puede ser nulo");
        }
        Node p = findLast(x);
        if (p != null && p.x == x) {
            return false;
        }

        Node u = new Node(x, ticket);
        if (p == null) {
            root = u;
        } else {
            u.parent = p;
            if (x < p.x) {
                p.left = u;
            } else {
                p.right = u;
            }
        }
        n++;
        return true;
    }

    private void splice(Node u) {
        Node s = (u.left != null) ? u.left : u.right;
        Node p = u.parent;

        if (u == root) {
            root = s;
            if (s != null) {
                s.parent = null;
            }
        } else {
            if (p.left == u) {
                p.left = s;
            } else {
                p.right = s;
            }
            if (s != null) {
                s.parent = p;
            }
        }
    }

    public boolean remove(int x) {
        Node u = findLast(x);
        if (u == null || u.x != x) {
            return false;
        }

        if (u.left == null || u.right == null) {
            splice(u);
        } else {
            Node w = u.right;
            while (w.left != null) {
                w = w.left;
            }
            u.x = w.x;
            u.ticket = w.ticket;
            splice(w);
        }

        n--;
        return true;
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

    public int height() {
        return height(root);
    }

    private int height(Node u) {
        if (u == null) {
            return -1;
        }
        int izq = height(u.left);
        int der = height(u.right);
        return 1 + Math.max(izq, der);
    }

    public boolean verificarInvariantes() {
        if (root != null && root.parent != null) {
            return false;
        }
        return esOrdenGlobalValido(root, null, null) && contarNodos(root) == n;
    }

    private boolean esOrdenGlobalValido(Node u, Integer min, Integer max) {
        if (u == null) {
            return true;
        }
        if ((min != null && u.x <= min) || (max != null && u.x >= max)) {
            return false;
        }
        if (u.left != null && u.left.parent != u) {
            return false;
        }
        if (u.right != null && u.right.parent != u) {
            return false;
        }
        return esOrdenGlobalValido(u.left, min, u.x)
                && esOrdenGlobalValido(u.right, u.x, max);
    }

    private int contarNodos(Node u) {
        if (u == null) {
            return 0;
        }
        return 1 + contarNodos(u.left) + contarNodos(u.right);
    }
}