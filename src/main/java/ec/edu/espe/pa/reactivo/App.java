package ec.edu.espe.pa.reactivo;

import ec.edu.espe.pa.reactivo.flujo.FlujoResumenes;
import ec.edu.espe.pa.reactivo.servicio.ModoSimulacion;
import ec.edu.espe.pa.reactivo.servicio.ServicioIncidencias;
import ec.edu.espe.pa.reactivo.traza.Traza;

import reactor.core.publisher.BaseSubscriber;
import reactor.core.publisher.SignalType;
import reactor.core.scheduler.Schedulers;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class App {

    public static void main(String[] args)
            throws InterruptedException {

        String escenario = args.length > 0
                ? args[0].toUpperCase()
                : "TODOS";

        try {

            switch (escenario) {

                case "EXITO" ->
                        ejecutar(
                                "EXITO",
                                ModoSimulacion.NORMAL,
                                false
                        );

                case "ERROR" ->
                        ejecutar(
                                "ERROR",
                                ModoSimulacion.FALLO_INC_002,
                                false
                        );

                case "CANCELACION" ->
                        ejecutar(
                                "CANCELACION",
                                ModoSimulacion.NORMAL,
                                true
                        );

                case "TODOS" -> {

                    ejecutar(
                            "EXITO",
                            ModoSimulacion.NORMAL,
                            false
                    );

                    ejecutar(
                            "ERROR",
                            ModoSimulacion.FALLO_INC_002,
                            false
                    );

                    ejecutar(
                            "CANCELACION",
                            ModoSimulacion.NORMAL,
                            true
                    );
                }

                default ->
                        System.out.println(
                                "Use EXITO, ERROR, CANCELACION o TODOS");
            }

        } finally {
            Schedulers.shutdownNow();
        }
    }

    static void ejecutar(
            String escenario,
            ModoSimulacion modo,
            boolean cancelarTrasPrimera)
            throws InterruptedException {

        System.out.println("\n=== " + escenario + " ===");

        Traza traza = new Traza(
                escenario,
                Schedulers.parallel()
        );

        ServicioIncidencias servicio =
                new ServicioIncidencias(modo, traza);

        FlujoResumenes flujo =
                new FlujoResumenes(servicio, traza);

        CountDownLatch fin = new CountDownLatch(1);

        flujo.resumenes().subscribe(
                new BaseSubscriber<String>() {

                    @Override
                    protected void hookOnNext(String linea) {

                        traza.registrar(
                                "CONSUMIDOR_RECIBE",
                                linea.substring(0, 7),
                                linea
                        );

                        if (cancelarTrasPrimera) {
                            cancel();
                        }
                    }

                    @Override
                    protected void hookOnComplete() {

                        traza.registrar(
                                "CONSUMIDOR_COMPLETA",
                                null
                        );
                    }

                    @Override
                    protected void hookOnError(Throwable e) {

                        traza.registrar(
                                "CONSUMIDOR_ERROR",
                                null,
                                e.getMessage()
                        );
                    }

                    @Override
                    protected void hookOnCancel() {

                        traza.registrar(
                                "CONSUMIDOR_CANCELA",
                                null
                        );
                    }

                    @Override
                    protected void hookFinally(SignalType tipo) {
                        fin.countDown();
                    }
                }
        );

        traza.registrar("MAIN_LIBRE", null);

        // Espera fuera de la canalizacion reactiva
        if (!fin.await(5, TimeUnit.SECONDS)) {

            traza.registrar("TIEMPO_MAXIMO", null);
        }

        // Ventana de observacion despues de cancelar
        if (cancelarTrasPrimera) {

            TimeUnit.MILLISECONDS.sleep(600);

            traza.registrar("FIN_OBSERVACION", null);
        }
    }
}