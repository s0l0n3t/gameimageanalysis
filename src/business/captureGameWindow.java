package business;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinUser;
import com.sun.jna.win32.W32APIOptions;
import model.GameRegion;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/**
 * Oyun penceresinden görüntü yakalar.
 * Arayüzden bağımsızdır: sonucu BufferedImage olarak döndürür, gösterme işi view katmanındadır.
 * Bekleme içerdiği için arayüz thread'inde (EDT) değil, arka planda çağrılmalıdır.
 */
public class captureGameWindow {
    private static final String GAME_WINDOW_TITLE = "knight online";
    /** Pencerenin öne gelip çizilmesi için beklenen süre */
    private static final int FOCUS_DELAY_MS = 500;

    /** jna-platform'daki User32'de bulunmayan fonksiyonlar */
    private interface User32Ext extends User32 {
        User32Ext INSTANCE = Native.load("user32", User32Ext.class, W32APIOptions.DEFAULT_OPTIONS);

        boolean ClientToScreen(WinDef.HWND hWnd, WinDef.POINT lpPoint);
    }

    /**
     * Oyunun çizim alanında verilen bölgeyi yakalar.
     * Yalnızca o bölge ekrandan okunur; bölgenin konumu çizim alanının boyutundan hesaplanır.
     */
    public BufferedImage capture(GameRegion region) throws Exception {
        WinDef.HWND hwnd = findWindow(GAME_WINDOW_TITLE);
        if (hwnd == null) {
            throw new IllegalStateException(GAME_WINDOW_TITLE + " penceresi bulunamadı");
        }

        bringToFront(hwnd);

        Rectangle client = getClientArea(hwnd);
        Rectangle area = region.locate(client.width, client.height);
        area.translate(client.x, client.y);

        return new Robot().createScreenCapture(toRobotCoordinates(area));
    }

    /**
     * Oyunu öne getirir ve gerçekten önde olduğunu doğrular.
     * Windows, başka bir uygulamanın pencereyi öne almasını her zaman kabul etmez (foreground lock);
     * bu yüzden o an öndeki pencerenin giriş kuyruğuna geçici olarak bağlanılır.
     * Oyun yine de öne gelmezse yanlış bir görüntüyü analiz etmemek için hata fırlatılır.
     */
    private static void bringToFront(WinDef.HWND hwnd) throws InterruptedException {
        WinUser.WINDOWPLACEMENT placement = new WinUser.WINDOWPLACEMENT();
        User32.INSTANCE.GetWindowPlacement(hwnd, placement);
        if (placement.showCmd == User32.SW_SHOWMINIMIZED) {
            User32.INSTANCE.ShowWindow(hwnd, User32.SW_RESTORE);
        }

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
        Thread.sleep(FOCUS_DELAY_MS);

        if (!hwnd.equals(User32.INSTANCE.GetForegroundWindow())) {
            throw new IllegalStateException("Oyun penceresi öne getirilemedi; oyunu bir kez tıklayıp tekrar deneyin");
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
            if (title.startsWith(titlePart)) {
                found[0] = hwnd;
                return false;
            }
            return true;
        }, null);
        return found[0];
    }
}
