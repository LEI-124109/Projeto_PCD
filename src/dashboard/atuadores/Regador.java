package dashboard.atuadores;

import events.highLevelOrder.AreaIrrigationOrderEvent;

public class Regador {
    public static void main(String[] args) throws Exception {

        AtuadorRede.iniciar(args, "Regador", AreaIrrigationOrderEvent.class);

    }
}
