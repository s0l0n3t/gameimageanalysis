import Infrastructure.AppLogger;
import view.main;
import view.uidesign;
import view.theme.Theme;
import view.uidesigntest;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class App {

    /**
     * Açılışta uzun süren, birbirinden bağımsız hazırlıklar. Tema yüklenirken arka planda yapılır; pencere
     * oluşturulurken hazır oldukları için beklenmez. Yeni bir hazırlık için listeye bir satır eklemek yeterlidir.
     */
    private static final List<Runnable> PREPARATIONS = List.of(
            AppLogger::prepare,
            () -> GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()); // ekran kartı

    public static void main(String[] args) {
        PREPARATIONS.forEach(preparation -> Thread.ofPlatform().daemon().start(preparation));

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
