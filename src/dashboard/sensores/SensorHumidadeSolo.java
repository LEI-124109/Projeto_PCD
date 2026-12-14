package dashboard.sensores;

import java.io.IOException;

public class SensorHumidadeSolo {
    public static void main(String[] args) throws IOException {

        SensorRede.iniciar(args, "SensorHumidadeSolo", 3);

    }
}
