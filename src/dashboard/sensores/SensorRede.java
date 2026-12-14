package dashboard.sensores;

import cliente.Cliente;

import dashboard.JanelaDispositivo;
import dashboard.PainelSensor;
import descricao.Area;
import descricao.Tipo;

import events.sensor.SensorEvent;

import javax.swing.*;
import java.io.IOException;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class SensorRede {

    public static void iniciar(String[] args, String nome, int tipoSensor) throws IOException {

        if (args.length != 3) {

            System.out.println("Uso: IP PORT Area");
            return;

        }

        String ip = args[0];
        int porto = Integer.parseInt(args[1]);
        Area area = Area.valueOf(args[2]);

        Cliente cliente = new Cliente(Tipo.Sensor, area);
        cliente.ligar(ip, porto);

        JanelaDispositivo.abrir(nome + " - " + area, new Supplier<JPanel>() {

            @Override
            public JPanel get() {

                return new PainelSensor(area, tipoSensor, new Consumer<SensorEvent>() {

                    @Override
                    public void accept(SensorEvent evento) {

                        try {

                            cliente.enviar(evento);

                        } catch (IOException e) {

                            System.out.println("Erro ao enviar evento: " + e.getMessage());

                        }
                    }
                });
            }
        });
    }
}
