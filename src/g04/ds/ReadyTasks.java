package g04.ds;

import g04.model.ContractException;
import g04.model.Status;
import g04.model.Task;

public class ReadyTasks {

    private final MinHeap heap;
    private final DynamicArray<String> canceladas = new DynamicArray<>();

    public ReadyTasks() {
        this.heap = new MinHeap();
    }

    public ReadyTasks(Task[] loteInicial) {
        this.heap = new MinHeap(loteInicial);
    }

    public void encolarLista(Task tarea) {
        heap.add(tarea);
    }

    public void cancelarCandidata(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new ContractException("El id a cancelar no puede ser vacio");
        }
        if (!estaCancelada(id)) {
            canceladas.add(id);
        }
    }

    public boolean esElegible(Task tarea) {
        if (tarea == null) {
            return false;
        }
        return tarea.getStatus() == Status.PENDIENTE && !estaCancelada(tarea.getId());
    }

    public Task peekNext() {
        while (!heap.isEmpty() && !esElegible(heap.peek())) {
            heap.remove();
        }
        return heap.peek();
    }

    public Task takeNext() {
        while (!heap.isEmpty()) {
            Task candidata = heap.remove();
            if (esElegible(candidata)) {
                return candidata;
            }
        }
        return null;
    }

    public int size() {
        return heap.size();
    }

    public int comparacionesConstruccion() {
        return heap.getComparaciones();
    }

    public boolean verificarOraculo() {
        return heap.verificarInvarianteHeap();
    }

    public MinHeap getHeap() {
        return heap;
    }

    private boolean estaCancelada(String id) {
        for (int i = 0; i < canceladas.size(); i++) {
            if (canceladas.get(i).equals(id)) {
                return true;
            }
        }
        return false;
    }
}