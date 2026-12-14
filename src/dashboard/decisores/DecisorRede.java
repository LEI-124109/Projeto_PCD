package dashboard.decisores;

import cliente.Cliente;

import dashboard.PainelDecisor;

import decisor.MotorDecisao;

import descricao.Area;
import descricao.Tipo;

import events.ConfirmationEvent;
import events.sensor.SensorEvent;
import events.highLevelOrder.HighLevelOrderEvent;

import javax.swing.*;
import java.io.IOException;

public class DecisorRede extends Cliente {

    private final Class<? extends SensorEvent> tipoSensor;
    private final MotorDecisao motor = new MotorDecisao();
    private PainelDecisor painel;

    public DecisorRede(Area area, Class<? extends SensorEvent> tipoSensor) {

        super(Tipo.Decisores, area);
        this.tipoSensor = tipoSensor;

    }

    @Override
    public void run() {

        try {
            while (true) {

                Object objeto = in.readObject();

                if (!(objeto instanceof SensorEvent)) {
                    throw new IOException("Leitura inválida.");
                }

                SensorEvent leitura = (SensorEvent) objeto;

                enviar(new ConfirmationEvent(leitura.getArea()));

                if (leitura.getArea() == area && tipoSensor.isInstance(leitura)) {

                    HighLevelOrderEvent ordem = motor.analisar(leitura);
                    enviar(ordem);

                    painel.receberEvento(leitura);

                } else {

                    enviar(null);

                }
            }
        } catch (IOException | ClassNotFoundException e) {

            System.out.println("Ligação terminada: " + e.getMessage());

        }
    }

    public static void iniciar(String[] args, String nome, Class<? extends SensorEvent> tipoSensor) throws Exception {

        if (args.length != 3) {

            System.out.println("Uso: IP PORT Area");
            return;

        }

        String ip = args[0];
        int porto = Integer.parseInt(args[1]);
        Area area = Area.valueOf(args[2]);

        DecisorRede cliente = new DecisorRede(area, tipoSensor);
        cliente.ligar(ip, porto);

        SwingUtilities.invokeAndWait(new Runnable() {

            @Override
            public void run() {

                cliente.painel = new PainelDecisor(area, tipoSensor, null);

                JFrame janela = new JFrame(nome + " - " + area);

                janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                janela.setContentPane(cliente.painel);
                janela.pack();
                janela.setLocationByPlatform(true);
                janela.setVisible(true);

            }
        });

        cliente.start();

    }
}
