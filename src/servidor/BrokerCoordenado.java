
package servidor;

import descricao.Area;
import events.Event;
import events.sensor.SensorEvent;
import events.highLevelOrder.HighLevelOrderEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class BrokerCoordenado {

    private static final int TIMEOUT = 5000;

    private final Map<Integer, Area> decisores =
            new HashMap<>();

    private final Map<Integer, Area> atuadores =
            new HashMap<>();

    private final Queue<EventoPendente<SensorEvent>>
            filaSensores = new LinkedList<>();

    private final Queue<EventoPendente<HighLevelOrderEvent>>
            filaOrdens = new LinkedList<>();

    private EventoPendente<SensorEvent> leituraAtiva;

    private EventoPendente<HighLevelOrderEvent> ordemAtiva;

    public BrokerCoordenado() {

        Thread gestorSensores =
                new Thread(this::gerirSensores);

        Thread gestorOrdens =
                new Thread(this::gerirOrdens);

        gestorSensores.setDaemon(true);
        gestorOrdens.setDaemon(true);

        gestorSensores.start();
        gestorOrdens.start();
    }

    // REGISTO DOS SUBSCRITORES

    public synchronized void registarDecisor(
            int id, Area area) {

        decisores.put(id, area);
    }

    public synchronized void registarAtuador(
            int id, Area area) {

        atuadores.put(id, area);
    }

    public synchronized void removerCliente(int id) {

        decisores.remove(id);
        atuadores.remove(id);

        notifyAll();
    }

    private Set<Integer> obterSubscritores(
            Map<Integer, Area> clientes, Area area) {

        Set<Integer> subscritores = new HashSet<>();

        for (Map.Entry<Integer, Area> cliente
                : clientes.entrySet()) {

            if (cliente.getValue() == area) {

                subscritores.add(cliente.getKey());
            }
        }

        return subscritores;
    }

    // PUBLICAÇÃO DE EVENTOS

    public synchronized void publicarLeitura(
            SensorEvent evento) {

        Set<Integer> subscritores =
                obterSubscritores(
                        decisores, evento.getArea());

        EventoPendente<SensorEvent> pendente =
                new EventoPendente<>(
                        evento, subscritores);

        filaSensores.add(pendente);

        System.out.println(
                "[Broker] Leitura publicada: "
                        + evento.getClass().getSimpleName()
                        + " | Subscritores: " + subscritores);

        notifyAll();
    }

    public synchronized void publicarOrdem(
            HighLevelOrderEvent evento) {

        Set<Integer> subscritores =
                obterSubscritores(
                        atuadores, evento.getArea());

        EventoPendente<HighLevelOrderEvent> pendente =
                new EventoPendente<>(
                        evento, subscritores);

        filaOrdens.add(pendente);

        System.out.println(
                "[Broker] Ordem publicada: "
                        + evento.getClass().getSimpleName()
                        + " | Subscritores: " + subscritores);

        notifyAll();
    }

    // DISPONIBILIZAÇÃO DE EVENTOS

    public synchronized EventoPendente<SensorEvent>
    consumirLeitura(int id)
            throws InterruptedException {

        while (true) {

            if (!decisores.containsKey(id)) {
                throw new IllegalStateException(
                        "Decisor não registado.");
            }

            if (leituraAtiva != null
                    && leituraAtiva.disponibilizar(id)) {

                return leituraAtiva;
            }

            wait();
        }
    }

    public synchronized EventoPendente<HighLevelOrderEvent>
    consumirOrdem(int id)
            throws InterruptedException {

        while (true) {

            if (!atuadores.containsKey(id)) {
                throw new IllegalStateException(
                        "Atuador não registado.");
            }

            if (ordemAtiva != null
                    && ordemAtiva.disponibilizar(id)) {

                return ordemAtiva;
            }

            wait();
        }
    }

    // CONFIRMAÇÃO DE CONSUMO

    public synchronized boolean confirmarLeitura(
            int id, EventoPendente<SensorEvent> evento) {

        if (evento == null || leituraAtiva != evento) {
            return false;
        }

        return evento.confirmarConsumo(id);
    }

    public synchronized boolean confirmarOrdem(
            int id,
            EventoPendente<HighLevelOrderEvent> evento) {

        if (evento == null || ordemAtiva != evento) {
            return false;
        }

        return evento.confirmarConsumo(id);
    }

    // GESTÃO DA FILA DOS SENSORES

    private void gerirSensores() {

        try {

            while (true) {

                EventoPendente<SensorEvent> evento;

                synchronized (this) {

                    while (filaSensores.isEmpty()) {
                        wait();
                    }

                    evento = filaSensores.peek();

                    leituraAtiva = evento;

                    notifyAll();
                }

                evento.aguardarConsumo(TIMEOUT);

                synchronized (this) {

                    leituraAtiva = null;

                    filaSensores.remove();

                    apresentarResultado(evento);

                    notifyAll();
                }
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }
    }

    // GESTÃO DA FILA DAS ORDENS

    private void gerirOrdens() {

        try {

            while (true) {

                EventoPendente<HighLevelOrderEvent> evento;

                synchronized (this) {

                    while (filaOrdens.isEmpty()) {
                        wait();
                    }

                    evento = filaOrdens.peek();

                    ordemAtiva = evento;

                    notifyAll();
                }

                evento.aguardarConsumo(TIMEOUT);

                synchronized (this) {

                    ordemAtiva = null;

                    filaOrdens.remove();

                    apresentarResultado(evento);

                    notifyAll();
                }
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }
    }

    private void apresentarResultado(
            EventoPendente<? extends Event> evento) {

        if (evento.todosConsumiram()) {

            System.out.println(
                    "[Broker] Evento removido: "
                            + "todos os subscritores consumiram.");

        } else {

            System.out.println(
                    "[Broker] Evento removido por timeout."
                            + " | Consumos pendentes: "
                            + evento.getNumeroPendentes());
        }
    }
}
