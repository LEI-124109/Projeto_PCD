
package dashboard;

import descricao.Area;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {

    private final Area area;

    private PainelSensor painelSensores;
    private PainelDecisor painelDecisores;
    private PainelAtuador painelAtuadores;

    public MainWindow(Area area) {

        this.area = area;

        setTitle("IscoT - " + area);
        setSize(650, 500);
        setMinimumSize(new Dimension(450, 350));

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        createHeader();
        createTabs();
    }

    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("IscoT - " + area);

        title.setFont(
                new Font("SansSerif", Font.BOLD, 22));

        header.add(title, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);
    }

    private void createTabs() {

        JTabbedPane tabs = new JTabbedPane();

        painelAtuadores = new PainelAtuador(area);

        painelDecisores = new PainelDecisor(
                ordem -> painelAtuadores.receberOrdem(ordem));

        painelSensores = new PainelSensor(
                area,
                evento -> painelDecisores.receberEvento(evento));

        tabs.addTab("Sensores", painelSensores);
        tabs.addTab("Decisores", painelDecisores);
        tabs.addTab("Atuadores", painelAtuadores);

        add(tabs, BorderLayout.CENTER);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            Area[] areas = {
                    Area.Sala,
                    Area.Quarto,
                    Area.Cozinha,
                    Area.WC,
                    Area.Jardim
            };

            for (int i = 0; i < areas.length; i++) {

                MainWindow janela = new MainWindow(areas[i]);

                janela.setLocation(30 + (i % 3) * 420, 30 + (i / 3) * 380);
                janela.setVisible(true);

            }
        });
    }
}
