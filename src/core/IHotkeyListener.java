package core;

import java.util.Map;

/**
 * Klavye kısayollarını hangi program öndeyse ondan bağımsız olarak dinler. Uygulaması altyapı katmanındadır
 * (Infrastructure.WindowsHotkeyListener); core ve view yalnızca bu arayüzü bilir.
 */
public interface IHotkeyListener {

    /**
     * Tuşları uygulama kapanana kadar arka planda dinler; bir kez çağrılmalıdır.
     *
     * @param actions tuş kodu ({@link java.awt.event.KeyEvent}) başına yapılacak iş; arka plan thread'inden çağrılır
     */
    void listen(Map<Integer, Runnable> actions);
}
