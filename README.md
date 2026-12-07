## Preguntas de análisis

### 1. ¿Por qué definir un Mono o un Flux no ejecuta su código? En la Demostracion y en sus trazas, ¿en qué momento y en qué hilo ocurre cada señal?

Los publicadores utilizados en la práctica presentan un comportamiento perezoso, por lo que su definición establece las operaciones que se ejecutarán cuando exista una suscripción.

En la demostración, `onSubscribe` se ejecutó en el hilo principal administrado por Maven. Las señales `onNext` emitieron los valores 10 y 20 en ese mismo hilo, mientras que `onError` interrumpió el Flux al procesar el tercer elemento, impidiendo su finalización normal.

El resultado del Mono se recibió desde el hilo `parallel-1` después de la demora programada de 200 ms. Esto permitió comprobar que el hilo principal continuó ejecutándose sin permanecer bloqueado durante la espera.

### 2. ¿Por qué concatMap conserva el orden de las consultas? Compare los tiempos de su traza de éxito con los que obtendría con flatMap y explique qué prueba detecta la diferencia.

concatMap conserva el orden porque se suscribe a cada publicador interno únicamente después de que el anterior ha finalizado. En el experimento realizado, las tres incidencias se consultaron secuencialmente en 652 ms.

Por el contrario, flatMap permitió ejecutar las consultas concurrentemente en 233 ms, reduciendo el tiempo en un 64,26 %. Sin embargo, durante una de las ejecuciones se obtuvo el orden INC-003, INC-001 e INC-002, lo que evidenció que este operador no garantiza el orden de emisión.

La diferencia deberá verificarse mediante la prueba de éxito con StepVerifier y tiempo virtual, comprobando que las emisiones se produzcan secuencialmente en intervalos de 200 ms. La mutación de concatMap por flatMap deberá provocar el incumplimiento de las expectativas temporales de dicha prueba.

### 3. ¿En qué se distinguen la cancelación y la finalización normal? Indique qué eventos aparecen en cada traza, en qué sentido viaja cada señal y por qué después de cancelar no hay onComplete.

La finalización normal ocurre cuando la fuente termina de emitir todos sus datos y envía la señal onComplete hacia el consumidor. En el escenario de éxito se registraron FINALIZACION y CONSUMIDOR_COMPLETA después de recibir las tres incidencias.

La cancelación ocurre por decisión del consumidor y se propaga en sentido contrario, hacia la fuente. En el escenario de cancelación se registraron CANCELACION y CONSUMIDOR_CANCELA después de recibir INC-001.

No se produjo onComplete porque el consumidor interrumpió la suscripción antes de que el flujo finalizara naturalmente. Durante los 605 ms posteriores tampoco se recibieron nuevas incidencias.

### 4. ¿Qué indican los tiempos y los hilos de sus trazas? ¿Por qué un cambio de hilo, por sí solo, no demuestra que una espera sea no bloqueante, y qué evidencia de su proyecto sí lo respalda?

Los tiempos evidenciaron que las consultas se ejecutaron secuencialmente, con demoras cercanas a 200 ms. El escenario de éxito presentó una duración efectiva de 639 ms, el de error 426 ms y el de cancelación 208 ms.

Las suscripciones iniciales se realizaron en el hilo que ejecutó el método main, mientras que las respuestas se procesaron mediante los hilos parallel-N.

Un cambio de hilo no demuestra por sí solo que una operación sea no bloqueante, porque también podría ejecutarse una espera bloqueante en otro hilo. En el proyecto, el uso de Mono.delay y la aparición de MAIN_LIBRE antes de la primera emisión respaldaron que el hilo principal continuó ejecutándose durante la demora sin utilizar llamadas bloqueantes dentro de la canalización.
