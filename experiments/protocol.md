# Protocolo Experimental y Contrato — Proyecto G04

* **Versión:** v1.0
* **Fecha de congelamiento:** 2026-12-07
* **Historial de cambios:**
    * `v1.0 (2026-12-07)`: Definición inicial de contrato, hipótesis, diseño experimental y presupuesto de recursos (H1).

---

## 1. Preguntas e Hipótesis

* **Pregunta principal:** ¿Un índice exacto (tabla hash) más una agenda de prioridad (Min-Heap) reduce las inspecciones y comparaciones por lote frente al escaneo lineal manteniendo exactamente la misma política de atención?
* **Subpregunta 1:** ¿Cuándo compensa la búsqueda ordenada (BST/AVL/Scapegoat) en operaciones de auditoría?
* **Subpregunta 2:** ¿Qué costo estructural y operativo tiene invalidar o cancelar una tarea con dependencias?
* **Hipótesis principal:** El flujo indexado (`indexed_heap`) reduce significativamente las inspecciones y comparaciones frente al baseline (`linear_scan`) cuando predominan las consultas por `id` y los retiros por prioridad; en cargas con alta proporción de modificaciones o rechazos, la ventaja relativa puede reducirse.
* **Hipótesis CS166 (Scapegoat Trees):** Scapegoat Trees cambia la distribución de operaciones por inserción frente a AVL/BST: evita rotaciones locales en cada inserción, pero introduce picos de costo amortizado cuando se dispara una reconstrucción parcial de subárbol.

---

## 2. Contrato Verificable del Servicio

### 2.1 Identidad, Prioridad y Desempate
* **Identidad:** Cada tarea se identifica de forma única por su campo `id` (cadena no vacía, sin comas ni espacios, sensible a mayúsculas/minúsculas). `equals`, `hashCode` y `compareTo` son coherentes sobre `id`.
* **Prioridad:** Entero positivo $\ge 1$. Un valor numérico menor representa **mayor prioridad** (`1` se atiende antes que `2`).
* **Desempate (orden total):** Ante igual prioridad entre tareas en estado `lista`, se atiende primero la de menor `id` en orden lexicográfico ascendente (`idA.compareTo(idB) < 0`).
* **Estados:** En `tasks.csv` solo se admiten `pendiente` o `finalizada`. El estado `lista` se deriva automáticamente cuando todos los prerrequisitos de una tarea `pendiente` están en estado `finalizada` (o si no tiene prerrequisitos).
* **Orientación del grafo:** En `deps.csv`, la fila `tarea,prerrequisito` representa un arco dirigido `tarea -> prerrequisito`. El motor mantiene una vista inversa (`prerrequisito -> dependientes`) para validar cancelaciones y desbloquear tareas en $O(\text{grado})$ al finalizar un prerrequisito.

### 2.2 Política de Duplicados
* **`tasks.csv`:** Un `id` duplicado invalida el archivo y detiene la corrida con código de salida $\ne 0$.
* **`deps.csv`:** Una arista duplicada `(tarea, prerrequisito)` invalida el archivo y detiene la corrida con código de salida $\ne 0$.
* **`ops.csv`:** Una orden `alta` con un `id` ya existente se rechaza, se registra en `service.csv` con motivo `DUPLICATE_ID`, no muta ningún índice ni la agenda, y el lote continúa.

### 2.3 Política de Errores y Continuidad
* **Error de archivo / formato (salida $\ne 0$):** Archivos inexistentes, ilegibles, sin cabecera válida, con orden de columnas incorrecto, tipos/rangos inválidos o ciclos en el `deps.csv` inicial detienen la ejecución con código de salida distinto de cero y sin generar salidas parciales válidas.
* **Orden inválida dentro de un `ops.csv` válido:** Órdenes que violen reglas de negocio (dependencia inexistente, creación de ciclo, cancelación de tarea con dependientes activos, doble finalización, consulta/atención inválida) se registran por fila en `service.csv` con resultado `REJECTED` y motivo explícito, **dejan intactos todos los índices y la agenda**, y el motor **continúa** procesando las siguientes órdenes válidas del lote.

---

## 3. Diseño Experimental

### 3.1 Comparación Principal (Baseline vs. Indexado)
* **Variantes:** `linear_scan` (escaneo lineal sobre arreglo sin índice hash ni heap) vs. `indexed_heap` (tabla hash + Min-Heap).
* **Tamaños ($N$):** `32`, `128`, `512` tareas.
* **Regímenes:** `normal`, `estructurado` (cadenas/diamantes profundos), `adversarial` (alta tasa de colisiones, empates de prioridad y rechazos).
* **Corridas:** 1 corrida determinista por combinación ($2 \times 3 \times 3 = 18$ corridas en total).

### 3.2 Comparación CS166 (AVL vs. Scapegoat Trees)
* **Variantes:** `avl` (con BST como referencia teórica/base) vs. `scapegoat` ($\alpha = 0.7$).
* **Configuración predefinida:** $N = 128$, régimen `structured`, 1 corrida determinista registrando búsquedas positivas y fallidas.

### 3.3 Carga Externa (Montage 005d)
* **Dataset:** `montage-chameleon-2mass-005d-001.json` (58 tareas, DAG real).
* **Corridas:** 1 comparación emparejada (`linear_scan` vs. `indexed_heap`).

---

## 4. Variables, Métricas y Semillas

* **Variables independientes:** Variante de implementación, tamaño del lote ($N$) y régimen de carga.
* **Variables dependientes (principal y externa):** Conteo determinista de inspecciones, comparaciones de clave/prioridad, bloqueos/rechazos correctos y memoria estimada de índices.
* **Variables dependientes (CS166):** Altura final del árbol, nodos reconstruidos, cantidad de reconstrucciones parciales y costo pico por ráfaga.
* **Métricas de tiempo:** Desactivadas en la medición principal determinista (`measureWallTime: false`). Si se habilitan posteriormente, se registrarán en archivos separados con calentamiento de JVM y 5 repeticiones excluyendo I/O.
* **Semillas:** Fijadas en `data/seeds.csv` para garantizar reproducibilidad total del generador sintético.

---

## 5. Presupuesto de Recursos y Criterios de Exclusión

* **Entorno:** Java 17 (`--release 17`), ejecución monohilo (1 hilo de CPU).
* **Límite de memoria JVM:** `-Xmx512m`.
* **Límite de tiempo por corrida:** 60 segundos.
* **Criterio de exclusión:** Ninguna corrida válida se descarta. Si una corrida falla por error de E/S o excede el presupuesto de memoria/tiempo, se registra el incidente en `results/logs/` sin borrar ni ocultar la corrida.