package g04.ds;

import g04.model.ContractException;
import g04.model.Task;

public class TaskIds {

    private static class Entry {
        final String id;
        final int position;

        Entry(String id, int position) {
            this.id = id;
            this.position = position;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof Entry)) {
                return false;
            }
            return id.equals(((Entry) obj).id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }
    }

    private final ChainedHashSet<Entry> ids;

    public TaskIds(int capacity) {
        this.ids = new ChainedHashSet<>(capacity);
    }

    public boolean registerTicket(String id) {
        validarId(id);
        return ids.add(new Entry(id, -1));
    }

    public boolean growCatalog(String id, int catalogPosition) {
        validarId(id);
        if (catalogPosition < 0) {
            throw new ContractException("La posicion del catalogo no puede ser negativa");
        }
        return ids.add(new Entry(id, catalogPosition));
    }

    public Integer positionOf(String id) {
        if (id == null) {
            return null;
        }
        Entry found = ids.find(new Entry(id, -1));
        return found == null ? null : found.position;
    }

    public boolean containsTicket(String id) {
        return id != null && ids.contains(new Entry(id, -1));
    }

    public boolean releaseTicket(String id) {
        validarId(id);
        return ids.remove(new Entry(id, -1));
    }

    public int bucketOf(String id) {
        validarId(id);
        return ids.hash(id);
    }

    public int bucketSize(int index) {
        return ids.bucketSize(index);
    }

    public int bucketCount() {
        return ids.bucketCount();
    }

    public int totalTickets() {
        return ids.size();
    }

    public double loadFactor() {
        return ids.loadFactor();
    }

    public boolean shouldGrow() {
        return ids.shouldGrow();
    }

    private void validarId(String id) {
        if (id == null) {
            throw new ContractException("El id no puede ser nulo");
        }
        Task.validateId(id, "id");
    }
}