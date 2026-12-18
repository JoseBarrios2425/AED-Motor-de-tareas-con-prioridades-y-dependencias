package g04;

import g04.ds.DynamicArray;
import g04.ds.TaskEngine;
import g04.ds.TaskEngine.Transition;
import g04.io.CsvIO;
import g04.model.ContractException;
import g04.model.Status;
import g04.model.Task;

import java.io.File;

public class Main {

    public static void main(String[] args) {
        String inputDir = "data/demo";
        String outputDir = "results/demo";

        for (int i = 0; i < args.length; i++) {
            if ("--input".equals(args[i]) && i + 1 < args.length) {
                inputDir = args[++i];
            } else if ("--output".equals(args[i]) && i + 1 < args.length) {
                outputDir = args[++i];
            } else {
                System.err.println("Uso: java g04.Main --input <dir> --output <dir>");
                System.exit(1);
            }
        }

        try {
            String tasksPath = inputDir + File.separator + "tasks.csv";
            String depsPath = inputDir + File.separator + "deps.csv";
            String opsPath = inputDir + File.separator + "ops.csv";

            Task[] tasks = CsvIO.loadTasks(tasksPath);
            int[][] deps = CsvIO.loadDependencies(depsPath, tasks);
            TaskEngine engine = new TaskEngine(tasks, deps);

            DynamicArray<String[]> ops = CsvIO.readCsvRows(opsPath, 3, "op,id,arg");
            DynamicArray<String> serviceRows = new DynamicArray<>();

            for (int i = 0; i < ops.size(); i++) {
                String[] row = ops.get(i);
                String op = row[0];
                String id = row[1];
                String arg = row[2];

                try {
                    switch (op) {
                        case "consulta": {
                            Task t = engine.findTask(id);
                            String estado = formatStatus(engine, t);
                            int bloqueos = engine.pendingBlockersCount(id);
                            serviceRows.add(
                                    "consulta,ok," + clean(id) + ",estado=" + estado
                                            + ";prioridad=" + t.getPriority()
                                            + ";orden=" + t.getOrdenDeAtencion()
                                            + ";bloqueos=" + bloqueos
                            );
                            break;
                        }
                        case "atencion": {
                            Task attended = engine.attendNext();
                            if (attended == null) {
                                serviceRows.add("atencion,rechazada,,sin_tareas_listas");
                            } else {
                                serviceRows.add(
                                        "atencion,ok," + clean(attended.getId())
                                                + ",prioridad=" + attended.getPriority()
                                                + ";orden=" + attended.getOrdenDeAtencion()
                                );
                            }
                            break;
                        }
                        case "cancelacion": {
                            engine.commitTransition(id, Transition.CANCELAR);
                            serviceRows.add("cancelacion,ok," + clean(id) + ",cancelada");
                            break;
                        }
                        case "alta": {
                            if (id.isEmpty()) {
                                throw new ContractException("Id vacio en alta");
                            }
                            int priority = CsvIO.parsePriority(arg, "ops.csv");
                            engine.addTask(new Task(id, priority, Status.PENDIENTE));
                            serviceRows.add("alta,ok," + clean(id) + ",prioridad=" + priority + ";estado=lista");
                            break;
                        }
                        default:
                            serviceRows.add(clean(op) + ",rechazada," + clean(id) + ",operacion_desconocida");
                            break;
                    }
                } catch (ContractException e) {
                    serviceRows.add(clean(op) + ",rechazada," + clean(id) + "," + clean(e.getMessage()));
                }
            }

            DynamicArray<String> auditRows = new DynamicArray<>();
            for (int i = 0; i < engine.totalTasks(); i++) {
                Task t = engine.getTask(i);
                String estado = formatStatus(engine, t);
                int bloqueos = engine.pendingBlockersCount(t.getId());
                auditRows.add(
                        clean(t.getId()) + "," + t.getPriority() + "," + estado
                                + "," + t.getOrdenDeAtencion() + "," + bloqueos
                );
            }

            CsvIO.writeCsv(outputDir + File.separator + "service.csv", "operacion,resultado,id,razon", serviceRows);
            CsvIO.writeCsv(outputDir + File.separator + "audit.csv", "id,prioridad,estado,orden_atencion,bloqueos", auditRows);

            if (!engine.verifyInvariants()) {
                System.err.println("Error: invariantes del motor no se cumplen tras ejecutar ops.csv");
                System.exit(3);
            }

            System.out.println(
                    "[OK] G04 ejecutado: tareas=" + engine.totalTasks()
                            + ", ops=" + ops.size()
                            + ", revision=" + engine.revision()
                            + ", salida=" + outputDir
            );
        } catch (ContractException e) {
            System.err.println("Error de contrato: " + e.getMessage());
            System.exit(2);
        }
    }

    private static String formatStatus(TaskEngine engine, Task task) {
        return engine.isCanceled(task.getId()) ? "cancelada" : task.getStatus().toCsv();
    }

    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(',', ';').replace('\r', ' ').replace('\n', ' ').trim();
    }
}