package servidor;

import descricao.Area;
import descricao.Tipo;

import events.ConfirmationEvent;
import events.highLevelOrder.HighLevelOrderEvent;
import events.sensor.SensorEvent;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class TratadorDecisor extends TratadorCliente {

    public TratadorDecisor(Servidor servidor, Socket socket, ObjectInputStream in, ObjectOutputStream out, Area area) {
        super(servidor, socket, in, out, area);
    }

    @Override
    public Tipo getTipo() {
        return Tipo.Decisores;
    }

    @Override
    protected void atender() throws IOException, ClassNotFoundException {

        try {
            while (true) {

                EventoPendente<SensorEvent> pendente = servidor.getBroker().consumirLeitura(id);
                enviar(pendente.getEvento());
                Object confirmacao = in.readObject();

                if (!(confirmacao instanceof ConfirmationEvent)) {
                    throw new IOException("Confirmação inválida.");
                }

                ConfirmationEvent consumo = (ConfirmationEvent) confirmacao;

                if (consumo.getArea() != area) {
                    throw new IOException("Área da confirmação inválida.");
                }

                boolean confirmado = servidor.getBroker().confirmarLeitura(id, pendente);

                servidor.mensagem("[Servidor] Consumo da leitura por " + this + ": " + confirmado);

                Object resposta = in.readObject();

                if (resposta == null) {

                    servidor.mensagem("[Decisor] " + this + " | Sem ordem produzida.");
                    continue;

                }

                if (resposta instanceof HighLevelOrderEvent) {

                    HighLevelOrderEvent ordem = (HighLevelOrderEvent) resposta;

                    if (ordem.getArea() == area) {

                        servidor.mensagem("[Decisor] " + this + " | Ordem: " + ordem.getClass().getSimpleName());
                        servidor.processarOrdem(ordem);

                    } else {

                        servidor.mensagem("[Servidor] Área inválida.");

                    }

                } else {

                    throw new IOException("Ordem inválida.");

                }
            }
        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        }
    }
}
