package servidor;

import descricao.Area;

import events.sensor.SensorEvent;
import events.sensor.LightSensorEvent;

public class TesteBroker {

    public static void main(String[] args) throws InterruptedException {

        Broker broker = new Broker();

        broker.registarDecisor(1, Area.Sala);
        broker.registarDecisor(2, Area.Sala);
        broker.registarDecisor(3, Area.Sala);

        Thread[] consumidores = new Thread[3];

        for (int i = 1; i <= 3; i++) {

            final int id = i;

            consumidores[i - 1] = new Thread(() -> {

                try {

                    for (int j = 0; j < 2; j++) {

                        EventoPendente<SensorEvent> pendente = broker.consumirLeitura(id);
                        SensorEvent evento = pendente.getEvento();
                        System.out.println("Decisor " + id + " recebeu: " + evento.getValue() + " lux");
                        Thread.sleep(id * 500);

                        boolean confirmado = broker.confirmarLeitura(id, pendente);

                        System.out.println("Decisor " + id + " confirmou: " + confirmado);

                    }
                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                }
            });
            consumidores[i - 1].start();
        }

        broker.publicarLeitura(new LightSensorEvent(Area.Sala, 100));
        broker.publicarLeitura(new LightSensorEvent(Area.Sala, 500));

        for (Thread consumidor : consumidores) {

            consumidor.join();

        }

        System.out.println("Teste terminado.");

    }
}
