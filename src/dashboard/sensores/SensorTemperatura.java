package dashboard.sensores;

import java.io.IOException;

public class SensorTemperatura {
    public static void main(String[] args) throws IOException {

        SensorRede.iniciar(args, "SensorTemperatura", 0);

    }
}
