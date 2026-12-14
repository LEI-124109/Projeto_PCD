package dashboard.decisores;

import events.sensor.GroundMoistureSensorEvent;

public class DecisorRega {
    public static void main(String[] args) throws Exception {

        DecisorRede.iniciar(args, "DecisorRega", GroundMoistureSensorEvent.class);

    }
}
