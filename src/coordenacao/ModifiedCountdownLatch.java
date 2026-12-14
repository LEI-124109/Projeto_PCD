package coordenacao;

public class ModifiedCountdownLatch {

    private int count;

    public ModifiedCountdownLatch(int count) {

        if (count < 0) {
            throw new IllegalArgumentException("O contador não pode ser negativo.");
        }

        this.count = count;

    }

    public synchronized void countdown() {

        if (count > 0) {

            count--;

            if (count == 0) {
                notifyAll();
            }
        }
    }

    public synchronized void await(int waitPeriod) throws InterruptedException {

        if (waitPeriod < 0) {
            throw new IllegalArgumentException("O tempo de espera não pode ser negativo.");
        }

        long limite = System.nanoTime() + waitPeriod * 1_000_000L;

        while (count > 0) {

            long restante = limite - System.nanoTime();

            if (restante <= 0) {
                return;
            }

            long milissegundos = restante / 1_000_000;
            int nanossegundos = (int) (restante % 1_000_000);

            wait(milissegundos, nanossegundos);

        }
    }
}
