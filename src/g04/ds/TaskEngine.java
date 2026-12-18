package g04.ds;

import g04.model.ContractException;
import g04.model.Status;
import g04.model.Task;

public class TaskEngine {

    public enum Transition {
        FINALIZAR,
        CANCELAR
    }

    private final TaskLedger ledger;
    private final ChainedHashMap<String, Integer> idToIndex;
    private TaskGraph graph;
    private final MinHeap readyHeap;
    private final ChainedHashSet<String> canceledIds;
    private final TaskStats stats;
    private int revision;
    private int nextOrder;

    public TaskEngine(Task[] initialTasks, int[][] dependencies) {
        if (initialTasks == null || dependencies == null) {
            throw new ContractException("Las tareas y dependencias no pueden ser nulas");
        }
        int n = initialTasks.length;
        int hashCap = Math.max(4, n);

        this.ledger = new TaskLedger(Math.max(1, n));
        this.idToIndex = new ChainedHashMap<>(hashCap);
        this.graph = new TaskGraph(new AdjacencyListGraph(n));
        this.readyHeap = new MinHeap();
        this.canceledIds = new ChainedHashSet<>(hashCap);
        this.stats = new TaskStats(hashCap);
        this.revision = 0;
        this.nextOrder = 0;

        for (int i = 0; i < n; i++) {
            Task task = initialTasks[i];
            if (task == null) {
                throw new ContractException("No se permiten tareas nulas");
            }
            if (task.getStatus() == Status.LISTA) {
                throw new ContractException("El estado inicial no puede ser LISTA (se deriva): " + task.getId());
            }
            if (idToIndex.containsKey(task.getId())) {
                throw new ContractException("Id duplicado en catalogo: " + task.getId());
            }
            ledger.appendTask(task);
            idToIndex.put(task.getId(), i);
        }

        for (int i = 0; i < dependencies.length; i++) {
            int[] edge = dependencies[i];
            if (edge == null || edge.length != 2) {
                throw new ContractException("Dependencia invalida en posicion " + i);
            }
            if (edge[0] < 0 || edge[0] >= n || edge[1] < 0 || edge[1] >= n) {
                throw new ContractException("Indice de dependencia fuera de rango");
            }
            graph.addEdge(edge[0], edge[1]); // edge[0] depende de edge[1]
        }

        if (graph.checkCycles()) {
            throw new ContractException("Se detectaron dependencias ciclicas");
        }

        for (int i = 0; i < n; i++) {
            Task task = ledger.getTask(i);
            if (task.getStatus() == Status.FINALIZADA) {
                if (!allPrerequisitesDone(i)) {
                    throw new ContractException("Tarea finalizada con prerrequisitos pendientes: " + task.getId());
                }
                stats.finalizeTask(task.getId());
            }
        }

        for (int i = 0; i < n; i++) {
            Task task = ledger.getTask(i);
            if (task.getStatus() == Status.PENDIENTE) {
                if (allPrerequisitesDone(i)) {
                    task.setStatus(Status.LISTA);
                    stats.updateStatus(task.getId(), Status.LISTA.name());
                    readyHeap.add(task);
                } else {
                    stats.updateStatus(task.getId(), Status.PENDIENTE.name());
                }
            }
        }
    }

    public void commitTransition(String id, Transition transition) {
        if (transition == null) {
            throw new ContractException("La transicion no puede ser nula");
        }
        int idx = indexOfRequired(id);
        Task task = ledger.getTask(idx);

        if (transition == Transition.FINALIZAR) {
            if (canceledIds.contains(id)) {
                throw new ContractException("No se puede finalizar una tarea cancelada: " + id);
            }
            if (task.getStatus() == Status.FINALIZADA) {
                throw new ContractException("La tarea ya esta finalizada: " + id);
            }
            if (task.getStatus() != Status.LISTA || !allPrerequisitesDone(idx)) {
                throw new ContractException("La tarea tiene prerrequisitos pendientes: " + id);
            }
            applyFinalize(task, idx);
        } else {
            if (task.getStatus() == Status.FINALIZADA) {
                throw new ContractException("No se puede cancelar una tarea finalizada: " + id);
            }
            if (canceledIds.contains(id)) {
                throw new ContractException("La tarea ya esta cancelada: " + id);
            }
            if (isActivePrerequisite(idx)) {
                throw new ContractException("No se puede cancelar un prerrequisito activo: " + id);
            }
            canceledIds.add(id);
            revision++;
        }
    }

    public Task attendNext() {
        Task next = peekNext();
        if (next == null) {
            return null;
        }
        int idx = idToIndex.get(next.getId());
        if (!allPrerequisitesDone(idx)) {
            throw new ContractException("Prerrequisitos pendientes para " + next.getId());
        }
        readyHeap.remove();
        applyFinalize(next, idx);
        return next;
    }

    public Task peekNext() {
        while (!readyHeap.isEmpty() && !isEligible(readyHeap.peek())) {
            readyHeap.remove();
        }
        return readyHeap.peek();
    }

    public int revision() {
        return revision;
    }

    public int totalTasks() {
        return ledger.size();
    }

    public Status statusOf(String id) {
        return ledger.getTask(indexOfRequired(id)).getStatus();
    }

    public int orderOf(String id) {
        return ledger.getTask(indexOfRequired(id)).getOrdenDeAtencion();
    }

    public boolean isCanceled(String id) {
        indexOfRequired(id);
        return canceledIds.contains(id);
    }

    public int countOf(Status status) {
        if (status == null) {
            return 0;
        }
        return stats.countOf(status.name());
    }

    public int finishedCountHash() {
        return stats.finishedCountHash();
    }

    public int finishedCountAvl() {
        return stats.finishedCountAvl();
    }

    public boolean isFinishedSynced(String id) {
        indexOfRequired(id);
        boolean inSource = statusOf(id) == Status.FINALIZADA;
        return inSource == stats.isFinishedInHash(id) && inSource == stats.isFinishedInAvl(id);
    }

    public void addTask(Task task) {
        if (task == null) {
            throw new ContractException("No se permiten tareas nulas");
        }
        String id = task.getId();
        if (idToIndex.containsKey(id)) {
            throw new ContractException("Id duplicado en catalogo: " + id);
        }
        if (task.getStatus() == Status.LISTA) {
            throw new ContractException("El estado inicial no puede ser LISTA (se deriva): " + id);
        }

        int newIdx = ledger.size();
        if (task.getStatus() == Status.FINALIZADA) {
            task.setOrdenDeAtencion(-1);
        } else {
            task.setStatus(Status.LISTA);
        }

        ledger.appendTask(task);
        idToIndex.put(id, newIdx);

        TaskGraph expanded = new TaskGraph(new AdjacencyListGraph(newIdx + 1));
        for (int u = 0; u < newIdx; u++) {
            DynamicArray<Integer> neighbors = graph.outEdges(u);
            for (int i = 0; i < neighbors.size(); i++) {
                expanded.addEdge(u, neighbors.get(i));
            }
        }
        this.graph = expanded;

        if (task.getStatus() == Status.FINALIZADA) {
            stats.finalizeTask(id);
        } else {
            stats.updateStatus(id, Status.LISTA.name());
            readyHeap.add(task);
        }
        revision++;
    }

    public Task findTask(String id) {
        return ledger.getTask(indexOfRequired(id));
    }

    public Task getTask(int index) {
        return ledger.getTask(index);
    }

    public int pendingBlockersCount(String id) {
        int idx = indexOfRequired(id);
        int count = 0;
        DynamicArray<Integer> prereqs = graph.outEdges(idx);
        for (int i = 0; i < prereqs.size(); i++) {
            if (ledger.getTask(prereqs.get(i)).getStatus() != Status.FINALIZADA) {
                count++;
            }
        }
        return count;
    }

    public boolean verifyInvariants() {
        int n = ledger.size();
        if (n != idToIndex.size() || n != stats.totalTasks()) {
            return false;
        }
        if (!readyHeap.verificarInvarianteHeap()) {
            return false;
        }
        if (stats.finishedCountHash() != stats.finishedCountAvl()) {
            return false;
        }

        Task[] heapItems = readyHeap.toArray();
        int pendientes = 0;
        int listas = 0;
        int finalizadas = 0;

        for (int i = 0; i < n; i++) {
            Task t = ledger.getTask(i);
            String id = t.getId();
            Integer mapped = idToIndex.get(id);
            if (mapped == null || mapped != i) {
                return false;
            }
            if (!t.getStatus().name().equals(stats.statusOf(id))) {
                return false;
            }
            boolean done = t.getStatus() == Status.FINALIZADA;
            if (done != stats.isFinishedInHash(id) || done != stats.isFinishedInAvl(id)) {
                return false;
            }
            if (t.getStatus() == Status.PENDIENTE) {
                pendientes++;
            } else if (t.getStatus() == Status.LISTA) {
                listas++;
                if (!allPrerequisitesDone(i)) {
                    return false;
                }
                if (!canceledIds.contains(id) && !containsTaskId(heapItems, id)) {
                    return false;
                }
            } else {
                finalizadas++;
            }
        }

        return pendientes == countOf(Status.PENDIENTE)
                && listas == countOf(Status.LISTA)
                && finalizadas == countOf(Status.FINALIZADA)
                && finalizadas == stats.finishedCountHash();
    }

    private void applyFinalize(Task task, int idx) {
        task.setStatus(Status.FINALIZADA);
        task.setOrdenDeAtencion(nextOrder++);
        stats.finalizeTask(task.getId());

        for (int u = 0; u < ledger.size(); u++) {
            Task dependent = ledger.getTask(u);
            if (dependent.getStatus() == Status.PENDIENTE
                    && !canceledIds.contains(dependent.getId())
                    && graph.hasEdge(u, idx)
                    && allPrerequisitesDone(u)) {
                dependent.setStatus(Status.LISTA);
                stats.updateStatus(dependent.getId(), Status.LISTA.name());
                readyHeap.add(dependent);
            }
        }
        revision++;
    }

    private boolean allPrerequisitesDone(int idx) {
        DynamicArray<Integer> prereqs = graph.outEdges(idx);
        for (int i = 0; i < prereqs.size(); i++) {
            if (ledger.getTask(prereqs.get(i)).getStatus() != Status.FINALIZADA) {
                return false;
            }
        }
        return true;
    }

    private boolean isActivePrerequisite(int prereqIdx) {
        for (int u = 0; u < ledger.size(); u++) {
            Task dependent = ledger.getTask(u);
            if (dependent.getStatus() != Status.FINALIZADA
                    && !canceledIds.contains(dependent.getId())
                    && graph.hasEdge(u, prereqIdx)) {
                return true;
            }
        }
        return false;
    }

    private boolean isEligible(Task task) {
        return task != null
                && task.getStatus() == Status.LISTA
                && !canceledIds.contains(task.getId());
    }

    private int indexOfRequired(String id) {
        if (id == null || id.isEmpty()) {
            throw new ContractException("El id no puede ser nulo ni vacio");
        }
        Integer idx = idToIndex.get(id);
        if (idx == null) {
            throw new ContractException("Tarea no encontrada: " + id);
        }
        return idx;
    }

    private boolean containsTaskId(Task[] items, String id) {
        for (int i = 0; i < items.length; i++) {
            if (items[i] != null && items[i].getId().equals(id)) {
                return true;
            }
        }
        return false;
    }
}
