### Verificación de las correcciones

**Fecha y hora:** 06/12/2026 – 15:04:23.

Después de corregir la ubicación de `ReactorDisponibleTest.java` y eliminar las clases de ejemplo generadas por Maven, se ejecutó nuevamente el comando `mvn clean test`.

La prueba de humo finalizó satisfactoriamente en 0,154 segundos, con una prueba ejecutada, cero fallos, cero errores y cero pruebas omitidas. El proceso completo finalizó con `BUILD SUCCESS` en 2,989 segundos.

El resultado confirmó que las dependencias de Project Reactor y JUnit 5 se integraron correctamente y que StepVerifier verificó la emisión ordenada de los valores A y B, seguida de la finalización normal del flujo.

**Punto de control 1:** Aprobado.
