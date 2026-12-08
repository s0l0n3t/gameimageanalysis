import view.main;
import view.uidesign;
import view.theme.Theme;
import view.uidesigntest;

import javax.swing.*;
import java.awt.*;

public class App {
    public static void main(String[] args) {
        // Tema (renkler, yazı tipleri) view.theme.Theme içinde tanımlı
        Theme.install();

        SwingUtilities.invokeLater(() -> {
//            main mainForm = new main();
            uidesigntest frame = new uidesigntest();
            frame.setTitle("Game Image Analysis");
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
