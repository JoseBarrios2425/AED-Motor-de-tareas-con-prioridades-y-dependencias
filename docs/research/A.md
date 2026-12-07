# Investigación CS166 — Extensión del Índice Ordenado (Rol A)

## 1. Evaluación de Opciones CS166 para el Motor G04
* **WAVL Trees (Weak AVL, Handout 09 p. 5):** Árboles binarios de búsqueda balanceados por rangos que relajan las reglas de AVL para reducir rotaciones en borrados. Aunque mantienen altura $O(\log n)$, requieren almacenar y actualizar rangos en cada nodo y ejecutar rotaciones tras mutaciones.
* **B+-Trees (Handout 09 p. 7):** Árboles multicamino optimizados para almacenamiento en bloques/disco y recorridos por rango secuenciales mediante hojas enlazadas. Para el catálogo en memoria del motor G04 ($N \le 512$), la gestión de división y fusión de nodos internos añade complejidad estructural innecesaria frente a un BST.
* **Scapegoat Trees (Handout 09 p. 10 — Opción elegida):** Árboles binarios de búsqueda auto-balanceados sin metadatos de altura ni color por nodo, parametrizados por un factor $\alpha \in (0.5, 1)$. Mantienen la altura acotada en $O(\log_{1/\alpha} n)$ reconstruyendo parcialmente en un árbol perfectamente balanceado solo el subárbol del nodo "chivo expiatorio" (*scapegoat*) cuando una inserción viola la cota de profundidad.

## 2. Justificación en el Contexto de G04
El motor G04 requiere un índice ordenado por `id` para auditorías y consultas de membresía (`S04`–`S06`, `S10`), donde las altas ocurren en ráfagas y la consulta debe ser $O(\log n)$ en el peor caso. Scapegoat Trees permite comparar directamente el costo amortizado con picos puntuales de reconstrucción frente al costo estrictamente acotado por rotaciones de un **AVL** (y frente a un **BST** sin balanceo como referencia base), usando memoria mínima por nodo.

## 3. Alcance de Implementación (H3)
* **Baseline:** Árbol AVL (`S06`) y referencia BST (`S04`/`S05`) implementados en Java 17 sin colecciones nativas.
* **Extensión propia:** `ScapegoatTree` con inserción, búsqueda y reconstrucción parcial (`rebuild`), sin borrado obligatorio, instrumentando altura final, cantidad de reconstrucciones parciales, nodos reconstruidos y costo pico por ráfaga.

## 4. Referencias Bibliográficas Iniciales
* Galperin, I., & Rivest, R. L. (1993). *Scapegoat trees*. Proceedings of the Fourth Annual ACM-SIAM Symposium on Discrete Algorithms (SODA '93), 165–174.
* Schwarz, K. (Stanford CS166). *Handout 09: Balanced Search Trees (WAVL, B+-Trees, Scapegoat Trees)*.
* Morin, P. *Open Data Structures (in Java)*, Capítulo 8: Scapegoat Trees.