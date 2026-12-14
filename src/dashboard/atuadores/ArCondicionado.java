package dashboard.atuadores;

import events.highLevelOrder.AreaTemperatureOrderEvent;

public class ArCondicionado {
    public static void main(String[] args) throws Exception {

        AtuadorRede.iniciar(args, "ArCondicionado", AreaTemperatureOrderEvent.class);

    }
}
