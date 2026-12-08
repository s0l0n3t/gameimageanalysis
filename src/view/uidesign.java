package view;

import javax.swing.*;
import java.awt.*;

public class uidesign {

    private JPanel panel1; //main
    private JLabel firstuplabel;
    private JLabel uplabelstatus;
    private JLabel seconduplabel;
    private JPanel upperPanel;


    public uidesign(){
        this.panel1.setPreferredSize(new Dimension(1000,600));
        panel1.setBackground(Color.decode("#212121"));
        upperPanel.setBackground(Color.decode("#333333"));
        moduleActivade();
    }
    public JPanel getMainPanel() {
        return panel1;
    }


    public void moduleActivade(){
        uplabelstatus.setText("module activated");
        uplabelstatus.setForeground(Color.decode("#1C8768"));
        uplabelstatus.setBackground(Color.decode("#BDE5D9"));
        
    }
}

