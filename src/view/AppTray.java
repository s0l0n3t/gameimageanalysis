package view;

import view.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.util.function.Supplier;

/**
 * Pencere simge durumuna küçültülünce onu görev çubuğu yerine Windows'un gizli simgelerine (sistem tepsisi) indirir;
 * tepsideki simgeye tıklanınca geri açar. Simge, kontrolün çalışıp çalışmadığını gösterir; üstüne gelince özet yazısı,
 * sağ tıklayınca menü ({@link #createMenu}) çıkar.
 * Sistem tepsisi yoksa pencere her zamanki gibi görev çubuğuna küçülür.
 */
public class AppTray {

    private final JFrame window;
    /** Simgenin üstüne gelince çıkan yazının güncel hali */
    private final Supplier<String> summary;
    /** Pencere gizliyken yazıyı her saniye yeniler; fare simgenin üstünde dururken de güncel kalır */
    private final Timer summaryTimer = new Timer(1000, e -> refreshSummary());
    /** Menüdeki Start service / Stop service */
    private final MenuItem serviceItem = new MenuItem();
    /** Son açılan hakkında penceresi; hiç açılmadıysa null */
    private AboutDialog about;
    /** Tepsideki simge; pencere açıkken null */
    private TrayIcon icon;
    private boolean running;

    /**
     * @param window  gizli simgelere indirilecek pencere
     * @param summary simgenin üstüne gelince gösterilecek yazı; pencere gizliyken her saniye yeniden sorulur
     * @param toggleService menüdeki Start service / Stop service'e basılınca yapılacak iş
     */
    public AppTray(JFrame window, Supplier<String> summary, Runnable toggleService) {
        this.window = window;
        this.summary = summary;
        serviceItem.addActionListener(e -> toggleService.run());
        setRunning(false);
        if (SystemTray.isSupported()) {
            window.addWindowStateListener(e -> {
                if ((e.getNewState() & Frame.ICONIFIED) != 0) {
                    hide();
                }
            });
        }
    }

    /** Kontrol başlayınca / durunca simgeyi ve menüyü yeni duruma geçirir */
    public void setRunning(boolean running) {
        this.running = running;
        serviceItem.setLabel(running ? "Stop service" : "Start service");
        if (icon != null) {
            icon.setImage(Theme.trayIcon(running));
        }
    }

    private void hide() {
        TrayIcon tray = new TrayIcon(Theme.trayIcon(running), summary.get(), createMenu());
        tray.setImageAutoSize(true);
        tray.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    restore();
                }
            }
        });
        try {
            SystemTray.getSystemTray().add(tray);
        } catch (AWTException e) {
            return; // tepsiye eklenemedi: pencere görev çubuğunda kalır
        }
        icon = tray;
        summaryTimer.start();
        window.setVisible(false);
    }

    /** Sağ tık menüsü; yeni bir seçenek için buraya bir satır eklemek yeterlidir */
    private PopupMenu createMenu() {
        MenuItem dashboard = item("Show Dashboard", this::restore);
        dashboard.setFont(Theme.FONT_MENU_MAIN);

        PopupMenu menu = new PopupMenu();
        menu.setFont(Theme.FONT_MENU);
        menu.add(dashboard);
        menu.addSeparator();
        menu.add(serviceItem);
        menu.add(item("About", this::showAbout));
        menu.add(item("Exit", this::exit));
        return menu;
    }

    private static MenuItem item(String text, Runnable action) {
        MenuItem item = new MenuItem(text);
        item.addActionListener(e -> action.run());
        return item;
    }

    private void showAbout() {
        if (about == null || !about.isDisplayable()) {
            about = new AboutDialog();
        }
        about.setVisible(true);
        about.toFront();
    }

    /** Penceredeki X ile aynı: uygulama kapanır */
    private void exit() {
        window.dispatchEvent(new WindowEvent(window, WindowEvent.WINDOW_CLOSING));
    }

    private void refreshSummary() {
        icon.setToolTip(summary.get());
    }

    private void restore() {
        if (icon == null) {
            return; // çift tıklamanın ikincisi
        }
        summaryTimer.stop();
        SystemTray.getSystemTray().remove(icon);
        icon = null;
        window.setExtendedState(Frame.NORMAL);
        window.setVisible(true);
        window.toFront();
    }
}
