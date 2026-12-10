package g04.ds;

import g04.model.ContractException;
import g04.model.Task;

public class ExecutionHistory {
    private final DLList<Task> historial = new DLList<>();

    public void registrar(Task tarea){
        if(tarea == null){
            throw new ContractException("No se puede registrar una tarea nula en el historial");
        }
        historial.add(historial.size(), tarea);
    }

    public Task dropOperation(int indice) {
        return historial.remove(indice);
    }

    public int size() {
        return historial.size();
    }

}
