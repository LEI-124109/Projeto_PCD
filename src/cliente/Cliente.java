package cliente;

import descricao.Area;
import descricao.Tipo;
import events.RegistrationEvent;
import events.Event;
import decisor.MotorDecisao;
import events.highLevelOrder.HighLevelOrderEvent;
import events.sensor.SensorEvent;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class Cliente extends Thread {

    protected Tipo tipo;
    protected Area area;
    protected ObjectOutputStream out;
    protected ObjectInputStream in;
    private MotorDecisao motor = new MotorDecisao();

    public Cliente(Tipo tipo, Area area) {
        this.tipo = tipo;
        this.area = area;
    }

    public void ligar(String ip, int porto) throws IOException {
        Socket socket = new Socket(ip, porto);
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());

        enviar(new RegistrationEvent(tipo, area));
        System.out.println("Ligado como " + tipo + " em " + area);
    }

    // Fica ligado até o servidor fechar a ligação.
    public void esperar() throws IOException, ClassNotFoundException {
        while (true) {
            Event event = (Event) in.readObject();

            if(tipo == Tipo.Decisores && event instanceof SensorEvent) {
                HighLevelOrderEvent ev = motor.analisar((SensorEvent) event);
                enviar(ev);

            }else if(tipo == Tipo.Realizadores && event instanceof HighLevelOrderEvent) {
                System.out.println("Recebi a ordem " + event.getClass().getSimpleName());
                }
            }
        }


    public synchronized void enviar(Event evento) throws IOException {
        out.writeObject(evento);
        out.flush();
    }

    // Uso: IP PORTO Area Tipo   (ex.: localhost 8080 Sala Sensor)
    public static void main(String[] args) throws Exception {
        String ip = args[0];
        int porto = Integer.parseInt(args[1]);
        Area area = Area.valueOf(args[2]);
        Tipo tipo = Tipo.valueOf(args[3]);

        Cliente cliente = new Cliente(tipo, area);
        cliente.ligar(ip, porto);
        cliente.esperar();
    }
}