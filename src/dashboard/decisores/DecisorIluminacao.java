package dashboard.decisores;

import events.sensor.LightSensorEvent;

public class DecisorIluminacao {
    public static void main(String[] args) throws Exception {

        DecisorRede.iniciar(args, "DecisorIluminacao", LightSensorEvent.class);

    }
}
