package core;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.win32.W32APIOptions;
import Exception.GameException;
import model.ErrorType;
import model.GameRegion;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/**
 * Oyun penceresinden görüntü yakalar.
 * Arayüzden bağımsızdır: sonucu BufferedImage olarak döndürür, gösterme işi view katmanındadır.
 * Bekleme içerdiği için arayüz thread'inde (EDT) değil, arka planda çağrılmalıdır.
 */
public class CaptureGameWindow {
    private static final String GAME_WINDOW_TITLE = "Knight Online Client";
    /** Pencerenin öne gelip çizilmesi için beklenen süre */
    private static final int FOCUS_DELAY_MS = 500;
    /** Simge durumundan açılan pencerenin çizim alanının oluşması için en uzun bekleme */
    private static final int RESTORE_TIMEOUT_MS = 3000;
    /** Bekleme sırasında pencere durumunun yeniden sorgulanma aralığı */
    private static final int POLL_INTERVAL_MS = 50;
    /** Windows'un daha yüksek yetkili pencereye erişimi reddettiğinde döndürdüğü hata kodu */
    private static final int ERROR_ACCESS_DENIED = 5;

    /** jna-platform'daki User32'de bulunmayan fonksiyonlar */
    private interface User32Ext extends User32 {
        User32Ext INSTANCE = Native.load("user32", User32Ext.class, W32APIOptions.DEFAULT_OPTIONS);

        boolean ClientToScreen(WinDef.HWND hWnd, WinDef.POINT lpPoint);

        boolean IsIconic(WinDef.HWND hWnd);
    }

    /**
     * Oyunun çizim alanında verilen bölgeyi yakalar.
     * Yalnızca o bölge ekrandan okunur; bölgenin konumu çizim alanının boyutundan hesaplanır.
     */
    public BufferedImage capture(GameRegion region) throws Exception {
        Rectangle client = clientOnScreen();
        Rectangle area = region.locate(client.width, client.height);
        area.translate(client.x, client.y);

        return new Robot().createScreenCapture(toRobotCoordinates(area));
    }

    /**
     * Oyunun çizim alanının tamamını yakalar.
     * Yeri sabit olmayan (kullanıcının taşıyabildiği) pencereleri ekranda aramak için kullanılır.
     */
    public BufferedImage captureScreen() throws Exception {
        return new Robot().createScreenCapture(toRobotCoordinates(clientOnScreen()));
    }

    /** Oyunu öne getirir; simge durumundaysa geri açar */
    public void focus() throws InterruptedException {
        focusedWindow();
    }

    /** Oyunu öne getirir ve çizim alanının ekrandaki yerini döndürür */
    private static Rectangle clientOnScreen() throws Exception {
        return getClientArea(focusedWindow());
    }

    /** Oyun penceresini bulur ve öne getirir */
    private static WinDef.HWND focusedWindow() throws InterruptedException {
        WinDef.HWND hwnd = findWindow(GAME_WINDOW_TITLE);
        if (hwnd == null) {
            throw new GameException(ErrorType.GAME_WINDOW_NOT_FOUND, GAME_WINDOW_TITLE + " penceresi bulunamadı");
        }

        bringToFront(hwnd);

        return hwnd;
    }

    /**
     * Oyunu öne getirir ve gerçekten önde ve çizilebilir olduğunu doğrular.
     * Simge durumundaki (görev çubuğuna küçültülmüş, örn. "masaüstünü göster" sonrası) pencerenin
     * çizim alanı Windows tarafından 0x0 bildirilir; bu yüzden önce geri açılır ve çizim alanı
     * oluşana kadar beklenir.
     * Windows, başka bir uygulamanın pencereyi öne almasını her zaman kabul etmez (foreground lock);
     * bu yüzden o an öndeki pencerenin giriş kuyruğuna geçici olarak bağlanılır.
     * Oyun yine de öne gelmezse yanlış bir görüntüyü analiz etmemek için hata fırlatılır.
     */
    private static void bringToFront(WinDef.HWND hwnd) throws InterruptedException {
        if (isReady(hwnd)) {
            return; // zaten önde ve çizili: beklemeye gerek yok
        }
        if (User32Ext.INSTANCE.IsIconic(hwnd)) {
            restore(hwnd);
        }
        if (!hwnd.equals(User32.INSTANCE.GetForegroundWindow())) {
            setForeground(hwnd);
        }

        long deadline = System.currentTimeMillis() + RESTORE_TIMEOUT_MS;
        while (!isReady(hwnd) && System.currentTimeMillis() < deadline) {
            Thread.sleep(POLL_INTERVAL_MS);
        }
        if (User32Ext.INSTANCE.IsIconic(hwnd) || getClientArea(hwnd).isEmpty()) {
            throw new GameException(ErrorType.GAME_WINDOW_NOT_RESTORED, "Oyun penceresi simge durumundan açılamadı; oyunu görev çubuğundan açıp tekrar deneyin");
        }
        if (!hwnd.equals(User32.INSTANCE.GetForegroundWindow())) {
            throw new GameException(ErrorType.GAME_WINDOW_NOT_FOCUSED, "Oyun penceresi öne getirilemedi; oyunu bir kez tıklayıp tekrar deneyin");
        }
        Thread.sleep(FOCUS_DELAY_MS); // oyunun yeni karesini çizmesi için
    }

    /** Pencere önde, simge durumunda değil ve çizim alanı oluşmuş mu */
    private static boolean isReady(WinDef.HWND hwnd) {
        return hwnd.equals(User32.INSTANCE.GetForegroundWindow())
                && !User32Ext.INSTANCE.IsIconic(hwnd)
                && !getClientArea(hwnd).isEmpty();
    }

    /**
     * Simge durumundaki pencereyi geri açar.
     * Oyun yönetici olarak çalışıyorsa Windows, daha düşük yetkili bu uygulamanın isteğini reddeder.
     */
    private static void restore(WinDef.HWND hwnd) {
        Kernel32.INSTANCE.SetLastError(0);
        User32.INSTANCE.ShowWindow(hwnd, User32.SW_RESTORE);
        if (Kernel32.INSTANCE.GetLastError() == ERROR_ACCESS_DENIED) {
            throw new GameException(ErrorType.GAME_WINDOW_ACCESS_DENIED, "Oyun yönetici olarak çalıştığı için simge durumundan açılamıyor; "
                    + "oyunu görev çubuğundan açın ya da bu uygulamayı da yönetici olarak çalıştırın");
        }
    }

    private static void setForeground(WinDef.HWND hwnd) {
        WinDef.HWND foreground = User32.INSTANCE.GetForegroundWindow();
        WinDef.DWORD ownThread = new WinDef.DWORD(Kernel32.INSTANCE.GetCurrentThreadId());
        WinDef.DWORD foregroundThread = new WinDef.DWORD(
                User32.INSTANCE.GetWindowThreadProcessId(foreground, null));
        boolean attached = !ownThread.equals(foregroundThread)
                && User32.INSTANCE.AttachThreadInput(ownThread, foregroundThread, true);
        try {
            User32.INSTANCE.BringWindowToTop(hwnd);
            User32.INSTANCE.SetForegroundWindow(hwnd);
        } finally {
            if (attached) {
                User32.INSTANCE.AttachThreadInput(ownThread, foregroundThread, false);
            }
        }
    }

    /**
     * Oyunun çizim alanını (başlık çubuğu ve kenarlıklar hariç) ekran koordinatında döndürür.
     */
    private static Rectangle getClientArea(WinDef.HWND hwnd) {
        WinDef.RECT clientRect = new WinDef.RECT();
        User32.INSTANCE.GetClientRect(hwnd, clientRect);

        WinDef.POINT origin = new WinDef.POINT(0, 0);
        User32Ext.INSTANCE.ClientToScreen(hwnd, origin);

        return new Rectangle(origin.x, origin.y, clientRect.right, clientRect.bottom);
    }

    /** Windows fiziksel piksel döner, Robot ise ölçekli (DPI) koordinat bekler */
    private static Rectangle toRobotCoordinates(Rectangle physical) {
        AffineTransform t = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDefaultConfiguration().getDefaultTransform();
        return new Rectangle(
                (int) (physical.x / t.getScaleX()),
                (int) (physical.y / t.getScaleY()),
                (int) (physical.width / t.getScaleX()),
                (int) (physical.height / t.getScaleY()));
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
            if (title.startsWith(titlePart.toLowerCase())) {
                found[0] = hwnd;
                return false;
            }
            return true;
        }, null);
        return found[0];
    }
}
