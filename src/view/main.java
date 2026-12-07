package view;

import javax.swing.*;

public class main {
    private JPanel mainPanel;
    private JLabel label;
    private JButton button1;
    private JPanel photoPanel;

    public main() {
        button1.addActionListener(e -> label.setText("Deneme!"));
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}
