package g04.ds;

import g04.model.ContractException;
import g04.model.Task;

public class TaskQueue {

    private enum TipoComando {
        AGREGAR_TAREA,
        AGREGAR_DEPENDENCIA
    }

    private static class Comando {
        final TipoComando tipo;
        final Task tarea;
        final String origenId;
        final String destinoId;

        Comando(Task tarea) {
            this.tipo = TipoComando.AGREGAR_TAREA;
            this.tarea = tarea;
            this.origenId = null;
            this.destinoId = null;
        }

        Comando(String origenId, String destinoId) {
            this.tipo = TipoComando.AGREGAR_DEPENDENCIA;
            this.tarea = null;
            this.origenId = origenId;
            this.destinoId = destinoId;
        }
    }

    private static class Arista {
        final String origenId;
        final String destinoId;

        Arista(String origenId, String destinoId) {
            this.origenId = origenId;
            this.destinoId = destinoId;
        }
    }

    private static class CambioUndo {
        final TipoComando tipo;
        final String descripcion;

        CambioUndo(TipoComando tipo, String descripcion) {
            this.tipo = tipo;
            this.descripcion = descripcion;
        }
    }

    private final ArrayQueue<Comando> colaComandos = new ArrayQueue<>();
    private final DLList<Task> tareasConfirmadas = new DLList<>();
    private final DLList<Arista> aristasConfirmadas = new DLList<>();
    private final DLList<String> historialConsumoFifo = new DLList<>();
    private final DLList<String> ultimaReversionLifo = new DLList<>();

    public void encolarTarea(Task tarea) {
        if (tarea == null) {
            throw new ContractException("No se puede encolar una tarea nula");
        }
        colaComandos.add(new Comando(tarea));
    }

    public void encolarDependencia(String origenId, String destinoId) {
        if (origenId == null || origenId.isBlank() || destinoId == null || destinoId.isBlank()) {
            throw new ContractException("Los identificadores de dependencia no pueden ser vacios");
        }
        colaComandos.add(new Comando(origenId.trim(), destinoId.trim()));
    }

    public int pendientes() {
        return colaComandos.size();
    }

    public int totalTareas() {
        return tareasConfirmadas.size();
    }

    public int totalAristas() {
        return aristasConfirmadas.size();
    }

    public boolean existeTarea(String id) {
        for (int i = 0; i < tareasConfirmadas.size(); i++) {
            if (tareasConfirmadas.get(i).getId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    public boolean existeArista(String origenId, String destinoId) {
        for (int i = 0; i < aristasConfirmadas.size(); i++) {
            Arista a = aristasConfirmadas.get(i);
            if (a.origenId.equals(origenId) && a.destinoId.equals(destinoId)) {
                return true;
            }
        }
        return false;
    }

    public int totalConsumidosFifo() {
        return historialConsumoFifo.size();
    }

    public String getConsumidoFifo(int indice) {
        return historialConsumoFifo.get(indice);
    }

    public int totalReversionLifo() {
        return ultimaReversionLifo.size();
    }

    public String getReversionLifo(int indice) {
        return ultimaReversionLifo.get(indice);
    }

    public void replayRequests() {
        LinkedStack<CambioUndo> pilaCambios = new LinkedStack<>();
        limpiarLista(ultimaReversionLifo);

        while (!colaComandos.isEmpty()) {
            Comando cmd = colaComandos.remove();
            try {
                if (cmd.tipo == TipoComando.AGREGAR_TAREA) {
                    aplicarTarea(cmd.tarea, pilaCambios);
                } else {
                    aplicarDependencia(cmd.origenId, cmd.destinoId, pilaCambios);
                }
            } catch (ContractException e) {
                revertirEnOrdenLifo(pilaCambios);
                while (!colaComandos.isEmpty()) {
                    colaComandos.remove();
                }
                throw e;
            }
        }
    }

    private void aplicarTarea(Task tarea, LinkedStack<CambioUndo> pilaCambios) {
        if (existeTarea(tarea.getId())) {
            throw new ContractException("Tarea duplicada en cola: " + tarea.getId());
        }
        tareasConfirmadas.addLast(tarea);
        String etiqueta = "TASK:" + tarea.getId();
        historialConsumoFifo.addLast(etiqueta);
        pilaCambios.push(new CambioUndo(TipoComando.AGREGAR_TAREA, etiqueta));
    }

    private void aplicarDependencia(String origenId, String destinoId, LinkedStack<CambioUndo> pilaCambios) {
        if (!existeTarea(origenId) || !existeTarea(destinoId)) {
            throw new ContractException("Dependencia hacia tarea inexistente: " + origenId + "->" + destinoId);
        }
        if (origenId.equals(destinoId) || esAlcanzable(destinoId, origenId)) {
            throw new ContractException("Arista rechazada porque forma un ciclo: " + origenId + "->" + destinoId);
        }
        if (!existeArista(origenId, destinoId)) {
            aristasConfirmadas.addLast(new Arista(origenId, destinoId));
            String etiqueta = "EDGE:" + origenId + "->" + destinoId;
            historialConsumoFifo.addLast(etiqueta);
            pilaCambios.push(new CambioUndo(TipoComando.AGREGAR_DEPENDENCIA, etiqueta));
        }
    }

    private void revertirEnOrdenLifo(LinkedStack<CambioUndo> pilaCambios) {
        while (!pilaCambios.isEmpty()) {
            CambioUndo cambio = pilaCambios.pop();
            if (cambio.tipo == TipoComando.AGREGAR_DEPENDENCIA) {
                aristasConfirmadas.removeLast();
            } else {
                tareasConfirmadas.removeLast();
            }
            ultimaReversionLifo.addLast(cambio.descripcion);
        }
    }

    private boolean esAlcanzable(String inicio, String objetivo) {
        LinkedStack<String> porVisitar = new LinkedStack<>();
        DLList<String> visitados = new DLList<>();
        porVisitar.push(inicio);

        while (!porVisitar.isEmpty()) {
            String actual = porVisitar.pop();
            if (actual.equals(objetivo)) {
                return true;
            }
            if (!contieneTexto(visitados, actual)) {
                visitados.addLast(actual);
                for (int i = 0; i < aristasConfirmadas.size(); i++) {
                    Arista arista = aristasConfirmadas.get(i);
                    if (arista.origenId.equals(actual)) {
                        porVisitar.push(arista.destinoId);
                    }
                }
            }
        }
        return false;
    }

    private boolean contieneTexto(DLList<String> lista, String valor) {
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).equals(valor)) {
                return true;
            }
        }
        return false;
    }

    private void limpiarLista(DLList<String> lista) {
        while (lista.size() > 0) {
            lista.removeLast();
        }
    }
}