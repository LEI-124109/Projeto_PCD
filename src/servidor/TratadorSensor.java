package servidor;

import descricao.Area;
import descricao.Tipo;

import events.sensor.SensorEvent;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class TratadorSensor extends TratadorCliente {

    public TratadorSensor(Servidor servidor, Socket socket, ObjectInputStream in, ObjectOutputStream out, Area area) {
        super(servidor, socket, in, out, area);
    }

    @Override
    public Tipo getTipo() {
        return Tipo.Sensor;
    }

    @Override
    protected void atender() throws IOException, ClassNotFoundException {

        while (true) {

            Object objeto = in.readObject();

            if (objeto instanceof SensorEvent) {

                SensorEvent leitura = (SensorEvent) objeto;

                if (leitura.getArea() == area) {

                    if (servidor.getMonitor() != null) {
                        servidor.getMonitor().atualizarLeitura(leitura);
                    }

                    servidor.mensagem("[Sensor] " + this + " | " + leitura.getClass().getSimpleName() + " | Valor: " + leitura.getValue());
                    servidor.getBroker().publicarLeitura(leitura);

                } else {

                    servidor.mensagem("[Servidor] Área inválida.");

                }
            } else {

                servidor.mensagem("[Servidor] Evento inválido.");

            }
        }
    }
}
