package dashboard.atuadores;

import events.highLevelOrder.AreaLightingOrderEvent;

public class Lampada {
    public static void main(String[] args) throws Exception {

        AtuadorRede.iniciar(args, "Lampada", AreaLightingOrderEvent.class);

    }
}
