package cliente;

import descricao.Area;
import descricao.Tipo;

import events.sensor.LightSensorEvent;

public class TesteEncaminhamento {
    public static void main(String[] args) throws Exception {

        Cliente sensor = new Cliente(Tipo.Sensor, Area.Sala);

        sensor.ligar("localhost", 8080);
        sensor.enviar(new LightSensorEvent(Area.Sala, 100));

        Thread.sleep(1000);

        sensor.enviar(new LightSensorEvent(Area.Sala, 500));

        System.out.println("Leituras enviadas.");

    }
}
