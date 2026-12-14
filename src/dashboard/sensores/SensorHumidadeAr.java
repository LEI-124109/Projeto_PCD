package dashboard.sensores;

import java.io.IOException;

public class SensorHumidadeAr {
    public static void main(String[] args) throws IOException {

        SensorRede.iniciar(args, "SensorHumidadeAr", 2);

    }
}
