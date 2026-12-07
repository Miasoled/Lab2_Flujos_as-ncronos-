### Verificación de las correcciones

**Fecha y hora:** 06/12/2026 – 15:04:23.

Después de corregir la ubicación de `ReactorDisponibleTest.java` y eliminar las clases de ejemplo generadas por Maven, se ejecutó nuevamente el comando `mvn clean test`.

La prueba de humo finalizó satisfactoriamente en 0,154 segundos, con una prueba ejecutada, cero fallos, cero errores y cero pruebas omitidas. El proceso completo finalizó con `BUILD SUCCESS` en 2,989 segundos.

El resultado confirmó que las dependencias de Project Reactor y JUnit 5 se integraron correctamente y que StepVerifier verificó la emisión ordenada de los valores A y B, seguida de la finalización normal del flujo.

**Punto de control 1:** Aprobado.

## Fase 2. Demostración de Mono, Flux, suscripción y señales

**Fecha y hora:** [Registrar hora actual].

### Actividad

Se preparó la clase `Demostracion.java` para comprobar la ejecución perezosa de los publicadores, la demora no bloqueante y las señales de datos y error.

### Predicción

Se espera que el mensaje de definición del Mono aparezca antes de la señal `onSubscribe`, debido a que la declaración del publicador no inicia su ejecución.

Después de la suscripción, se espera que el hilo principal continúe ejecutándose mientras transcurre la demora de 200 ms. El Flux deberá emitir los valores 10 y 20, seguidos de una señal `onError` al procesar el número 3.

No se espera observar la señal `onComplete` del Flux, debido a que el error interrumpe su ejecución. Finalmente, se espera recibir el saludo desde un hilo `parallel-N`.

### Resultado observado

Pendiente de ejecución.

### Problema encontrado

Durante la primera ejecución de la clase Demostracion se produjo un error en el plugin exec-maven-plugin, debido a que Maven intentó ejecutar la clase App, que todavía no había sido implementada.

### Acción correctiva

Se identificó la configuración de la clase principal en el archivo pom.xml y se decidió modificarla temporalmente para ejecutar la clase Demostracion, correspondiente a la segunda fase del laboratorio.

### Verificación

Pendiente de comprobar mediante una nueva ejecución.

### Predicción del experimento de cancelación

Se espera que al utilizar `take(1)` el consumidor reciba únicamente el primer elemento de la secuencia.

Cuando `doOnCancel` se encuentre antes de `take(1)`, se espera que registre la cancelación enviada hacia la fuente. Si se encuentra después, no deberá registrar dicha señal, porque `take(1)` genera una finalización normal hacia el consumidor.

Al utilizar `take(3)` con una fuente de tres elementos, se espera recibir todos los datos. Se comprobará mediante la ejecución real si se produce alguna señal de cancelación.

### Resultado observado

**Fecha y hora:** 06/12/2026 – 15:17:12.

Se comprobó que la definición del Mono no inició su ejecución hasta establecer la suscripción. El hilo que ejecutó el método principal continuó trabajando mientras se desarrollaba la demora asíncrona.

El Flux emitió los valores 10 y 20, seguido de la señal `onError` con el mensaje `falla en 3`. No se produjo la señal `onComplete`, lo que confirmó que ambas señales terminales son excluyentes.

El Mono entregó su resultado desde el hilo `parallel-1`, evidenciando el comportamiento asíncrono. La ejecución finalizó con `BUILD SUCCESS`.

### Problema encontrado

El plugin de ejecución de Maven registró una advertencia debido a que el hilo `parallel-1` permaneció activo después de finalizar la demostración. Esta situación incrementó el tiempo total de ejecución a 16,880 segundos.

### Acción correctiva propuesta

Se planteó liberar los recursos compartidos de Reactor mediante `Schedulers.shutdownNow()` al finalizar el método principal, fuera de la canalización reactiva.

### Resultado del experimento con take(1)

En la variante A se recibió únicamente el elemento A, seguido del mensaje `cancelacion observada`. Esto confirmó que el operador `doOnCancel`, ubicado antes de `take(1)`, detectó la cancelación propagada hacia la fuente.

En la variante B se recibió únicamente el elemento A, sin registrar la cancelación. Se comprobó que el observador ubicado después de `take(1)` no recibió esta señal, debido a que la canalización finalizó normalmente hacia el consumidor.

### Verificación de la liberación de recursos

Después de incorporar `Schedulers.shutdownNow()` al finalizar el método principal, se ejecutó nuevamente la demostración. No se observaron las advertencias anteriores relacionadas con la permanencia del hilo `parallel-1`, y se conservaron los resultados funcionales de la canalización.

### Resultado del experimento con take(3)

Se modificaron ambas variantes para recuperar los tres elementos de la fuente. En la variante A se recibieron los valores A, B y C, seguidos del mensaje `cancelacion observada`. En la variante B se recibieron los mismos tres valores, sin registrar la cancelación.

El resultado presentó una diferencia respecto al comportamiento anticipado en la guía. Se evidenció que `take(3)` puede cancelar la suscripción aguas arriba al alcanzar exactamente el límite solicitado, incluso cuando se han recibido todos los elementos de la fuente.

El experimento permitió comprender que la recepción de todos los datos no implica necesariamente que la fuente haya emitido una señal de finalización natural. Asimismo, se confirmó que la posición de `doOnCancel` determina si el operador puede observar la cancelación.

**Punto de control 2:** Aprobado.

## Fase 3. Modelo de dominio y registro de trazas

**Fecha y hora:** [Registrar].

### Actividad

Implementación del modelo de incidencias mediante un enum y un record, junto con una clase destinada al registro de eventos de la canalización reactiva.

### Predicción

Se espera que el modelo genere correctamente el resumen de cada incidencia y rechace la creación de objetos con identificador o estado nulo.

Se espera que la clase Traza registre el escenario, evento, identificador, tiempo relativo y nombre del hilo. Los eventos deberán presentar una estructura uniforme y los tiempos registrados durante la prueba no deberán disminuir.

Como la comprobación inicial se realizará desde el método principal sin operadores asíncronos, se espera que ambos eventos se registren en el hilo que ejecuta dicho método.

### Resultado observado

Pendiente de ejecución.

### Resultado observado

**Fecha y hora:** 07/12/2026 – 10:13:13.

Se comprobó que el record Incidencia generó correctamente el resumen `INC-002 - EN_PROCESO`. La clase Traza registró los eventos INICIO_CONSULTA y DATO_EMITIDO con tiempos relativos de 0 y 1 milisegundos, respectivamente.

Ambos eventos se ejecutaron en el hilo `ec.edu.espe.pa.reactivo.PruebaModelo.main()`, debido a que esta comprobación no incorporó operaciones asíncronas. Se verificó la estructura uniforme de las columnas y la inclusión del detalle opcional.

Maven compiló cinco archivos Java y finalizó con BUILD SUCCESS en 1,684 segundos.

### Problemas encontrados y correcciones

Inicialmente, el método resumen() devolvió un valor nulo porque su implementación estaba incompleta. Posteriormente, se produjo un error de compilación al utilizar una variable no declarada dentro de Objects.requireNonNull().

Se corrigió la referencia al atributo estado, se implementó la concatenación del resumen y se completaron las operaciones de cálculo, formato, almacenamiento e impresión de las trazas.

También se parametrizó la clase principal del plugin de ejecución de Maven para facilitar la ejecución de las clases temporales sin modificar repetidamente el archivo pom.xml.

### Validación de atributos nulos

Se comprobó que el constructor del record Incidencia rechazó la creación de objetos con identificadores o estados nulos. Las excepciones generadas presentaron los mensajes `El id es obligatorio` y `El estado es obligatorio`, respectivamente.

Estos resultados confirmaron que las validaciones mediante Objects.requireNonNull() funcionaron correctamente y garantizaron que las incidencias no se construyeran con atributos obligatorios ausentes.

Después de finalizar las comprobaciones, se eliminó la clase temporal PruebaModelo.java y se ejecutó mvn clean test. Se obtuvo una prueba aprobada, sin fallos ni errores, con un tiempo total de 2,603 segundos.

Los cambios se registraron mediante el commit d49555d y se publicaron correctamente en el repositorio remoto.

**Punto de control 3:** Aprobado.

### Resultado observado

**Fecha y hora:** 07/12/2026 – 10:26:17.

Se comprobó que la definición del Mono no produjo registros antes de establecer la suscripción, obteniéndose cero trazas iniciales.

En el modo NORMAL, la consulta de INC-001 comenzó a los 73 ms y emitió su resultado a los 289 ms, con una duración efectiva de 216 ms. El resultado se recibió desde el hilo parallel-1, mientras el hilo principal continuó ejecutándose.

En el modo FALLO_INC_002, la consulta generó una excepción IllegalStateException después de 218 ms, con el mensaje Consulta fallida: INC-002, desde el hilo parallel-2.

Los resultados confirmaron que Mono.delay permitió simular una demora sin bloquear el hilo y que flatMap ejecutó la búsqueda después de la espera programada.

Maven compiló siete archivos Java y finalizó con BUILD SUCCESS en 2,465 segundos, sin advertencias relacionadas con la permanencia de hilos.

**Punto de control 4:** Aprobado.

## Fase 5. Flujo de resúmenes con concatMap

**Fecha y hora:** [Registrar].

### Actividad

Construcción de una canalización reactiva para consultar las tres incidencias de manera secuencial, transformar los resultados y registrar las señales mediante los operadores doOn.

### Predicción

Se espera que concatMap ejecute las consultas en el orden INC-001, INC-002 e INC-003, iniciando cada una después de finalizar la anterior.

Los resultados deberán emitirse aproximadamente a los 200, 400 y 600 ms desde el inicio de la secuencia de consultas. La primera suscripción deberá registrarse en el hilo principal y las emisiones posteriores podrán ejecutarse en hilos parallel-N.

Al sustituir temporalmente concatMap por flatMap, se espera que las consultas se inicien de manera concurrente, reduciendo el tiempo total de ejecución, pero sin garantizar el orden de emisión.

### Resultado observado

Pendiente de ejecución.

### Resultado observado

**Fecha:** 07/12/2026.

En el experimento con concatMap, las consultas de INC-001, INC-002 e INC-003 comenzaron a los 50, 281 y 488 ms, respectivamente. Los resultados se emitieron a los 276, 486 y 702 ms, manteniendo el orden establecido.

Se comprobó que cada consulta comenzó después de la emisión del resultado anterior. La duración efectiva del flujo fue de 652 ms.

Al sustituir temporalmente concatMap por flatMap, las tres consultas comenzaron a los 133, 138 y 139 ms, evidenciando una ejecución concurrente. El flujo finalizó con una duración efectiva de 233 ms, lo que representó una reducción del tiempo del 64,26 %.

En la primera ejecución con flatMap, las incidencias se emitieron en el orden INC-003, INC-001 e INC-002. En la segunda ejecución conservaron el orden original. Esta diferencia confirmó que flatMap no garantiza el orden de emisión, aunque todas las consultas tengan la misma demora programada.

También se comprobó que el hilo principal continuó ejecutándose después de la suscripción y que los resultados fueron procesados mediante los hilos parallel-N.

### Comparación con la predicción

Los resultados coincidieron con la predicción inicial. concatMap mantuvo la ejecución secuencial, mientras que flatMap permitió iniciar las consultas concurrentemente y presentó variaciones en el orden de emisión.

### Evidencias

- evidencias/concatmap.txt
- evidencias/flatmap.txt
- Capturas de las ejecuciones secuenciales y concurrentes.

### Decisión técnica

Se determinó conservar concatMap como operador definitivo, debido a que el laboratorio requiere garantizar el orden y la ejecución secuencial de las consultas.

## Fase 6. Ejecución de los tres escenarios con trazas

**Fecha y hora:** [Registrar].

### Actividad

Implementación de la clase App mediante BaseSubscriber para controlar la recepción de datos, la finalización normal, los errores y la cancelación de la suscripción.

### Predicción del escenario de éxito

Se espera recibir las tres incidencias en orden, con intervalos aproximados de 200 ms. Después de recibir INC-003 deberán registrarse los eventos FINALIZACION y CONSUMIDOR_COMPLETA.

### Predicción del escenario de error

Se espera recibir INC-001 correctamente. Al consultar INC-002 deberá producirse una excepción IllegalStateException con el mensaje Consulta fallida: INC-002. No deberá iniciarse la consulta de INC-003 ni registrarse una finalización normal.

### Predicción del escenario de cancelación

Se espera que el consumidor reciba INC-001 y cancele inmediatamente la suscripción. Deberán registrarse los eventos CANCELACION y CONSUMIDOR_CANCELA, sin recibir nuevas incidencias ni señales de error o finalización normal.

Durante los tres escenarios se espera que la suscripción inicial se produzca en el hilo principal y que las respuestas se procesen mediante los hilos parallel-N.

### Resultados observados

Pendiente de ejecución.

### Resultados observados

**Fecha:** 07/12/2026.

**Escenario de éxito:** Se recibieron las tres incidencias en el orden establecido. La duración efectiva del flujo fue de 639 ms y se registraron los eventos FINALIZACION y CONSUMIDOR_COMPLETA a los 692 ms.

**Escenario de error:** Se recibió INC-001 correctamente y la consulta de INC-002 produjo una excepción IllegalStateException con el mensaje Consulta fallida: INC-002. La duración efectiva fue de 426 ms. No se inició INC-003 ni se registró una finalización normal.

**Escenario de cancelación:** El consumidor recibió INC-001 y canceló la suscripción a los 267 ms del tiempo relativo, con una duración efectiva de 208 ms. Se registraron CANCELACION y CONSUMIDOR_CANCELA. Durante los 605 ms posteriores no se observaron nuevas consultas ni emisiones.

### Comparación con la predicción

Los tres escenarios coincidieron con las predicciones iniciales. Se comprobó que la finalización normal, el error y la cancelación presentan comportamientos diferentes dentro de la canalización reactiva.

En los tres casos, el evento MAIN_LIBRE apareció antes de la primera emisión, lo que respaldó el comportamiento no bloqueante de la demora simulada.

### Evidencias

- evidencias/traza-exito.txt
- evidencias/traza-error.txt
- evidencias/traza-cancelacion.txt

**Punto de control 6:** Comportamiento funcional aprobado.


