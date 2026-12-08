package view;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinUser;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class main {
    private static final String GAME_WINDOW_TITLE = "knight online";

    private JPanel mainPanel;
    private JLabel label;
    private JButton button1;
    private JPanel photoPanel;

    private final JLabel photoLabel = new JLabel();

    public main() {
        photoPanel.setLayout(new BorderLayout());
        photoPanel.add(photoLabel, BorderLayout.CENTER);

//        button1.addActionListener(e -> new Thread(this::captureGameWindow).start());
    }

    private void captureGameWindow() {
        WinDef.HWND hwnd = findWindow(GAME_WINDOW_TITLE);
        if (hwnd == null) {
            SwingUtilities.invokeLater(() -> label.setText("KnightOnline penceresi bulunamadı"));
            return;
        }

        try {
            WinUser.WINDOWPLACEMENT placement = new WinUser.WINDOWPLACEMENT();
            User32.INSTANCE.GetWindowPlacement(hwnd, placement);
            if (placement.showCmd == User32.SW_SHOWMINIMIZED) {
                User32.INSTANCE.ShowWindow(hwnd, User32.SW_RESTORE);
            }
            User32.INSTANCE.SetForegroundWindow(hwnd);
            Thread.sleep(500); // pencerenin öne gelip çizilmesini bekle

            WinDef.RECT r = new WinDef.RECT();
            User32.INSTANCE.GetWindowRect(hwnd, r);

            // GetWindowRect fiziksel piksel döner, Robot ise ölçekli (DPI) koordinat bekler
            AffineTransform t = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDefaultConfiguration().getDefaultTransform();
            Rectangle area = new Rectangle(
                    (int) (r.left / t.getScaleX()),
                    (int) (r.top / t.getScaleY()),
                    (int) ((r.right - r.left) / t.getScaleX()),
                    (int) ((r.bottom - r.top) / t.getScaleY()));

            BufferedImage image = new Robot().createScreenCapture(area);

            SwingUtilities.invokeLater(() -> {
                photoLabel.setIcon(new ImageIcon(image));
                label.setText(image.getWidth() + "x" + image.getHeight());
                Window window = SwingUtilities.getWindowAncestor(mainPanel);
                window.pack();
                window.toFront();
            });
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> label.setText("Hata: " + ex.getMessage()));
        }
    }

    private static WinDef.HWND findWindow(String titlePart) {
        WinDef.HWND[] found = new WinDef.HWND[1];
        User32.INSTANCE.EnumWindows((hwnd, data) -> {
            if (!User32.INSTANCE.IsWindowVisible(hwnd)) {
                return true;
            }
            char[] buffer = new char[512];
            User32.INSTANCE.GetWindowText(hwnd, buffer, buffer.length);
            String title = Native.toString(buffer).toLowerCase();
            if (title.startsWith(titlePart)) {
                found[0] = hwnd;
                return false;
            }
            return true;
        }, null);
        return found[0];
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}
