package dashboard;

import descricao.Area;

import javax.swing.*;
import java.util.function.Supplier;

public class JanelaDispositivo {

    public static Area lerArea(String[] args) {

        if (args.length != 1) throw new IllegalArgumentException("Uso: Area (ex.: Sala)");
        return Area.valueOf(args[0]);

    }

    public static void abrir(String titulo, Supplier<JPanel> painel) {

        SwingUtilities.invokeLater(() -> {

            JFrame janela = new JFrame(titulo);

            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            janela.setContentPane(painel.get());
            janela.pack();
            janela.setLocationByPlatform(true);
            janela.setVisible(true);

        });
    }
}
