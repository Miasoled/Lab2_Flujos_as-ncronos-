package ec.edu.espe.pa.reactivo.traza;

import reactor.core.scheduler.Scheduler;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

public final class Traza {

    private final String escenario;
    private final Scheduler reloj;
    private final long inicio;

    private final List<String> lineas =
            new CopyOnWriteArrayList<>();

    public Traza(String escenario, Scheduler reloj) {
        this.escenario = escenario;
        this.reloj = reloj;
        this.inicio = reloj.now(TimeUnit.MILLISECONDS);
    }

    public void registrar(String evento, String id) {
        registrar(evento, id, null);
    }

    public void registrar(
            String evento,
            String id,
            String detalle) {

        // 1. Calcular el tiempo relativo
        long tiempo = reloj.now(TimeUnit.MILLISECONDS) - inicio;

        // 2. Obtener el nombre del hilo
        String hilo = Thread.currentThread().getName();

        // 3. Construir la linea de la traza
        String linea =
                "escenario=%s | evento=%-18s | id=%-7s | t=%4d ms | hilo=%s"
                        .formatted(
                                escenario,
                                evento,
                                id == null ? "-" : id,
                                tiempo,
                                hilo
                        );

        // Agregar el detalle cuando exista
        if (detalle != null) {
            linea += " | detalle=" + detalle;
        }

        // 4. Guardar e imprimir la linea
        lineas.add(linea);
        System.out.println(linea);
    }

    public List<String> lineas() {
        return List.copyOf(lineas);
    }
}