package dashboard.decisores;

import events.sensor.HumiditySensorEvent;

public class DecisorVentilacao {
    public static void main(String[] args) throws Exception {

        DecisorRede.iniciar(args, "DecisorVentilacao", HumiditySensorEvent.class);

    }
}
