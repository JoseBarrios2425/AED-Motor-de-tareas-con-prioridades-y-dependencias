package g04.ds;

import g04.model.ContractException;
import g04.model.Task;

/**
 * S01 (Propio - modo P): Catalogo secuencial de tareas respaldado por
 * un arreglo dinamico propio con crecimiento geometrico 2x.
 */
public class TaskLedger {

    private final DynamicArray<Task> arregloTareas;
    private long inspeccionesBusqueda;

    public TaskLedger() {
        this.arregloTareas = new DynamicArray<>();
        this.inspeccionesBusqueda = 0;
    }

    public TaskLedger(int initialCapacity) {
        this.arregloTareas = new DynamicArray<>(initialCapacity);
        this.inspeccionesBusqueda = 0;
    }

    /**
     * Agrega una tarea al final del catalogo y devuelve su indice asignado.
     * Si el arreglo esta lleno, se ejecuta resize 2x antes de insertar.
     */
    public int appendTask(Task task) {
        if (task == null) {
            throw new ContractException("No se puede registrar una tarea nula en TaskLedger");
        }
        arregloTareas.add(task);
        return arregloTareas.size() - 1;
    }

    public Task getTask(int index) {
        return arregloTareas.get(index);
    }

    /**
     * Busca el indice de una tarea por su id de forma lineal O(n).
     * Registra el numero exacto de inspecciones.
     */
    public int indexOfById(String id) {
        inspeccionesBusqueda = 0; // Reinicia el contador en cada búsqueda
        if (id == null) {
            return -1;
        }
        for (int i = 0; i < arregloTareas.size(); i++) {
            inspeccionesBusqueda++;
            if (arregloTareas.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Devuelve la tarea con el id indicado o null si no existe.
     */
    public Task findByIdLinear(String id) {
        int idx = indexOfById(id);
        return (idx >= 0) ? arregloTareas.get(idx) : null;
    }

    public Task removeAt(int index) {
        return arregloTareas.removeAt(index);
    }

    public int size() {
        return arregloTareas.size();
    }

    public int capacity() {
        return arregloTareas.capacity();
    }

    public boolean isEmpty() {
        return arregloTareas.isEmpty();
    }

    public long getContadorRedimensiones() {
        return arregloTareas.getContador();
    }

    public long getElementosCopiados() {
        return arregloTareas.getAuxiliar();
    }

    public long getInspeccionesBusqueda() {
        return inspeccionesBusqueda;
    }
}