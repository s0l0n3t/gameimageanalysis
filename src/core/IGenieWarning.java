package core;

import model.GenieState;

/**
 * Genie çalışmıyorken kullanıcıya verilecek uyarı.
 * <p>
 * Uyarının nasıl gösterileceği arayüz katmanının işidir; iş katmanı yalnızca bu arayüzü çağırır
 * ({@link IPanelWarning} ile aynı yapı). Yeni bir gösterim için bu arayüzü uygulayan bir sınıfı
 * {@link GenieGuard}'a vermek yeterlidir.
 * Arka plan thread'inden çağrılabilir; Swing bileşenine dokunan uygulama işi arayüz thread'ine aktarmalıdır.
 */
public interface IGenieWarning {

    /**
     * Genie'nin çalışmadığını bildirir.
     *
     * @param state okunan durum: {@link GenieState#INACTIVE} (durmuş) ya da {@link GenieState#UNKNOWN} (düğme bulunamadı)
     */
    void genieNotActive(GenieState state);
}
