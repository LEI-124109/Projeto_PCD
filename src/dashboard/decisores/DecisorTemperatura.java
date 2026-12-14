package dashboard.decisores;

import events.sensor.TemperatureSensorEvent;

public class DecisorTemperatura {
    public static void main(String[] args) throws Exception {

        DecisorRede.iniciar(args, "DecisorTemperatura", TemperatureSensorEvent.class);

    }
}
