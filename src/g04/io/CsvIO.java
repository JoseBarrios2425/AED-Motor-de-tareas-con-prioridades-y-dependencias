package g04.io;

import g04.ds.ChainedHashMap;
import g04.ds.DynamicArray;
import g04.model.ContractException;
import g04.model.Status;
import g04.model.Task;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

public final class CsvIO {

    private CsvIO() {
    }

    public static DynamicArray<String[]> readCsvRows(String path, int expectedColumns, String expectedHeader) {
        DynamicArray<String[]> rows = new DynamicArray<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8))) {
            String line;
            boolean headerChecked = false;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!headerChecked && !line.isEmpty() && line.charAt(0) == '\uFEFF') {
                    line = line.substring(1);
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (!headerChecked) {
                    if (!line.trim().equals(expectedHeader)) {
                        throw new ContractException(
                                "Encabezado invalido en " + path + ": se esperaba '" + expectedHeader + "'"
                        );
                    }
                    headerChecked = true;
                    continue;
                }
                String[] cols = line.split(",", -1);
                if (cols.length != expectedColumns) {
                    throw new ContractException(
                            "Columnas invalidas en " + path + " linea " + lineNumber
                                    + ": se esperaban " + expectedColumns
                    );
                }
                for (int i = 0; i < cols.length; i++) {
                    cols[i] = cols[i].trim();
                }
                rows.add(cols);
            }

            if (!headerChecked) {
                throw new ContractException("Archivo CSV vacio: " + path);
            }
        } catch (IOException e) {
            throw new ContractException("Error leyendo " + path + ": " + e.getMessage());
        }
        return rows;
    }

    public static Task[] loadTasks(String tasksPath) {
        DynamicArray<String[]> rows = readCsvRows(tasksPath, 3, "id,prioridad,estado");
        Task[] tasks = new Task[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            String[] cols = rows.get(i);
            String id = cols[0];
            if (id.isEmpty()) {
                throw new ContractException("Id vacio en " + tasksPath + " (registro " + (i + 1) + ")");
            }
            int priority = parsePriority(cols[1], tasksPath);
            Status status = Status.fromInitialCsv(cols[2]);
            tasks[i] = new Task(id, priority, status);
        }
        return tasks;
    }

    public static int[][] loadDependencies(String depsPath, Task[] tasks) {
        ChainedHashMap<String, Integer> idToIndex = new ChainedHashMap<>(Math.max(4, tasks.length));
        for (int i = 0; i < tasks.length; i++) {
            String id = tasks[i].getId();
            if (idToIndex.containsKey(id)) {
                throw new ContractException("Id duplicado en tasks.csv: " + id);
            }
            idToIndex.put(id, i);
        }

        DynamicArray<String[]> rows = readCsvRows(depsPath, 2, "tarea,prerrequisito");
        int[][] deps = new int[rows.size()][2];
        for (int i = 0; i < rows.size(); i++) {
            String[] cols = rows.get(i);
            String taskId = cols[0];
            String prereqId = cols[1];
            Integer taskIdx = idToIndex.get(taskId);
            Integer prereqIdx = idToIndex.get(prereqId);
            if (taskIdx == null) {
                throw new ContractException("Tarea inexistente en deps.csv: " + taskId);
            }
            if (prereqIdx == null) {
                throw new ContractException("Prerrequisito inexistente en deps.csv: " + prereqId);
            }
            deps[i][0] = taskIdx;
            deps[i][1] = prereqIdx;
        }
        return deps;
    }

    public static int parsePriority(String raw, String source) {
        try {
            int priority = Integer.parseInt(raw);
            Task.validatePriority(priority);
            return priority;
        } catch (NumberFormatException e) {
            throw new ContractException("Prioridad no entera en " + source + ": " + raw);
        }
    }

    public static void writeCsv(String path, String header, DynamicArray<String> rows) {
        File file = new File(path);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new ContractException("No se pudo crear el directorio: " + parent.getPath());
        }
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write(header);
            writer.write('\n');
            for (int i = 0; i < rows.size(); i++) {
                writer.write(rows.get(i));
                writer.write('\n');
            }
        } catch (IOException e) {
            throw new ContractException("Error escribiendo " + path + ": " + e.getMessage());
        }
    }
}