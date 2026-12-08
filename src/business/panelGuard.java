package business;

import model.GamePanel;

/**
 * Bir işlemden önce gerekli panelin oyunda açık olduğunu denetler.
 * <p>
 * Panelin durumu {@link panelStateDetector} ile okunur (bu sırada oyun öne getirilir);
 * panel kapalıysa {@link panelWarning} ile kullanıcı uyarılır.
 */
public class panelGuard {

    private final panelStateDetector detector;
    private final panelWarning warning;

    public panelGuard(panelStateDetector detector, panelWarning warning) {
        this.detector = detector;
        this.warning = warning;
    }

    /**
     * Panel açıksa true döner; kapalıysa uyarı verip false döner.
     * Bekleme içerdiği için arayüz thread'inde değil, arka planda çağrılmalıdır.
     */
    public boolean requireOpen(GamePanel panel) throws Exception {
        if (detector.isOpen(panel)) {
            return true;
        }
        warning.panelClosed(panel);
        return false;
    }
}
