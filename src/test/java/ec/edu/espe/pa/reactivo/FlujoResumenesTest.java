package ec.edu.espe.pa.reactivo;

import ec.edu.espe.pa.reactivo.flujo.FlujoResumenes;
import ec.edu.espe.pa.reactivo.servicio.ModoSimulacion;
import ec.edu.espe.pa.reactivo.servicio.ServicioIncidencias;
import ec.edu.espe.pa.reactivo.traza.Traza;

import org.junit.jupiter.api.Test;

import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;
import reactor.test.StepVerifier;
import reactor.test.publisher.PublisherProbe;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class FlujoResumenesTest {

    private static final Duration DEMORA =
            Duration.ofMillis(200);

    private static final Duration CASI_DEMORA =
            DEMORA.minusMillis(1);

    private static final Duration TIEMPO_MAXIMO =
            Duration.ofSeconds(2);

    private static Flux<String> crearFlujo(
            ModoSimulacion modo,
            String escenario,
            AtomicReference<Traza> trazaCreada) {

        Traza traza = new Traza(
                escenario,
                Schedulers.parallel()
        );

        trazaCreada.set(traza);

        return new FlujoResumenes(
                new ServicioIncidencias(modo, traza),
                traza
        ).resumenes();
    }

    // PASO 7.1: ESCENARIO DE EXITO
    @Test
    void exitoEmiteLasTresLineasEnOrdenYCompleta() {

        AtomicReference<Traza> traza =
                new AtomicReference<>();

        StepVerifier.withVirtualTime(() ->
                        crearFlujo(
                                ModoSimulacion.NORMAL,
                                "EXITO",
                                traza))

                .expectSubscription()

                .expectNoEvent(CASI_DEMORA)
                .thenAwait(Duration.ofMillis(1))
                .expectNext("INC-001 - ABIERTA")

                .expectNoEvent(CASI_DEMORA)
                .thenAwait(Duration.ofMillis(1))
                .expectNext("INC-002 - EN_PROCESO")

                .expectNoEvent(CASI_DEMORA)
                .thenAwait(Duration.ofMillis(1))
                .expectNext("INC-003 - CERRADA")

                .expectComplete()
                .verify(TIEMPO_MAXIMO);
    }

    // PASO 7.2: ESCENARIO DE ERROR
    @Test
    void errorEnInc002SePropagaYNoSeEmiteInc003() {

        AtomicReference<Traza> traza =
                new AtomicReference<>();

        StepVerifier.withVirtualTime(() ->
                        crearFlujo(
                                ModoSimulacion.FALLO_INC_002,
                                "ERROR",
                                traza))

                .expectSubscription()

                .expectNoEvent(CASI_DEMORA)
                .thenAwait(Duration.ofMillis(1))
                .expectNext("INC-001 - ABIERTA")

                .expectNoEvent(CASI_DEMORA)
                .thenAwait(Duration.ofMillis(1))

                .expectErrorSatisfies(error -> {

                    assertInstanceOf(
                            IllegalStateException.class,
                            error
                    );

                    assertEquals(
                            "Consulta fallida: INC-002",
                            error.getMessage()
                    );
                })

                .verify(TIEMPO_MAXIMO);

        assertTrue(
                traza.get().lineas().stream()
                        .noneMatch(linea ->
                                linea.contains("INC-003")),
                "No debe consultarse INC-003"
        );
    }

    // PASO 7.3: ESCENARIO DE CANCELACION
    @Test
    void cancelacionTrasLaPrimeraLineaLlegaALaFuente() {

        AtomicReference<Traza> traza =
                new AtomicReference<>();

        AtomicReference<PublisherProbe<String>> sonda =
                new AtomicReference<>();

        StepVerifier.withVirtualTime(() -> {

                    PublisherProbe<String> probe =
                            PublisherProbe.of(
                                    crearFlujo(
                                            ModoSimulacion.NORMAL,
                                            "CANCELACION",
                                            traza));

                    sonda.set(probe);

                    return probe.flux();
                })

                .expectSubscription()

                .expectNoEvent(CASI_DEMORA)
                .thenAwait(Duration.ofMillis(1))

                .expectNext("INC-001 - ABIERTA")

                .thenCancel()
                .verify(TIEMPO_MAXIMO);

        // Comprobar la suscripcion y cancelacion
        sonda.get().assertWasSubscribed();
        sonda.get().assertWasCancelled();

        // No debe iniciarse INC-002
        assertTrue(
                traza.get().lineas().stream()
                        .noneMatch(linea ->
                                linea.contains("INICIO_CONSULTA")
                                && linea.contains("INC-002")),
                "INC-002 no debe consultarse despues de cancelar"
        );

        // Comprobar que se registro la cancelacion
        assertTrue(
                traza.get().lineas().stream()
                        .anyMatch(linea ->
                                linea.contains("evento=CANCELACION")),
                "Debe registrarse el evento CANCELACION"
        );

        // No debe existir finalizacion normal
        assertTrue(
                traza.get().lineas().stream()
                        .noneMatch(linea ->
                                linea.contains("evento=FINALIZACION")),
                "No debe existir finalizacion normal"
        );

        // No debe existir una señal de error
        assertTrue(
                traza.get().lineas().stream()
                        .noneMatch(linea ->
                                linea.contains("evento=ERROR")),
                "No debe existir una señal de error"
        );
    }
}