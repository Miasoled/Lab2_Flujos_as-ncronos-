# Laboratorio 2.2 — Flujos asíncronos con Project Reactor

## Datos generales

- **Estudiante:** Jacqueline Lisseth Torres Getial
- **Institución:** Universidad de las Fuerzas Armadas ESPE, sede Santo Domingo
- **Asignatura:** Programación Avanzada
- **Docente:** Ing. John Javier Cruz Garzón
- **NRC:** 32808
- **Práctica:** 4
- **Fecha de ejecución:** 6 y 7 de diciembre de 2026
- **Repositorio:** https://github.com/Miasoled/Lab2_Flujos_as-ncronos-

## Propósito

Se desarrolló un servicio de consultas simuladas de incidencias mediante Project Reactor. Se verificó la ejecución perezosa, la demora no bloqueante, la composición secuencial y el comportamiento de las señales de éxito, error y cancelación. La validación combinó trazas reales, pruebas con tiempo virtual y mutaciones manuales.

## Requisitos y ejecución

- Java 21 (JDK).
- Maven 3.9 o superior en la serie 3.x.
- Reactor BOM 2025.0.9, Reactor Core y reactor-test 3.8.9.
- JUnit Jupiter 5.11.4, Maven Surefire 3.5.2 y Exec Maven Plugin 3.5.0.

Las versiones exactas del JDK y de Maven instalados deben consultarse en la salida de `mvn -v`; no se atribuye una revisión específica sin su registro.

Desde la raíz del proyecto, ejecutar en PowerShell:

```powershell
mvn -v
mvn dependency:tree
mvn clean test
mvn clean compile exec:java '-Dexec.args=EXITO'
mvn clean compile exec:java '-Dexec.args=ERROR'
mvn clean compile exec:java '-Dexec.args=CANCELACION'
mvn clean compile exec:java '-Dexec.args=TODOS'
```

Para reproducir la demostración inicial:

```powershell
mvn compile exec:java '-Dexec.mainClass=ec.edu.espe.pa.reactivo.Demostracion'
```

Las clases temporales PruebaModelo, PruebaServicio y PruebaFlujo se retiraron después de las comprobaciones; sus resultados se conservan como evidencias y no se necesitan para ejecutar App.

## Descripción de la solución

| Componente                    | Responsabilidad                                                                                                            |
| ----------------------------- | -------------------------------------------------------------------------------------------------------------------------- |
| Incidencia y EstadoIncidencia | Representación de datos, validación de atributos y formato ID - ESTADO.                                                    |
| ServicioIncidencias           | Consulta individual con Mono.delay de 200 ms, búsqueda y simulación del fallo de INC-002.                                  |
| FlujoResumenes                | Composición de tres consultas con concatMap, transformación mediante map y observación mediante cinco operadores doOn.     |
| Traza                         | Registro del escenario, evento, identificador, tiempo relativo, hilo y detalle opcional.                                   |
| App                           | Suscripción con BaseSubscriber y ejecución de los tres escenarios; cancelación tras la primera emisión cuando corresponde. |
| Demostracion                  | Ejercicios de suscripción, señales y ubicación de doOnCancel respecto de take.                                             |

La consulta se devuelve sin suscribirse. Mono.delay programa una emisión posterior y flatMap encadena la búsqueda individual. En el flujo exterior, concatMap garantiza una única consulta interna activa a la vez. La espera con CountDownLatch se utiliza en el borde de la aplicación para impedir que el proceso termine antes de observar las señales; no forma parte de la canalización. Los recursos compartidos de Reactor se liberan al finalizar la aplicación.

## Bitácora resumida

| Fase | Expectativa y resultado                                                | Corrección o decisión                                                                                   |
| ---- | ---------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------- |
| 1    | Dependencias compatibles; prueba de humo aprobada.                     | Trasladar la prueba a src/test/java y retirar AppTest antiguo.                                          |
| 2    | Emisiones 10 y 20, error en 3 y saludo asíncrono.                      | Configurar clase principal y liberar schedulers; take(3) también canceló aguas arriba en la variante A. |
| 3    | Resumen válido, trazas uniformes y rechazo de nulos.                   | Completar resumen, validaciones y formato.                                                              |
| 4    | Sin trazas antes de suscribir; demora real de 216 ms y fallo a 218 ms. | Conservar Mono.delay y los modos de simulación.                                                         |
| 5    | concatMap secuencial (652 ms), flatMap concurrente (233 ms).           | Restaurar concatMap para cumplir la secuencialidad.                                                     |
| 6    | Tres escenarios con señales diferenciadas.                             | Cancelar desde el consumidor y observar 605 ms adicionales.                                             |
| 7    | Siete pruebas aprobadas; cuatro mutaciones detectadas.                 | Corregir detección de pruebas y restaurar código después de mutaciones.                                 |
| 8    | Documentación revisada.                                                | Pendiente comprobar ZIP extraído y registrar commit de cierre.                                          |

La bitácora completa se encuentra en [evidencias/bitacora.md](evidencias/bitacora.md).

## Trazas de ejecución

A continuación se reproducen las trazas conservadas, no los tiempos de una ejecución nueva.

### EXITO

Las tres consultas se ejecutaron en secuencia y finalizaron a 692 ms relativos. Desde el primer inicio (53 ms), la duración efectiva fue 639 ms.

Archivo: [evidencias/traza-exito.txt](evidencias/traza-exito.txt).

```text
=== EXITO ===
escenario=EXITO | evento=SUSCRIPCION        | id=-       | t=  50 ms | hilo=ec.edu.espe.pa.reactivo.App.main()
escenario=EXITO | evento=INICIO_CONSULTA    | id=INC-001 | t=  53 ms | hilo=ec.edu.espe.pa.reactivo.App.main()
escenario=EXITO | evento=MAIN_LIBRE         | id=-       | t=  56 ms | hilo=ec.edu.espe.pa.reactivo.App.main()
escenario=EXITO | evento=DATO_EMITIDO       | id=INC-001 | t= 274 ms | hilo=parallel-1 | detalle=INC-001 - ABIERTA
escenario=EXITO | evento=CONSUMIDOR_RECIBE  | id=INC-001 | t= 274 ms | hilo=parallel-1 | detalle=INC-001 - ABIERTA
escenario=EXITO | evento=INICIO_CONSULTA    | id=INC-002 | t= 274 ms | hilo=parallel-1
escenario=EXITO | evento=DATO_EMITIDO       | id=INC-002 | t= 489 ms | hilo=parallel-2 | detalle=INC-002 - EN_PROCESO
escenario=EXITO | evento=CONSUMIDOR_RECIBE  | id=INC-002 | t= 490 ms | hilo=parallel-2 | detalle=INC-002 - EN_PROCESO
escenario=EXITO | evento=INICIO_CONSULTA    | id=INC-003 | t= 490 ms | hilo=parallel-2
escenario=EXITO | evento=DATO_EMITIDO       | id=INC-003 | t= 691 ms | hilo=parallel-3 | detalle=INC-003 - CERRADA
escenario=EXITO | evento=CONSUMIDOR_RECIBE  | id=INC-003 | t= 692 ms | hilo=parallel-3 | detalle=INC-003 - CERRADA
escenario=EXITO | evento=FINALIZACION       | id=-       | t= 692 ms | hilo=parallel-3
escenario=EXITO | evento=CONSUMIDOR_COMPLETA | id=-       | t= 692 ms | hilo=parallel-3
```

### ERROR

INC-001 se emitió a 289 ms y el error de INC-002 a 507 ms. No se inició INC-003. La duración efectiva fue 426 ms.

Archivo: [evidencias/traza-error.txt](evidencias/traza-error.txt).

```text
=== ERROR ===
escenario=ERROR | evento=SUSCRIPCION        | id=-       | t=  75 ms | hilo=ec.edu.espe.pa.reactivo.App.main()
escenario=ERROR | evento=INICIO_CONSULTA    | id=INC-001 | t=  81 ms | hilo=ec.edu.espe.pa.reactivo.App.main()
escenario=ERROR | evento=MAIN_LIBRE         | id=-       | t=  87 ms | hilo=ec.edu.espe.pa.reactivo.App.main()
escenario=ERROR | evento=DATO_EMITIDO       | id=INC-001 | t= 289 ms | hilo=parallel-1 | detalle=INC-001 - ABIERTA
escenario=ERROR | evento=CONSUMIDOR_RECIBE  | id=INC-001 | t= 289 ms | hilo=parallel-1 | detalle=INC-001 - ABIERTA
escenario=ERROR | evento=INICIO_CONSULTA    | id=INC-002 | t= 289 ms | hilo=parallel-1
escenario=ERROR | evento=ERROR              | id=-       | t= 507 ms | hilo=parallel-2 | detalle=IllegalStateException: Consulta fallida: INC-002
escenario=ERROR | evento=CONSUMIDOR_ERROR   | id=-       | t= 507 ms | hilo=parallel-2 | detalle=Consulta fallida: INC-002
```

### CANCELACION

Se canceló a 267 ms, 208 ms después del primer inicio. No se registraron nuevas emisiones durante los 605 ms posteriores.

Archivo: [evidencias/traza-cancelacion.txt](evidencias/traza-cancelacion.txt).

```text
=== CANCELACION ===
escenario=CANCELACION | evento=SUSCRIPCION        | id=-       | t=  56 ms | hilo=ec.edu.espe.pa.reactivo.App.main()
escenario=CANCELACION | evento=INICIO_CONSULTA    | id=INC-001 | t=  59 ms | hilo=ec.edu.espe.pa.reactivo.App.main()
escenario=CANCELACION | evento=MAIN_LIBRE         | id=-       | t=  62 ms | hilo=ec.edu.espe.pa.reactivo.App.main()
escenario=CANCELACION | evento=DATO_EMITIDO       | id=INC-001 | t= 265 ms | hilo=parallel-1 | detalle=INC-001 - ABIERTA
escenario=CANCELACION | evento=CONSUMIDOR_RECIBE  | id=INC-001 | t= 265 ms | hilo=parallel-1 | detalle=INC-001 - ABIERTA
escenario=CANCELACION | evento=CANCELACION        | id=-       | t= 267 ms | hilo=parallel-1
escenario=CANCELACION | evento=CONSUMIDOR_CANCELA | id=-       | t= 267 ms | hilo=parallel-1
escenario=CANCELACION | evento=FIN_OBSERVACION    | id=-       | t= 872 ms | hilo=ec.edu.espe.pa.reactivo.App.main()
```

## Preguntas de análisis

### 1. ¿Por qué definir un Mono o un Flux no ejecuta su código? ¿Cuándo y en qué hilo ocurre cada señal?

Los publicadores fríos construidos en la práctica difirieron las operaciones hasta la suscripción. En Demostracion, onSubscribe se registró en el hilo que ejecutaba main; el Flux síncrono emitió 10 y 20 y luego onError al procesar 3, sin onComplete. El Mono entregó el saludo en parallel-1 después de la demora. El mensaje de continuidad del hilo principal apareció antes del saludo. Esto no significa que toda expresión Java usada al construir un publicador sea perezosa: las operaciones que deben diferirse tienen que situarse dentro de la composición reactiva.

### 2. ¿Por qué concatMap conserva el orden? Compare con flatMap y explique qué prueba detectó la diferencia.

concatMap se suscribe al siguiente publicador interno después de finalizar el anterior. En el experimento se registraron 652 ms desde el inicio de la primera consulta hasta la finalización, frente a 233 ms con flatMap, una reducción del 64,26 %. La evidencia conservada muestra que flatMap inició las tres consultas a 133, 138 y 139 ms y emitió a 360, 364 y 364 ms; aunque las emisiones conservaron el orden en esa ejecución, el operador no lo garantiza. La traza de la primera ejecución fuera de orden no se conserva y no se presenta como evidencia verificable.

La mutación produjo tres pruebas fallidas: éxito por finalización prematura, error por excepción anticipada y cancelación por el inicio de INC-002 antes de cancelar. Por ello se restauró concatMap.

### 3. ¿En qué se distinguen cancelación y finalización normal?

onComplete viaja desde el publicador al consumidor, después de terminar las emisiones. En éxito se registraron FINALIZACION y CONSUMIDOR_COMPLETA. En cambio, cancel viaja desde el consumidor hacia la fuente por la suscripción. En cancelación se registraron CANCELACION y CONSUMIDOR_CANCELA después de INC-001, sin onComplete ni nuevas emisiones durante la observación posterior de 605 ms. No se requiere que una suscripción cancelada produzca una señal terminal hacia el consumidor.

### 4. ¿Qué indican los tiempos y los hilos? ¿Qué respalda el comportamiento no bloqueante?

Los tiempos efectivos fueron 639 ms en éxito, 426 ms en error y 208 ms hasta cancelar. El primer inicio se registró en el hilo de main y las respuestas en parallel-N. Cambiar de hilo no prueba que una operación sea no bloqueante: también podría bloquearse un hilo secundario. El uso de Mono.delay, la ausencia de esperas bloqueantes dentro del flujo y MAIN_LIBRE antes de la primera emisión respaldan el comportamiento de la espera simulada. No se realizó una medición de saturación de hilos ni una prueba de carga.

## Resultados de las pruebas automatizadas

| Prueba                    | Resultado esperado                        | Obtenido |
| ------------------------- | ----------------------------------------- | -------- |
| Disponibilidad de Reactor | A, B y finalización                       | Aprobada |
| Éxito                     | Emisiones a 200, 400 y 600 ms virtuales   | Aprobada |
| Error                     | INC-001 y excepción a 400 ms; sin INC-003 | Aprobada |
| Cancelación               | Cancelación a 200 ms, sin iniciar INC-002 | Aprobada |
| Demora individual         | Emisión a 200 ms                          | Aprobada |
| Error individual          | Excepción a 200 ms                        | Aprobada |
| Ejecución perezosa        | Sin trazas antes de suscribir             | Aprobada |

Resultado definitivo del 07/12/2026 a las 14:46:36:

```text
Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 2.872 s
```

## Pruebas de mutación

| Mutación           | Fallos | Diagnóstico                                                   | Evidencia                |
| ------------------ | -----: | ------------------------------------------------------------- | ------------------------ |
| Mensaje incorrecto |      2 | Discrepancia entre mensaje esperado y obtenido                | mutacion-mensaje.txt     |
| Sin doOnCancel     |      1 | Ausencia de CANCELACION                                       | mutacion-cancelacion.txt |
| Demora de 100 ms   |      5 | Señales anticipadas durante expectNoEvent                     | mutacion-demora.txt      |
| flatMap            |      3 | Finalización y error anticipados; consulta posterior iniciada | mutacion-flatmap.txt     |
| Código restaurado  |      0 | Siete pruebas aprobadas                                       | mvn-test.txt             |

Se detectaron las cuatro mutaciones deliberadas. Los errores accidentales de compilación no se contabilizaron como detecciones. El 100 % corresponde únicamente a estas cuatro modificaciones, no a una medición exhaustiva de cobertura.

## Preguntas de evaluación

### 1. ¿Qué diferencia hay entre Mono y Flux y por qué se utilizan ambos?

Mono emite cero o un elemento; Flux puede emitir cero o múltiples elementos. consultar devuelve Mono<Incidencia> porque busca una sola incidencia. resumenes devuelve Flux<String> porque compone las consultas de tres identificadores y transforma cada resultado en una línea. Ambos admiten finalización normal o error.

### 2. ¿Por qué Mono.delay no bloquea mientras Thread.sleep sí? ¿Qué ocurriría con parallel-N?

Mono.delay programa una emisión futura mediante un scheduler sin exigir que un hilo permanezca suspendido durante el intervalo. Thread.sleep suspende el hilo que lo invoca. Si se introdujera dentro del flujo, ocuparía los hilos de parallel durante las esperas y reduciría su capacidad para procesar otras tareas.

### 3. ¿Por qué no se emite INC-003 en error? ¿Qué cambiaría con onErrorResume?

El error de INC-002 termina la canalización concatMap antes de suscribirse a la tercera consulta. Una recuperación dentro de concatMap podría convertir ese error individual en un publicador alternativo y permitir continuar con INC-003. Después de concatMap, onErrorResume reemplazaría el flujo ya terminado por otro publicador; no reanudaría automáticamente las consultas originales. El escenario de recuperación fue opcional y no se implementó.

### 4. ¿Por qué doOnCancel debe ubicarse aguas arriba? Dé un ejemplo.

La cancelación viaja hacia la fuente. En fuente.doOnCancel(...).take(1), take cancela la fuente tras el primer elemento y el observador registra la señal. En fuente.take(1).doOnCancel(...), el consumidor recibe una finalización normal y ese observador no registra la cancelación interna de take. El experimento lo confirmó incluso con take(3) y una fuente de tres elementos en la variante A.

### 5. ¿Qué ventajas tiene withVirtualTime y por qué construir el flujo dentro del proveedor?

Permite controlar el reloj y comprobar los intervalos sin esperar los 600 ms reales del escenario de éxito. Se construye el publicador dentro del proveedor para que los operadores temporales utilicen el scheduler virtual instalado por StepVerifier. expectSubscription consume la señal inicial; expectNoEvent(199 ms) comprueba ausencia de señales y thenAwait(1 ms) completa la demora. El límite de verify evita esperas indefinidas.

### 6. ¿Qué confirma PublisherProbe.assertWasCancelled que no confirma thenCancel por sí solo?

thenCancel ordena al suscriptor de prueba cancelar. PublisherProbe.assertWasCancelled verifica que la cancelación llegó al publicador instrumentado. No demuestra por sí solo que todos los recursos internos se liberaron, por lo que también se verificó la ausencia de nuevas consultas y el evento CANCELACION en las trazas.

## Reflexión personal

**Completar con las propias palabras de la estudiante antes de entregar:** identificar el paso que resultó más difícil, el error que aportó mayor aprendizaje y qué se haría distinto. Como base factual, se puede considerar la detección inicial de cero pruebas del servicio, los errores de compilación de las mutaciones o la diferencia observada entre take(1) y take(3). No se atribuye una experiencia personal que no haya sido confirmada.

## Conclusiones

La demora de 200 ms se implementó con Mono.delay, y la ausencia de trazas antes de suscribir junto con MAIN_LIBRE antes de las emisiones permitió diferenciar la definición del flujo de su ejecución. Las tres consultas se completaron en 639 ms efectivos en el escenario de éxito.

La concurrencia redujo la duración experimental de 652 a 233 ms, pero permitió iniciar las tres consultas simultáneamente. Se conservó concatMap porque el orden de emisión y el inicio secuencial eran requisitos del servicio, particularmente ante errores y cancelaciones.

Las siete pruebas aprobadas y las cuatro mutaciones detectadas demostraron que las verificaciones cubrieron valores, señales, restricciones temporales y cancelación, dentro de los escenarios estudiados. La restauración final produjo cero fallos y un BUILD SUCCESS en 2,872 s.

## Recomendaciones

Mantener la suscripción en el consumidor, conservar la demora no bloqueante y utilizar operadores de composición según los requisitos de secuencialidad. Verificar los intervalos con tiempo virtual y límites máximos de ejecución. Durante las mutaciones, modificar una sola condición, conservar el registro original y restaurar el código antes del siguiente experimento. Evitar scripts de reemplazo que alteren la codificación o la sintaxis de los archivos Java.

## Registro de uso de inteligencia artificial

Durante el desarrollo de la práctica se utilizó ChatGPT como herramienta de asistencia técnica y académica para la resolución de consultas, la comprensión de conceptos de programación reactiva, la orientación mediante ejemplos de implementación y la identificación de problemas relacionados con Maven, Project Reactor y JUnit 5.

La asistencia también contribuyó al análisis de errores de compilación, la interpretación de las trazas, la revisión de los resultados de las pruebas automatizadas y la mejora de la redacción del informe de laboratorio.

Las sugerencias recibidas se comprobaron mediante la ejecución del proyecto, el análisis de las evidencias y las pruebas automatizadas. Algunas recomendaciones relacionadas con la modificación de archivos mediante PowerShell requirieron correcciones debido a problemas de codificación y sintaxis.

La validación final se realizó mediante la ejecución de los tres escenarios reactivos y las siete pruebas automatizadas, obteniendo resultados satisfactorios.

## Evidencias y cierre

Los archivos de ejecución se conservan en `evidencias/`. El historial de Git documentó las siete fases técnicas hasta el commit `a510768`. La fase 8 se cerrará tras comprobar el archivo `LAB22_Torres_Jacqueline.zip` extraído en una carpeta nueva, con las siete pruebas aprobadas. No se afirma que la comprobación o la entrega en Moodle ya se hayan realizado.
