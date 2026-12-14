package servidor;

import descricao.Area;

import events.sensor.LightSensorEvent;

import java.util.HashSet;
import java.util.Set;

public class TesteEventoPendente {

    public static void main(String[] args) throws InterruptedException {

        Set<Integer> consumidores = new HashSet<>();

        consumidores.add(1);
        consumidores.add(2);
        consumidores.add(3);

        LightSensorEvent leitura = new LightSensorEvent(Area.Sala, 100);

        EventoPendente<LightSensorEvent> evento = new EventoPendente<>(leitura, consumidores);

        System.out.println("Consumidores pendentes: " + evento.getNumeroPendentes());

        for (int i = 1; i <= 3; i++) {

            final int id = i;

            Thread consumidor = new Thread(() -> {

                try {

                    Thread.sleep(id * 1000);

                    if (evento.disponibilizar(id)) {

                        System.out.println("Evento disponibilizado ao cliente " + id);
                        evento.confirmarConsumo(id);
                        System.out.println("Cliente " + id + " confirmou o consumo.");

                        boolean duplicado = evento.confirmarConsumo(id);

                        System.out.println("Confirmação duplicada aceite? " + duplicado);

                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                }
            });
            consumidor.start();
        }

        long inicio = System.nanoTime();

        evento.aguardarConsumo(1500);

        long duracao = (System.nanoTime() - inicio) / 1_000_000;

        System.out.println("Todos consumiram? " + evento.todosConsumiram());
        System.out.println("Consumidores pendentes: " + evento.getNumeroPendentes());
        System.out.println("Tempo de espera: " + duracao + " ms");

    }
}
