# Bitácora de desarrollo — Laboratorio 2.2

**Estudiante:** Jacqueline Lisseth Torres Getial  
**Asignatura:** Programación Avanzada — NRC 32808  
**Periodo de ejecución:** 06–07/12/2026.

Las fechas corresponden a las ejecuciones conservadas. Las predicciones que no estaban documentadas se identifican como reconstrucciones retrospectivas; no se les asignó una hora inventada.

## Fase 1. Preparación del proyecto Maven

**Fecha:** 06/12/2026.

### Actividad y predicción reconstruida

Se configuró el proyecto Maven con Java 21, Reactor Core, reactor-test y JUnit 5. Se esperaba que el árbol de dependencias mostrara Reactor 3.8.9 y que la prueba de humo verificara dos emisiones y una finalización normal. Esta expectativa se reconstruyó a partir de la guía.

### Problemas y correcciones

La prueba de humo se ubicó inicialmente en el directorio de producción, lo que provocó errores de compilación. Se trasladó a src/test/java. Después, AppTest.java generó siete errores relacionados con junit.framework; se eliminaron las clases de ejemplo incompatibles y se conservó la prueba basada en JUnit 5. El árbol de dependencias finalizó correctamente a las 14:58:43, con Reactor Core y reactor-test 3.8.9.

### Verificación de las correcciones

**Fecha y hora:** 06/12/2026 – 15:04:23.

Después de corregir la ubicación de `ReactorDisponibleTest.java` y eliminar las clases de ejemplo generadas por Maven, se ejecutó nuevamente el comando `mvn clean test`.

La prueba de humo finalizó satisfactoriamente en 0,154 segundos, con una prueba ejecutada, cero fallos, cero errores y cero pruebas omitidas. El proceso completo finalizó con `BUILD SUCCESS` en 2,989 segundos.

El resultado confirmó que las dependencias de Project Reactor y JUnit 5 se integraron correctamente y que StepVerifier verificó la emisión ordenada de los valores A y B, seguida de la finalización normal del flujo.

**Punto de control 1:** Aprobado.

## Fase 2. Demostración de Mono, Flux, suscripción y señales

### Actividad

Se preparó la clase `Demostracion.java` para comprobar la ejecución perezosa de los publicadores, la demora no bloqueante y las señales de datos y error.

### Predicción

Se espera que el mensaje de definición del Mono aparezca antes de la señal `onSubscribe`, debido a que la declaración del publicador no inicia su ejecución.

Después de la suscripción, se espera que el hilo principal continúe ejecutándose mientras transcurre la demora de 200 ms. El Flux deberá emitir los valores 10 y 20, seguidos de una señal `onError` al procesar el número 3.

No se espera observar la señal `onComplete` del Flux, debido a que el error interrumpe su ejecución. Finalmente, se espera recibir el saludo desde un hilo `parallel-N`.

### Problema encontrado

Durante la primera ejecución de la clase Demostracion se produjo un error en el plugin exec-maven-plugin, debido a que Maven intentó ejecutar la clase App, que todavía no había sido implementada.

### Acción correctiva

Se identificó la configuración de la clase principal en el archivo pom.xml y se decidió modificarla temporalmente para ejecutar la clase Demostracion, correspondiente a la segunda fase del laboratorio.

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

### Acción correctiva

Se decidió liberar los recursos compartidos de Reactor mediante `Schedulers.shutdownNow()` al finalizar el método principal, fuera de la canalización reactiva.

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

### Actividad

Implementación del modelo de incidencias mediante un enum y un record, junto con una clase destinada al registro de eventos de la canalización reactiva.

### Predicción

Se espera que el modelo genere correctamente el resumen de cada incidencia y rechace la creación de objetos con identificador o estado nulo.

Se espera que la clase Traza registre el escenario, evento, identificador, tiempo relativo y nombre del hilo. Los eventos deberán presentar una estructura uniforme y los tiempos registrados durante la prueba no deberán disminuir.

Como la comprobación inicial se realizará desde el método principal sin operadores asíncronos, se espera que ambos eventos se registren en el hilo que ejecuta dicho método.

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

## Fase 4. Consulta simulada con Mono.delay

**Fecha:** 07/12/2026.

### Actividad y predicción reconstruida

Se implementó ServicioIncidencias con los modos NORMAL y FALLO_INC_002. El comportamiento esperado era que definir la consulta no generara trazas, que la suscripción registrara INICIO_CONSULTA y que el resultado o la excepción se emitieran aproximadamente 200 ms después, sin detener el hilo principal. Esta predicción se reconstruyó a partir del requisito de la guía; no se dispone de una nota previa fechada de esta fase.

### Resultado observado

**Fecha y hora:** 07/12/2026 – 10:26:17.

Se comprobó que la definición del Mono no produjo registros antes de establecer la suscripción, obteniéndose cero trazas iniciales.

En el modo NORMAL, la consulta de INC-001 comenzó a los 73 ms y emitió su resultado a los 289 ms, con una duración efectiva de 216 ms. El resultado se recibió desde el hilo parallel-1, mientras el hilo principal continuó ejecutándose.

En el modo FALLO_INC_002, la consulta generó una excepción IllegalStateException después de 218 ms, con el mensaje Consulta fallida: INC-002, desde el hilo parallel-2.

Los resultados confirmaron que Mono.delay permitió simular una demora sin bloquear el hilo y que flatMap ejecutó la búsqueda después de la espera programada.

Maven compiló siete archivos Java y finalizó con BUILD SUCCESS en 2,465 segundos, sin advertencias relacionadas con la permanencia de hilos.

**Punto de control 4:** Aprobado.

## Fase 5. Flujo de resúmenes con concatMap

### Actividad

Construcción de una canalización reactiva para consultar las tres incidencias de manera secuencial, transformar los resultados y registrar las señales mediante los operadores doOn.

### Predicción

Se espera que concatMap ejecute las consultas en el orden INC-001, INC-002 e INC-003, iniciando cada una después de finalizar la anterior.

Los resultados deberán emitirse aproximadamente a los 200, 400 y 600 ms desde el inicio de la secuencia de consultas. La primera suscripción deberá registrarse en el hilo principal y las emisiones posteriores podrán ejecutarse en hilos parallel-N.

Al sustituir temporalmente concatMap por flatMap, se espera que las consultas se inicien de manera concurrente, reduciendo el tiempo total de ejecución, pero sin garantizar el orden de emisión.

### Resultado observado

**Fecha:** 07/12/2026.

En el experimento con concatMap, las consultas de INC-001, INC-002 e INC-003 comenzaron a los 50, 281 y 488 ms, respectivamente. Los resultados se emitieron a los 276, 486 y 702 ms, manteniendo el orden establecido.

Se comprobó que cada consulta comenzó después de la emisión del resultado anterior. La duración efectiva del flujo fue de 652 ms.

Al sustituir temporalmente concatMap por flatMap, las tres consultas comenzaron a los 133, 138 y 139 ms, evidenciando una ejecución concurrente. El flujo finalizó con una duración efectiva de 233 ms, lo que representó una reducción del tiempo del 64,26 %.

La primera ejecución se anotó como fuera de orden, pero no se conservó su registro original. La evidencia disponible (flatmap.txt) muestra INC-001 a 360 ms e INC-002 e INC-003 a 364 ms. Aunque esta ejecución conservó el orden, el inicio concurrente de las consultas demuestra que no se respetó la secuencialidad requerida. flatMap no garantiza el orden de emisión.

También se comprobó que el hilo principal continuó ejecutándose después de la suscripción y que los resultados fueron procesados mediante los hilos parallel-N.

### Comparación con la predicción

Los resultados coincidieron con la predicción inicial. concatMap mantuvo la ejecución secuencial, mientras que flatMap permitió iniciar las consultas concurrentemente y presentó variaciones en el orden de emisión.

### Evidencias

- evidencias/concatmap.txt
- evidencias/flatmap.txt
- Capturas de las ejecuciones secuenciales y concurrentes.

### Decisión técnica

Se determinó conservar concatMap como operador definitivo, debido a que el laboratorio requiere garantizar el orden y la ejecución secuencial de las consultas.

**Punto de control 5:** Aprobado; se restauró concatMap y se registró el commit a03db0c.

## Fase 6. Ejecución de los tres escenarios con trazas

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

## Fase 7. Pruebas automatizadas con StepVerifier y tiempo virtual

### Actividad

Implementación de pruebas automatizadas mediante JUnit 5, StepVerifier, tiempo virtual y PublisherProbe para comprobar el comportamiento temporal y las señales de los publicadores reactivos.

### Predicción

Se espera que el escenario de éxito emita las tres incidencias en intervalos de 200 ms virtuales. En el escenario de error se deberá recibir únicamente INC-001 y posteriormente una excepción IllegalStateException.

En la prueba de cancelación se espera comprobar que la suscripción se cancela después de recibir la primera incidencia y que no se inicia la consulta de INC-002.

Las pruebas individuales del servicio deberán confirmar la demora de 200 ms, la propagación del error y la ausencia de trazas antes de establecer una suscripción.

### Explicación de expectNoEvent

Cada expectNoEvent de 199 ms comprueba que no se produzca ninguna señal antes de cumplirse la demora establecida. Posteriormente, thenAwait adelanta el milisegundo restante para comprobar la emisión correspondiente.

Si INC-002 comenzara anticipadamente y emitiera su resultado antes del intervalo esperado, la prueba detectaría una señal inesperada durante expectNoEvent.

### Problemas encontrados durante las pruebas

Durante la ejecución inicial de las pruebas automatizadas se aprobaron los tres escenarios de FlujoResumenesTest y la prueba de humo de ReactorDisponibleTest.

Sin embargo, Maven informó una ejecución de cero pruebas para ServicioIncidenciasTest. Aunque la compilación finalizó correctamente, únicamente se ejecutaron cuatro de las siete pruebas requeridas.

Se identificó la necesidad de revisar la ubicación del archivo, las anotaciones de JUnit 5 y la detección de pruebas mediante Maven Surefire antes de continuar con los experimentos de mutación.

### Corrección y verificación de las pruebas del servicio

Se reemplazó la clase de pruebas del servicio y se comprobó su detección mediante `mvn clean test '-Dtest=ServicioIncidenciasTest' '-Dsurefire.failIfNoSpecifiedTests=true' '-DfailIfNoTests=true'`. Se ejecutaron tres pruebas sin fallos. Posteriormente, `mvn clean test` ejecutó las siete pruebas correctamente el 07/12/2026 a las 14:30:27. No se determinó de manera concluyente la causa inicial de la falta de detección.

### Paso 7.5. Verificación de la capacidad de detección de errores

**Fecha:** 07/12/2026.

Se realizaron modificaciones intencionales en el código fuente para comprobar que las pruebas automatizadas detectaran comportamientos incorrectos.

En la primera mutación se modificó el mensaje de la excepción correspondiente a INC-002. Se obtuvieron dos pruebas fallidas debido a que el mensaje recibido no coincidió con el esperado mediante assertEquals.

En la segunda mutación se eliminó el operador doOnCancel. Se obtuvo una prueba fallida debido a la ausencia del evento CANCELACION en las trazas. La comprobación mediante PublisherProbe permitió distinguir la cancelación efectiva de su registro.

En la tercera mutación se redujo la demora de 200 a 100 ms. Se obtuvieron cinco pruebas fallidas porque StepVerifier detectó señales durante los intervalos definidos mediante expectNoEvent.

### Paso 7.6. Mutación de concatMap por flatMap

Se sustituyó temporalmente concatMap por flatMap y se ejecutaron nuevamente las siete pruebas automatizadas.

Se obtuvieron tres pruebas fallidas. En el escenario de éxito, las tres incidencias se emitieron a los 200 ms virtuales. En el escenario de error, la excepción se propagó anticipadamente. En el escenario de cancelación, se identificó que INC-002 e INC-003 habían iniciado sus consultas antes de recibir la primera incidencia.

Estos resultados confirmaron que las pruebas detectaron el incumplimiento del requisito de ejecución secuencial.

### Problemas encontrados y correcciones

Durante los experimentos se presentaron errores de compilación asociados con la codificación UTF-8 con BOM y modificaciones incorrectas de la sintaxis mediante comandos de PowerShell.

Se corrigió la codificación y se restauraron los archivos Java mediante sus implementaciones completas. Los errores de compilación no se contabilizaron como mutaciones detectadas, debido a que no permitieron ejecutar las pruebas automatizadas.

Posteriormente se repitieron las mutaciones pendientes y se obtuvieron los fallos esperados.

### Mensajes de diagnóstico de las mutaciones

| Cambio           | Pruebas afectadas                         | Mensaje representativo                                                                                                                               |
| ---------------- | ----------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------- |
| Mensaje de error | Flujo de error y error individual         | expected: Consulta fallida: INC-002; but was: Error de consulta: INC-002                                                                             |
| Sin doOnCancel   | Cancelación del flujo                     | Debe registrarse el evento CANCELACION                                                                                                               |
| Demora de 100 ms | Tres pruebas del flujo y dos del servicio | expectation failed (expected no event: onNext(INC-001 - ABIERTA))                                                                                    |
| flatMap          | Éxito, error y cancelación del flujo      | Unexpected completion during a no-event expectation; Unexpected error during a no-event expectation; INC-002 no debe consultarse despues de cancelar |

### Resultado definitivo

Después de restaurar el código original, Maven ejecutó siete pruebas sin fallos, errores ni omisiones, con un tiempo total de 2,872 segundos.

Se detectaron las cuatro mutaciones introducidas, alcanzando una tasa de detección del 100 % sobre los experimentos realizados.

### Evidencias

- evidencias/mutacion-mensaje.txt
- evidencias/mutacion-cancelacion.txt
- evidencias/mutacion-demora.txt
- evidencias/mutacion-flatmap.txt
- evidencias/mvn-test.txt

**Punto de control 7: Aprobado.** Commit a510768 publicado en origin/main.

## Fase 8. Organización de evidencias y entrega

### Actividad y predicción

Se revisará que el proyecto incluya pom.xml, src/, evidencias/ y README.md, y que el archivo comprimido excluya target/. Se espera que las siete pruebas vuelvan a aprobarse al extraer el ZIP en una carpeta nueva.

### Estado actual

Se revisaron y corrigieron la documentación y las referencias a las evidencias. La comprobación del ZIP, la última ejecución de pruebas desde la carpeta extraída y la publicación del commit de cierre están pendientes de ejecución local. Registrar aquí la fecha real, la ruta de extracción, el resultado de Maven y el identificador del commit una vez realizados.
