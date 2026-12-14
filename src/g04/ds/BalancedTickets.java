package g04.ds;

import g04.model.ContractException;
import g04.model.Task;

public class BalancedTickets {

    private final AVLTree avl = new AVLTree();

    public int indexTickets(int[] ids, Task[] tickets) {
        if (ids == null || tickets == null || ids.length != tickets.length) {
            throw new ContractException("Los arreglos de ids y tickets deben coincidir");
        }
        int insertados = 0;
        for (int i = 0; i < ids.length; i++) {
            if (avl.add(ids[i], tickets[i])) {
                insertados++;
            }
        }
        return insertados;
    }

    public boolean registrarTicket(int id, Task ticket) {
        return avl.add(id, ticket);
    }

    public Task findTicket(int id) {
        return avl.get(id);
    }

    public DynamicArray<Task> listarPorId() {
        return avl.inorder();
    }

    public int totalTickets() {
        return avl.size();
    }

    public int alturaAlmacenada() {
        return avl.height();
    }

    public int alturaReal() {
        return avl.alturaReal();
    }

    public boolean verificarOraculo() {
        return avl.verificarInvariantes();
    }

    public AVLTree getAvl() {
        return avl;
    }
}
