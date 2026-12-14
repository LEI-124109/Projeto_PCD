package dashboard;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class JanelaDebug extends JFrame {

    private final JTextArea mensagens;
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("HH:mm:ss");

    public JanelaDebug() {

        setTitle("IscoT - Debug");
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setSize(650, 300);
        setLayout(new BorderLayout());

        JLabel titulo = new JLabel("Mensagens do sistema");
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        mensagens = new JTextArea();
        mensagens.setEditable(false);
        mensagens.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scroll = new JScrollPane(mensagens);

        add(titulo, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

    }

    public void adicionarMensagem(String mensagem) {

        String hora = LocalTime.now().format(formato);

        SwingUtilities.invokeLater(() -> {

            mensagens.append("[" + hora + "] " + mensagem + "\n");
            mensagens.setCaretPosition(mensagens.getDocument().getLength());

        });
    }
}
