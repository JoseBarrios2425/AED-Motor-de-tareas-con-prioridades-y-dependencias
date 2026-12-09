package g04.model;

/**
 *Contrato para errores de entrada (formato csv, rangos, duplicados o ciclos en deps.csv)
 */
public class ContractException extends RuntimeException{

    public ContractException(String mensaje){
        super(mensaje);
    }

    public ContractException(String mensaje, Throwable causa){
        super(mensaje, causa);
    }
}
