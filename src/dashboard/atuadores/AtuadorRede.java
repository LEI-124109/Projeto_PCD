package dashboard.atuadores;

import cliente.Cliente;

import dashboard.PainelAtuador;

import descricao.Area;
import descricao.Tipo;

import events.ConfirmationEvent;
import events.highLevelOrder.HighLevelOrderEvent;

import javax.swing.*;
import java.io.IOException;

public class AtuadorRede extends Cliente {

    private final Class<? extends HighLevelOrderEvent> tipoOrdem;
    private PainelAtuador painel;

    public AtuadorRede(Area area, Class<? extends HighLevelOrderEvent> tipoOrdem) {

        super(Tipo.Realizadores, area);
        this.tipoOrdem = tipoOrdem;

    }

    @Override
    public void run() {

        try {
            while (true) {

                Object objeto = in.readObject();

                if (!(objeto instanceof HighLevelOrderEvent)) {
                    throw new IOException("Ordem inválida.");
                }

                HighLevelOrderEvent ordem = (HighLevelOrderEvent) objeto;

                if (ordem.getArea() != area) {
                    throw new IOException("Área inválida.");
                }

                enviar(new ConfirmationEvent(ordem.getArea()));

                painel.receberOrdem(ordem);

                System.out.println("Recebi a ordem " + ordem.getClass().getSimpleName());

            }

        } catch (IOException | ClassNotFoundException e) {

            System.out.println("Ligação terminada: " + e.getMessage());

        }
    }

    public static void iniciar(String[] args, String nome, Class<? extends HighLevelOrderEvent> tipoOrdem) throws Exception {

        if (args.length != 3) {

            System.out.println("Uso: IP PORT Area");
            return;

        }

        String ip = args[0];
        int porto = Integer.parseInt(args[1]);
        Area area = Area.valueOf(args[2]);

        AtuadorRede cliente = new AtuadorRede(area, tipoOrdem);

        cliente.ligar(ip, porto);

        SwingUtilities.invokeAndWait(new Runnable() {

            @Override
            public void run() {

                cliente.painel = new PainelAtuador(area, cliente.tipoOrdem);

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
