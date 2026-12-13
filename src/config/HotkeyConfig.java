package config;

import java.awt.event.KeyEvent;

/**
 * Uygulama açıkken her yerden (oyunda, başka bir programda, pencere gizliyken) çalışan kısayol tuşları.
 * Yeni bir kısayol için buraya bir satır eklemek ve view'da yapacağı işi bağlamak yeterlidir.
 */
public final class HotkeyConfig {

    /** Kontrol döngüsünü başlatan tuş */
    public static final int START = KeyEvent.VK_PAGE_UP;

    private HotkeyConfig() {
    }
}
