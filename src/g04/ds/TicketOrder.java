package g04.ds;
import g04.model.Task;
public class TicketOrder {
    private final BinarySearchTree bst = new BinarySearchTree();

    public boolean registrarTicket(int id, Task ticket) {
        return bst.add(id, ticket);
    }

    public Task findTicket(int id) {
        return bst.get(id);
    }

    //SEMANA 5
    public boolean removeTicket(int id) {
        return bst.remove(id);
    }

    public DynamicArray<Task> listarPorId() {
        return bst.inorder();
    }

    public int totalTickets() {
        return bst.size();
    }

    public int altura() {
        return bst.height();
    }

    public boolean verificarOraculo() {
        return bst.verificarInvariantes();
    }

    public BinarySearchTree getBst() {
        return bst;
    }
}
