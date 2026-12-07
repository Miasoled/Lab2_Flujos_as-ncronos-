package ec.edu.espe.pa.reactivo.flujo;

import ec.edu.espe.pa.reactivo.modelo.Incidencia;
import ec.edu.espe.pa.reactivo.servicio.ServicioIncidencias;
import ec.edu.espe.pa.reactivo.traza.Traza;

import reactor.core.publisher.Flux;

import java.util.List;

public class FlujoResumenes {

    public static final List<String> IDS =
            List.of("INC-001", "INC-002", "INC-003");

    private final ServicioIncidencias servicio;
    private final Traza traza;

    public FlujoResumenes(
            ServicioIncidencias servicio,
            Traza traza) {

        this.servicio = servicio;
        this.traza = traza;
    }

    public Flux<String> resumenes() {

        return Flux.fromIterable(IDS)

                // Consultar las incidencias en orden
                .concatMap(servicio::consultar)

                // Transformar cada incidencia en un resumen
                .map(Incidencia::resumen)

                // Registrar la suscripcion
                .doOnSubscribe(s ->
                        traza.registrar("SUSCRIPCION", null))

                // Registrar los datos emitidos
                .doOnNext(linea ->
                        traza.registrar(
                                "DATO_EMITIDO",
                                idDe(linea),
                                linea))

                // Registrar la finalizacion normal
                .doOnComplete(() ->
                        traza.registrar(
                                "FINALIZACION", null))

                // Registrar los errores
                .doOnError(error ->
                        traza.registrar(
                                "ERROR",
                                null,
                                error.getClass().getSimpleName()
                                        + ": "
                                        + error.getMessage()))

                // Registrar la cancelacion
                .doOnCancel(() ->
                        traza.registrar(
                                "CANCELACION", null));
    }

    private static String idDe(String linea) {

        return linea.substring(
                0, linea.indexOf(" - "));
    }
}