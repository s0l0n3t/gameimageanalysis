package business;

import model.GamePanel;

/**
 * Gerekli bir panel oyunda kapalıyken kullanıcıya verilecek uyarı.
 * <p>
 * Uyarının nasıl gösterileceği (liste satırı, iletişim kutusu, bildirim, ses vb.) arayüz katmanının işidir;
 * iş katmanı yalnızca bu arayüzü çağırır. Yeni bir gösterim için bu arayüzü uygulayan bir sınıf yazıp
 * {@link PanelGuard}'a vermek yeterlidir.
 * Arka plan thread'inden çağrılabilir; Swing bileşenine dokunan uygulama işi arayüz thread'ine aktarmalıdır.
 */
public interface IPanelWarning {

    /** Panelin kapalı olduğunu bildirir */
    void panelClosed(GamePanel panel);
}
