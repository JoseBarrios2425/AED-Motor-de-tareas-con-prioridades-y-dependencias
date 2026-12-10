# Registro de Contribuciones (Rol A - Individual)

* **Integrante:** Rol A (Proyecto individual; el repositorio personal coincide con el integrado)
* **Repositorio:** `https://github.com/JoseBarrios2425/AED-Motor-de-tareas-con-prioridades-y-dependencias.git`
* **Alcance asignado:**
    * **Implementación propia:** S01, S07, S10, S11, S12, S13 y extensión CS166 (Scapegoat Trees).
    * **Adaptación con prueba propia (desde `CC-232-Java`):** S02, S03, S04, S05, S06, S08 y S09.

## Bitácora de avances y atribución

| Fecha      | Hito / Semana | Tarea realizada                                                                                                         | Archivos principales                                                                                                                                                                                                         | Prueba asociada | Origen / Atribución           | SHA corto |
|------------|---------------|-------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------|-------------------------------|---------|
| 2026-12-07 | H1            | Estructura inicial, `.gitignore`, scripts base, protocolo y declaraciones                                               | `.gitignore`, `DECLARACIONES.md`, `CONTRIBUTIONS.md`, `experiments/protocol.md`, `experiments/configuration.json`                                                                                                            | N/A             | Propio                        | 13df4b3 |
| 2026-12-09 | Semana 1      | Modelos base (`ContractException`,`Status`,`Task`), `DynamicArray`, `TaskLedger` y pruebas AAA                          | `src/g04/model/ContractException.java`, `src/g04/model/Status.java`, `src/g04/model/Task.java`, `src/g04/ds/DynamicArray.java`, `src/g04/ds/TaskLedger.java`, `tests/g04/tests/TestAssert.java`, `tests/g04/tests/S01Test.java`, `test.sh` | `S01Test`       | Propio                        | 5dffa98 |
| 2026-12-10 | Semana 2      | Listas enlazadas (`SLList` y `DLList`), historial `ExecutionHistory` para retirar registros provisionales y pruebas AAA | `src/g04/ds/SLList.java`, `src/g04/ds/DLList.java`, `src/g04/ds/ExecutionHistory.java`, `tests/g04/tests/S02Test.java`, `test.sh`                                                                                            | `S02Test`       | Adaptación de código de clase |         |