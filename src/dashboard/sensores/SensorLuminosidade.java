package dashboard.sensores;

import java.io.IOException;

public class SensorLuminosidade {
    public static void main(String[] args) throws IOException {

        SensorRede.iniciar(args, "SensorLuminosidade", 1);

    }
}
