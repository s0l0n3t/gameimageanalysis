package core;

import model.GenieState;

/**
 * Bir işlemden önce Genie'nin çalıştığını denetler ({@link PanelGuard} ile aynı yapı).
 * <p>
 * Durum {@link GenieDetector} ile okunur; Genie çalışmıyorsa {@link IGenieWarning} ile kullanıcı uyarılır.
 */
public class GenieGuard {

    private final GenieDetector detector;
    private final IGenieWarning warning;

    public GenieGuard(GenieDetector detector, IGenieWarning warning) {
        this.detector = detector;
        this.warning = warning;
    }

    /**
     * Genie çalışıyorsa true döner; çalışmıyorsa uyarı verip false döner.
     * Bekleme içerdiği için arayüz thread'inde değil, arka planda çağrılmalıdır.
     */
    public boolean requireActive() throws Exception {
        GenieState state = detector.state();
        if (state == GenieState.ACTIVE) {
            return true;
        }
        warning.genieNotActive(state);
        return false;
    }
}
