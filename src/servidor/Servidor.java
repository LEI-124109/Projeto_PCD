package servidor;

import dashboard.MonitorServidor;

import descricao.Tipo;
import descricao.Area;
import descricao.ModoClima;

import events.highLevelOrder.HighLevelOrderEvent;
import events.highLevelOrder.AreaTemperatureOrderEvent;
import events.highLevelOrder.AreaVentilationOrderEvent;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class Servidor {

    private ServerSocket serverSocket;
    private List<TratadorCliente> clientes = new ArrayList<>();
    private int ultimoId = 0;
    private final Broker broker = new Broker(this::mensagem);
    private MonitorServidor monitor;
    private final Map<Area, ModoClima> modosClimatizacao = new HashMap<>();

    public Servidor(int porto) throws IOException {
        serverSocket = new ServerSocket(porto);
    }

    public void iniciar() throws IOException {

        while (true) {

            Socket socket = serverSocket.accept();

            new Rececao(socket, this).start();

        }
    }

    public synchronized int novoId() {

        ultimoId++;

        return ultimoId;

    }

    public synchronized void registar(TratadorCliente cliente) {

        clientes.add(cliente);

        if (cliente.getTipo() == Tipo.Decisores) {
            broker.registarDecisor(cliente.getClienteId(), cliente.getArea());
        } else if (cliente.getTipo() == Tipo.Realizadores) {
            broker.registarAtuador(cliente.getClienteId(), cliente.getArea());
        }

        if (monitor != null) {
            monitor.adicionarCliente(cliente.getArea(), cliente.toString());
        }

        mensagem("Registado: " + cliente);

    }

    public synchronized void remover(TratadorCliente cliente) {

        clientes.remove(cliente);
        broker.removerCliente(cliente.getClienteId());

        if (monitor != null) {
            monitor.removerCliente(cliente.getArea(), cliente.toString());
        }

        mensagem("Saiu: " + cliente);

    }

    public Broker getBroker() {
        return broker;
    }

    public MonitorServidor getMonitor() {
        return monitor;
    }

    public void mensagem(String texto) {

        System.out.println(texto);

        if (monitor != null) {
            monitor.mensagem(texto);
        }

    }

    public synchronized void processarOrdem(HighLevelOrderEvent ordem) {

        Area area = ordem.getArea();
        ModoClima modoAtual = modosClimatizacao.get(area);

        if (modoAtual == null) {
            modoAtual = ModoClima.Desligado;
        }

        if (ordem instanceof AreaVentilationOrderEvent) {

            AreaVentilationOrderEvent ventilacao = (AreaVentilationOrderEvent) ordem;

            if (ventilacao.isLigado()) {

                if (modoAtual == ModoClima.Aquecimento || modoAtual == ModoClima.Arrefecimento) {

                    mensagem("[Servidor] Ventilação impedida em " + area + ": " + modoAtual + " ativo.");
                    return;

                }

                modosClimatizacao.put(area, ModoClima.Ventilacao);

            } else if (modoAtual == ModoClima.Ventilacao) {

                modosClimatizacao.put(area, ModoClima.Desligado);

            }

        } else if (ordem instanceof AreaTemperatureOrderEvent) {

            AreaTemperatureOrderEvent temperatura = (AreaTemperatureOrderEvent) ordem;

            modosClimatizacao.put(area, temperatura.getModo());

            if (monitor != null) {
                monitor.atualizarCampo(area, "Ventilação", "Desligar (ordem)");
            }

        }

        if (monitor != null) {
            monitor.atualizarOrdem(ordem);
        }

        broker.publicarOrdem(ordem);

    }

    public static void main(String[] args) throws Exception {

        int porto = Integer.parseInt(args[0]);

        Servidor servidor = new Servidor(porto);

        SwingUtilities.invokeAndWait(() -> {
            servidor.monitor = new MonitorServidor();
        });

        servidor.mensagem("Servidor iniciado na porta " + porto);
        servidor.iniciar();

    }
}
