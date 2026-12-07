# Motor de Tareas con Prioridades y Dependencias (Proyecto G04)

Motor de planificación y auditoría de tareas en Java 17+ (`--release 17`) con interfaz CLI, validación estricta de contratos, detección de ciclos en DAGs, cola de prioridad con desempate determinista e índice ordenado con extensión **Scapegoat Trees** (CS166).

## Contrato Rápido
* **Entradas (`--input`):** `tasks.csv` (`id,prioridad,estado`), `deps.csv` (`tarea,prerrequisito`), `ops.csv` (`op,id,arg`).
* **Salidas (`--output`):** `service.csv` (`operacion,resultado,id,razon`), `audit.csv` (`id,prioridad,estado,orden_atencion,bloqueos`).
* **Reglas clave:** Prioridad entera $\ge 1$ (menor valor = mayor prioridad); desempate lexicográfico ascendente por `id`; estado `lista` derivado automáticamente cuando todos los prerrequisitos están en `finalizada`; atomicidad ante órdenes inválidas (se rechazan sin mutar índices ni agenda).

## Estructura del Repositorio
* `src/`: Código fuente Java 17 (sin `java.util` en el núcleo evaluado).
* `tests/`: Pruebas unitarias y de regresión (`S01`–`S13` y CS166).
* `data/`: Dataset mínimo (`data/demo/`), semillas (`seeds.csv`), fuente externa Montage 005d (`data/external/`), `manifest.csv`, `SHA256SUMS.txt` y `SOURCES.md`.
* `experiments/`: Protocolo experimental congelado (`protocol.md`) y configuración (`configuration.json`).
* `results/`: Salidas crudas (`raw/`), bitácoras (`logs/`) y resúmenes (`summary/`).
* `docs/`: Informe técnico, matriz CC-232, evidencias y ficha CS166 (`docs/research/A.md`).
* `scripts/`: Importador de Montage y generador de cargas sintéticas.

## Ejecución
```bash
bash run.sh --input data/demo --output results/demo
bash test.sh
bash benchmark.sh --profile principal