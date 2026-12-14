package dashboard;

import descricao.Area;
import events.sensor.*;

public class TestSensors {

    public static void main(String[] args) {

        SensorEvent temperature =
                new TemperatureSensorEvent(Area.Sala, 25.0f);

        SensorEvent light =
                new LightSensorEvent(Area.Quarto, 300.0f);

        SensorEvent humidity =
                new HumiditySensorEvent(Area.WC, 75.0f);

        SensorEvent ground =
                new GroundMoistureSensorEvent(Area.Jardim, 20.0f);

        SensorEvent[] events = {
                temperature, light, humidity, ground
        };

        for (SensorEvent event : events) {
            System.out.println(
                    event.getClass().getSimpleName()
                            + " | Área: " + event.getArea()
                            + " | Valor: " + event.getValue()
            );
        }
    }
}
