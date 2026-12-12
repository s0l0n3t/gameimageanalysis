package view;

import config.NotificationConfig;
import core.INotifier;
import model.ErrorSeverity;
import view.theme.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Bildirimleri ekranın sağ altında, görev çubuğunun üstünde {@link NotificationDialog} ile gösterir.
 * Aynı anda tek bildirim durur. Hangi thread'den çağrılırsa çağrılsın pencere işleri arayüz thread'inde yapılır.
 */
public class NotificationPresenter implements INotifier {

    /** Open'a basılınca yapılacak iş */
    private final Runnable open;
    /** Süreli bildirimi (uyarı, bilgi) süresi dolunca kapatır */
    private final Timer closeTimer = new Timer(NotificationConfig.WARNING_DURATION_MS, e -> clear());
    /** Son gösterilen bildirim; yoksa null */
    private NotificationDialog current;

    /** @param open Open'a basılınca yapılacak iş (ör. oyunu öne getirmek) */
    public NotificationPresenter(Runnable open) {
        this.open = open;
        closeTimer.setRepeats(false);
    }

    @Override
    public void show(String headline, String detail, ErrorSeverity severity) {
        show(headline, detail, open, severity == ErrorSeverity.WARNING);
    }

    @Override
    public void inform(String headline, String detail) {
        show(headline, detail, null, true);
    }

    private void show(String headline, String detail, Runnable open, boolean timed) {
        onUiThread(() -> {
            close();
            current = new NotificationDialog(headline, detail, open);
            Rectangle desktop = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            current.setLocation(desktop.x + desktop.width - current.getWidth() - Theme.NOTIFICATION_MARGIN,
                    desktop.y + desktop.height - current.getHeight() - Theme.NOTIFICATION_MARGIN);
            current.setVisible(true);
            if (timed) {
                closeTimer.restart();
            }
        });
    }

    @Override
    public void clear() {
        onUiThread(this::close);
    }

    private void close() {
        closeTimer.stop();
        if (current != null) {
            current.dispose();
            current = null;
        }
    }

    private static void onUiThread(Runnable task) {
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }
}
