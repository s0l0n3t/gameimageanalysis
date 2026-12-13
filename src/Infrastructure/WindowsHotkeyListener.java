package Infrastructure;

import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinUser;
import core.IAppLogger;
import core.IHotkeyListener;
import model.ErrorType;

import java.awt.event.KeyEvent;
import java.util.Map;

/**
 * {@link IHotkeyListener}'ın Windows uygulaması: tuşlar Windows'a kısayol olarak kaydedilir (RegisterHotKey),
 * yalnızca o tuşlara basılınca haber gelir; diğer tuşlar izlenmez, hiçbir programa tuş gönderilmez.
 * <p>
 * Uygulama açıkken kaydedilen tuş öndeki programa iletilmez. Ctrl, Shift ya da Alt ile basılınca kısayol sayılmaz.
 * Kayıt, uygulama kapanınca Windows tarafından kaldırılır.
 */
public class WindowsHotkeyListener implements IHotkeyListener {

    private final IAppLogger logger;

    /** @param logger dinlenemeyen tuşların yazılacağı log */
    public WindowsHotkeyListener(IAppLogger logger) {
        this.logger = logger;
    }

    @Override
    public void listen(Map<Integer, Runnable> actions) {
        Thread thread = new Thread(() -> run(actions), "hotkeys");
        thread.setDaemon(true); // uygulamanın kapanmasını engellemez
        thread.start();
    }

    /** Tuşları kaydedip basılmalarını bekler; Windows haberi yalnızca kaydı yapan thread'e verir */
    private void run(Map<Integer, Runnable> actions) {
        // Kayıt numarası tuşun kendi kodudur: KeyEvent kodları Windows'un sanal tuş kodlarıyla (VK) aynıdır
        for (int key : actions.keySet()) {
            // MOD_NOREPEAT: tuş basılı tutulunca tek basış sayılır
            if (!User32.INSTANCE.RegisterHotKey(null, key, WinUser.MOD_NOREPEAT, key)) {
                logger.error(ErrorType.HOTKEY_UNAVAILABLE,
                        KeyEvent.getKeyText(key) + " başka bir program tarafından kullanılıyor olabilir");
            }
        }
        WinUser.MSG message = new WinUser.MSG();
        while (User32.INSTANCE.GetMessage(message, null, 0, 0) > 0) {
            if (message.message == WinUser.WM_HOTKEY) {
                actions.get(message.wParam.intValue()).run();
            }
        }
    }
}
