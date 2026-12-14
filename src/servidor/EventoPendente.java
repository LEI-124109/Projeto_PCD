package servidor;

import coordenacao.ModifiedCountdownLatch;

import events.Event;

import java.util.HashSet;
import java.util.Set;

public class EventoPendente<T extends Event> {

    private final T evento;
    private final Set<Integer> consumidoresPendentes;
    private final Set<Integer> consumidoresNotificados;
    private final ModifiedCountdownLatch latch;

    public EventoPendente(T evento, Set<Integer> consumidores) {

        this.evento = evento;
        this.consumidoresPendentes = new HashSet<>(consumidores);
        this.consumidoresNotificados = new HashSet<>();
        this.latch = new ModifiedCountdownLatch(consumidoresPendentes.size());

    }

    public T getEvento() {
        return evento;
    }

    public synchronized boolean podeConsumir(int id) {
        return consumidoresPendentes.contains(id) && !consumidoresNotificados.contains(id);
    }

    public synchronized boolean disponibilizar(int id) {

        if (!podeConsumir(id)) {
            return false;
        }

        consumidoresNotificados.add(id);

        return true;

    }

    public synchronized boolean confirmarConsumo(int id) {

        if (!consumidoresNotificados.contains(id)) {
            return false;
        }

        if (consumidoresPendentes.remove(id)) {

            latch.countdown();

            return true;

        }

        return false;

    }

    public synchronized boolean todosConsumiram() {
        return consumidoresPendentes.isEmpty();
    }

    public synchronized int getNumeroPendentes() {
        return consumidoresPendentes.size();
    }

    public void aguardarConsumo(int waitPeriod) throws InterruptedException {
        latch.await(waitPeriod);
    }
}
