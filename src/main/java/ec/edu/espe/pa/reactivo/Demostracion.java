package ec.edu.espe.pa.reactivo;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import reactor.core.scheduler.Schedulers;

public class Demostracion {

    public static void main(String[] args)
            throws InterruptedException {

        // 1. Definición del Mono
        Mono<String> saludo = Mono.delay(Duration.ofMillis(200))
                .map(tick -> "hola desde "
                        + Thread.currentThread().getName())
                .doOnSubscribe(s -> System.out.println(
                        "onSubscribe en "
                                + Thread.currentThread().getName()));

        System.out.println(
                "Mono definido; todavia no hay suscripcion");

        // 2. Señales de datos y error
        Flux<Integer> numeros = Flux.just(1, 2, 3)
                .map(n -> {
                    if (n == 3) {
                        throw new IllegalStateException(
                                "falla en " + n);
                    }
                    return n * 10;
                })
                .doOnNext(n ->
                        System.out.println("onNext " + n))
                .doOnComplete(() ->
                        System.out.println("onComplete"))
                .doOnError(e ->
                        System.out.println(
                                "onError " + e.getMessage()));

        // 3. Suscripción
        CountDownLatch fin = new CountDownLatch(1);

        saludo.doFinally(senal -> fin.countDown())
                .subscribe(texto ->
                        System.out.println("Recibido: " + texto));

        System.out.println(
                "main sigue libre mientras corre la demora");

        numeros.subscribe(n -> { }, e -> { });

        fin.await();

        Flux<String> fuente = Flux.just("A", "B", "C");

        System.out.println("\nVARIANTE A");

        fuente.doOnCancel(() ->
                System.out.println("cancelacion observada"))
                .take(3)
                .subscribe(System.out::println);

        System.out.println("\nVARIANTE B");

        fuente.take(3)
                .doOnCancel(() ->
                        System.out.println("nunca se imprime"))
                .subscribe(System.out::println);

        Schedulers.shutdownNow();
    }
}