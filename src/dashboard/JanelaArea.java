package dashboard;

import descricao.Area;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class JanelaArea extends JFrame {

    private final Area area;
    private final JPanel painel;
    private final Map<String, JTextField> campos = new HashMap<>();
    private final DefaultListModel<String> clientes = new DefaultListModel<>();

    public JanelaArea(Area area) {

        this.area = area;

        setTitle("IscoT - " + area);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setResizable(false);

        painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        criarComponentes();
        criarListaClientes();

        add(painel);

        pack();

    }

    private void criarComponentes() {

        switch (area) {

            case Sala:

                adicionarCampo("Temperatura", "Sem leitura");
                adicionarCampo("Luminosidade", "Sem leitura");
                adicionarCampo("Lâmpada", "Desconhecido");
                adicionarCampo("Ar condicionado", "Desconhecido");
                break;

            case Quarto:

                adicionarCampo("Temperatura", "Sem leitura");
                adicionarCampo("Luminosidade", "Sem leitura");
                adicionarCampo("Lâmpada", "Desconhecido");
                adicionarCampo("Ar condicionado", "Desconhecido");
                break;

            case Cozinha:

                adicionarCampo("Luminosidade", "Sem leitura");
                adicionarCampo("Lâmpada", "Desconhecido");
                break;

            case WC:

                adicionarCampo("Humidade do ar", "Sem leitura");
                adicionarCampo("Ventilação", "Desconhecido");
                break;

            case Jardim:

                adicionarCampo("Humidade do solo", "Sem leitura");
                adicionarCampo("Rega", "Desconhecido");
                break;

        }
    }

    private void adicionarCampo(String nome, String valor) {

        JLabel label = new JLabel(nome + ":");
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField campo = new JTextField(valor, 24);

        campo.setEditable(false);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        campos.put(nome, campo);

        painel.add(label);
        painel.add(campo);
        painel.add(Box.createVerticalStrut(8));

    }

    private void criarListaClientes() {

        JLabel label = new JLabel("Clientes inscritos:");
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        JList<String> lista = new JList<>(clientes);
        JScrollPane scroll = new JScrollPane(lista);

        scroll.setPreferredSize(new Dimension(280, 100));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        painel.add(label);
        painel.add(scroll);

    }

    public void atualizarCampo(String nome, String valor) {

        SwingUtilities.invokeLater(() -> {

            JTextField campo = campos.get(nome);

            if (campo != null) {
                campo.setText(valor);
            }

        });
    }

    public void adicionarCliente(String cliente) {

        SwingUtilities.invokeLater(() -> {

            if (!clientes.contains(cliente)) {
                clientes.addElement(cliente);
            }

        });
    }

    public void removerCliente(String cliente) {

        SwingUtilities.invokeLater(() -> clientes.removeElement(cliente));

    }
}
