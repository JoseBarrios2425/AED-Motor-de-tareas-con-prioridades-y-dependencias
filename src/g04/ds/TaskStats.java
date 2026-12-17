package g04.ds;

import g04.model.ContractException;
import g04.model.Task;

public class TaskStats {

    public static final String ESTADO_FINALIZADA = "FINALIZADA";

    private final ChainedHashMap<String, String> statusById;
    private final ChainedHashMap<String, Integer> statusCounts;
    private final ChainedHashSet<String> finishedHash;
    private final AVLSet<String> finishedAvl;

    public TaskStats(int capacity) {
        this.statusById = new ChainedHashMap<>(capacity);
        this.statusCounts = new ChainedHashMap<>(capacity);
        this.finishedHash = new ChainedHashSet<>(capacity);
        this.finishedAvl = new AVLSet<>();
    }

    public String updateStatus(String id, String newStatus) {
        validarId(id);
        if (newStatus == null || newStatus.isEmpty()) {
            throw new ContractException("El estado no puede ser nulo ni vacio");
        }
        String current = statusById.get(id);
        if (ESTADO_FINALIZADA.equals(current) && !ESTADO_FINALIZADA.equals(newStatus)) {
            throw new ContractException("Una tarea finalizada no puede volver a otro estado");
        }
        String previous = statusById.put(id, newStatus);
        if (previous == null) {
            changeCount(newStatus, 1);
        } else if (!previous.equals(newStatus)) {
            changeCount(previous, -1);
            changeCount(newStatus, 1);
        }
        if (ESTADO_FINALIZADA.equals(newStatus)) {
            finishedHash.add(id);
            finishedAvl.add(id);
        }
        return previous;
    }

    public boolean finalizeTask(String id) {
        validarId(id);
        boolean addedHash = finishedHash.add(id);
        boolean addedAvl = finishedAvl.add(id);
        if (!addedHash && !addedAvl) {
            return false;
        }
        updateStatus(id, ESTADO_FINALIZADA);
        return true;
    }

    public String statusOf(String id) {
        return statusById.get(id);
    }

    public boolean hasTask(String id) {
        return statusById.containsKey(id);
    }

    public int countOf(String status) {
        if (status == null) {
            return 0;
        }
        Integer count = statusCounts.get(status);
        return count == null ? 0 : count;
    }

    public ChainedHashMap<String, Integer> countStatuses() {
        ChainedHashMap<String, Integer> result = new ChainedHashMap<>(Math.max(4, statusCounts.size()));
        Object[] ids = statusById.keys();
        for (int i = 0; i < ids.length; i++) {
            String status = statusById.get((String) ids[i]);
            Integer count = result.get(status);
            result.put(status, count == null ? 1 : count + 1);
        }
        return result;
    }

    public int totalTasks() {
        return statusById.size();
    }

    public boolean isFinishedInHash(String id) {
        return finishedHash.contains(id);
    }

    public boolean isFinishedInAvl(String id) {
        return finishedAvl.contains(id);
    }

    public int finishedCountHash() {
        return finishedHash.size();
    }

    public int finishedCountAvl() {
        return finishedAvl.size();
    }

    private void changeCount(String status, int delta) {
        Integer current = statusCounts.get(status);
        int next = (current == null ? 0 : current) + delta;
        statusCounts.put(status, next);
    }

    private void validarId(String id) {
        if (id == null) {
            throw new ContractException("El id no puede ser nulo");
        }
        Task.validateId(id, "id");
    }
}