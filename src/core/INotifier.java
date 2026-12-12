package core;

import model.ErrorSeverity;

/**
 * Uygulama arkadayken de kullanıcının göreceği bildirim.
 * <p>
 * Bildirimin nasıl gösterileceği arayüz katmanının işidir ({@link IPanelWarning} ile aynı yapı). Yeni bir gösterim
 * (ör. Windows bildirimi) için bu arayüzü uygulayan bir sınıf yazmak yeterlidir.
 * Her thread'den çağrılabilir.
 */
public interface INotifier {

    /**
     * Bildirimi gösterir; önceki bildirim varsa yerine geçer.
     *
     * @param headline ne olduğu, kısa (ör. "Envanter kapalı, kontrol durdu")
     * @param detail   ayrıntı ya da kullanıcının yapması gereken
     * @param severity {@link ErrorSeverity#ERROR} kullanıcı kapatana kadar kalır, {@link ErrorSeverity#WARNING} süreyle kapanır
     */
    void show(String headline, String detail, ErrorSeverity severity);

    /** Gösterilen bildirim varsa kapatır */
    void clear();
}
