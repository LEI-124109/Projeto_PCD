package coordenacao;

public class TesteLatch {

    public static void main(String[] args) throws InterruptedException {

        ModifiedCountdownLatch latch = new ModifiedCountdownLatch(3);

        for (int i = 1; i <= 3; i++) {

            final int id = i;

            Thread consumidor = new Thread(() -> {

                try {

                    Thread.sleep(id * 1000);
                    System.out.println("Consumidor " + id + " confirmou o consumo.");

                    latch.countdown();

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                }
            });

            consumidor.start();

        }

        System.out.println("Servidor à espera dos consumidores...");

        long inicio = System.nanoTime();

        latch.await(5000);

        long duracao = (System.nanoTime() - inicio) / 1_000_000;

        System.out.println("Servidor pode remover o evento.");
        System.out.println("Tempo de espera: " + duracao + " ms");

    }
}
