## Preguntas de análisis

### 1. ¿Por qué definir un Mono o un Flux no ejecuta su código? En la Demostracion y en sus trazas, ¿en qué momento y en qué hilo ocurre cada señal?

Los publicadores utilizados en la práctica presentan un comportamiento perezoso, por lo que su definición establece las operaciones que se ejecutarán cuando exista una suscripción.

En la demostración, `onSubscribe` se ejecutó en el hilo principal administrado por Maven. Las señales `onNext` emitieron los valores 10 y 20 en ese mismo hilo, mientras que `onError` interrumpió el Flux al procesar el tercer elemento, impidiendo su finalización normal.

El resultado del Mono se recibió desde el hilo `parallel-1` después de la demora programada de 200 ms. Esto permitió comprobar que el hilo principal continuó ejecutándose sin permanecer bloqueado durante la espera.

