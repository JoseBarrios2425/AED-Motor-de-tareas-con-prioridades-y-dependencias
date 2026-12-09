package g04.model;

//Estados posibles de una tarea
public enum Status {
    PENDIENTE("pendiente"),
    LISTA("lista"),
    FINALIZADA("finalizada");

    private final String csvValue;

    Status(String csvValue){
        this.csvValue = csvValue;
    }

    public String toCsv(){
        return csvValue;
    }

    /*
    * validamos el estado declarado en task.csv
    * debe ser "pendiente" o "finalizado", "lista" se deriva
    */
    public static Status fromInitialCsv(String entrada){
        if(entrada == null){
            throw new ContractException("Estado inicial nulo en tasks.csv");
        }
        if("pendiennte".equals(entrada)){
            return PENDIENTE;
        }
        if("finalizada".equals(entrada)){
            return FINALIZADA;
        }
        throw new ContractException("Estado inicial invalido en tasks.csv: '" + entrada + "' (solo se permite 'pendiente' o 'finalizado')");

    }


}
