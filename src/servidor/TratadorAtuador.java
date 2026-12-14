package servidor;

import descricao.Area;
import descricao.Tipo;

import events.ConfirmationEvent;
import events.highLevelOrder.HighLevelOrderEvent;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class TratadorAtuador extends TratadorCliente {

    public TratadorAtuador(Servidor servidor, Socket socket, ObjectInputStream in, ObjectOutputStream out, Area area) {
        super(servidor, socket, in, out, area);
    }

    @Override
    public Tipo getTipo() {
        return Tipo.Realizadores;
    }

    @Override
    protected void atender() throws IOException, ClassNotFoundException {

        try {
            while (true) {

                EventoPendente<HighLevelOrderEvent> pendente = servidor.getBroker().consumirOrdem(id);
                enviar(pendente.getEvento());
                Object resposta = in.readObject();

                if (!(resposta instanceof ConfirmationEvent)) {
                    throw new IOException("Confirmação inválida.");
                }

                ConfirmationEvent confirmacao = (ConfirmationEvent) resposta;

                if (confirmacao.getArea() != area) {
                    throw new IOException("Área da confirmação inválida.");
                }

                boolean confirmado = servidor.getBroker().confirmarOrdem(id, pendente);
                servidor.mensagem("[Servidor] Consumo da ordem por " + this + ": " + confirmado);

            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        }
    }
}
