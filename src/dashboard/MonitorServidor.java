package dashboard;

import descricao.Area;

import events.sensor.*;
import events.highLevelOrder.*;

import java.util.EnumMap;
import java.util.Map;

public class MonitorServidor {

    private final Map<Area, JanelaArea> janelas = new EnumMap<>(Area.class);
    private final JanelaDebug debug;

    public MonitorServidor() {

        Area[] areas = {Area.Sala, Area.Quarto, Area.Cozinha, Area.WC, Area.Jardim};

        for (int i = 0; i < areas.length; i++) {

            Area area = areas[i];
            JanelaArea janela = new JanelaArea(area);
            janela.setLocation(20 + (i % 3) * 340, 30 + (i / 3) * 380);

            janelas.put(area, janela);

            janela.setVisible(true);

        }

        debug = new JanelaDebug();
        debug.setLocation(700, 410);
        debug.setVisible(true);

    }

    public void atualizarCampo(Area area, String campo, String valor) {

        JanelaArea janela = janelas.get(area);

        if (janela != null) {
            janela.atualizarCampo(campo, valor);
        }

    }

    public void adicionarCliente(Area area, String cliente) {

        JanelaArea janela = janelas.get(area);

        if (janela != null) {
            janela.adicionarCliente(cliente);
        }

    }

    public void removerCliente(Area area, String cliente) {

        JanelaArea janela = janelas.get(area);

        if (janela != null) {
            janela.removerCliente(cliente);
        }

    }

    public void mensagem(String mensagem) {
        debug.adicionarMensagem(mensagem);
    }

    public void atualizarLeitura(SensorEvent evento) {

        Area area = evento.getArea();
        float valor = evento.getValue();

        if (evento instanceof TemperatureSensorEvent) {

            atualizarCampo(area, "Temperatura", valor + " °C");

        } else if (evento instanceof LightSensorEvent) {

            atualizarCampo(area, "Luminosidade", valor + " lux");

        } else if (evento instanceof HumiditySensorEvent) {

            atualizarCampo(area, "Humidade do ar", valor + "%");

        } else if (evento instanceof GroundMoistureSensorEvent) {

            atualizarCampo(area, "Humidade do solo", valor + "%");

        }
    }

    public void atualizarOrdem(HighLevelOrderEvent evento) {

        Area area = evento.getArea();

        if (evento instanceof AreaLightingOrderEvent) {

            AreaLightingOrderEvent ordem = (AreaLightingOrderEvent) evento;
            atualizarCampo(area, "Lâmpada", ordem.isLigado() ? "Ligar (ordem)" : "Desligar (ordem)");

        } else if (evento instanceof AreaTemperatureOrderEvent) {

            AreaTemperatureOrderEvent ordem = (AreaTemperatureOrderEvent) evento;
            atualizarCampo(area, "Ar condicionado", ordem.getModo() + " (ordem)");

        } else if (evento instanceof AreaVentilationOrderEvent) {

            AreaVentilationOrderEvent ordem = (AreaVentilationOrderEvent) evento;
            atualizarCampo(area, "Ventilação", ordem.isLigado() ? "Ligar (ordem)" : "Desligar (ordem)");

        } else if (evento instanceof AreaIrrigationOrderEvent) {

            AreaIrrigationOrderEvent ordem = (AreaIrrigationOrderEvent) evento;
            atualizarCampo(area, "Rega", ordem.isLigado() ? "Ligar (ordem)" : "Desligar (ordem)");

        }
    }
}
