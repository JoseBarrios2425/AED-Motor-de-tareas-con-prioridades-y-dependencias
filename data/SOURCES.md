# Fuentes de Datos y Esquemas CSV — Proyecto G04

## 1. Carga Externa Obligatoria (Montage 005d)
* **Dataset:** `montage-chameleon-2mass-005d-001.json` (58 tareas)
* **Repositorio oficial:** WfInstances (`https://github.com/wfcommons/WfInstances`)
* **Commit fijado:** `cc98352dbab15b87d0968e3a4e1b7742b60f0ca1`
* **URL directa:** `https://raw.githubusercontent.com/wfcommons/WfInstances/cc98352dbab15b87d0968e3a4e1b7742b60f0ca1/pegasus/montage/montage-chameleon-2mass-005d-001.json`
* **Licencia:** GNU Lesser General Public License v3.0 (LGPL-3.0). Se preserva la atribución a WfCommons y sus términos de redistribución.
* **Plan de adaptación:** El archivo JSON original se conserva intacto en `data/external/` y su integridad se verifica mediante `data/SHA256SUMS.txt`. El script importador en `scripts/` lee `workflow.specification.tasks` para extraer las 58 tareas (`tasks.csv`) y sus relaciones `parents` hacia `deps.csv` (`tarea,prerrequisito`), generando además un lote determinista de operaciones (`ops.csv`).

## 2. Datos Sintéticos y de Demostración
* **`data/demo/`:** Lote mínimo manual (6 tareas) para pruebas funcionales rápidas del contrato (`alta`, `consulta`, `atencion`, `cancelacion`, empates de prioridad y rechazo de cancelación con dependientes activos).
* **Cargas de control ($N \in \{32, 128, 512\}$):** Generadas de forma reproducible a partir de las semillas fijadas en `data/seeds.csv` bajo los regímenes `normal`, `structured` y `adversarial`.

## 3. Esquema de Archivos CSV

### Entradas
* **`tasks.csv` (`id,prioridad,estado`):** `id` (identificador único no vacío), `prioridad` (entero $\ge 1$, menor valor = mayor prioridad), `estado` (`pendiente` o `finalizada`).
* **`deps.csv` (`tarea,prerrequisito`):** Arco dirigido `tarea -> prerrequisito`.
* **`ops.csv` (`op,id,arg`):** `op` $\in \{\text{alta}, \text{consulta}, \text{atencion}, \text{cancelacion}\}$, `id` de la tarea objetivo (vacío en `atencion`) y `arg` (prioridad entera $\ge 1$ en `alta`, vacío en las demás).

### Salidas
* **`service.csv` (`operacion,resultado,id,razon`):** Traza ordenada de cada operación procesada (`ACCEPTED` o `REJECTED` con motivo explícito).
* **`audit.csv` (`id,prioridad,estado,orden_atencion,bloqueos`):** Instantánea final determinista del catálogo, estado derivado (`pendiente`, `lista`, `finalizada`), orden efectivo y conteo de prerrequisitos pendientes.