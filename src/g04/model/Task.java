package g04.model;

/*
* Representa una tarea
* Id unico, orden por id, orden de agenda por (prioridad, id)*/
public class Task implements Comparable<Task>{

    private final String id;   //con final para que no se cambien
    private final int priority;
    private Status status;
    private int ordenDeAtencion;

    //Contructor de task
    public Task(String id, int priority, Status status){
        validateId(id, "id");
        validatePriority(priority);
        validateStatus(status);

        this.id = id;
        this.priority = priority;
        this.status = status;
        this.ordenDeAtencion = -1;
    }

    //validar que el campo del id no este vacío
    public static void validateId(String id, String nombreDelCampo){
        if(id.isEmpty()){
            throw new ContractException("Campo " + nombreDelCampo + "'vacío'");
        }
    }

    //Validar prioridad
    public static void validatePriority(int priority){
        if(priority < 1){
            throw new ContractException("Prioridad ivalida: " + priority);
        }
    }

    //Validar status
    public static void validateStatus(Status status){
        if(status == null){
            throw new ContractException("Estado nulo para las tareas");
        }
    }

    public String getId(){
        return id;
    }

    public int getPriority(){
        return priority;
    }

    public Status getStatus(){
        return status;
    }

    public int getOrdenDeAtencion(){
        return ordenDeAtencion;
    }

    public void setOrdenDeAtencion(int ordenDeAtencion){
        this.ordenDeAtencion = ordenDeAtencion;
    }

    public void setStatus(Status status){
        validateStatus(status);
        this.status = status;
    }

    /*
    * Orden para la agenda de atención
    * 1. Menor valor numerico de la prioridad
    * 2. Desempate por id, de forma ascendente
    * */
    public int compareByPriority(Task other){
        int comparar = Integer.compare(this.priority, other.priority);
        if(comparar != 0){
            return comparar;
        }
        return this.id.compareTo(other.id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Task)) {
            return false;
        }
        Task other = (Task) obj;
        return this.id.equals(other.id);
    }

    @Override
    public int compareTo(Task other){
        return this.id.compareTo(other.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public String toString() {
        return "Task{id='" + id + "', priority=" + priority +
                ", status=" + status.toCsv() + ", order=" + ordenDeAtencion + "}";
    }
}
