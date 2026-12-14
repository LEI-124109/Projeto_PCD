package dashboard.atuadores;

import events.highLevelOrder.AreaVentilationOrderEvent;

public class Ventilador {
    public static void main(String[] args) throws Exception {

        AtuadorRede.iniciar(args, "Ventilador", AreaVentilationOrderEvent.class);

    }
}
