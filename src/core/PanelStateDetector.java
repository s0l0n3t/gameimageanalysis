package core;

import Exception.GameException;
import model.ErrorType;
import model.GamePanel;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;

/**
 * Oyundaki bir panelin (envanter vb.) açık olup olmadığını söyler.
 * <p>
 * Yöntem: panelin açıkken her zaman aynı görünen işaret bölgesi oyundan yakalanır ve
 * {@code resources/panels/<PANEL>.png} görüntüsüyle piksel piksel karşılaştırılır.
 * Panel açıksa fark ~0, kapalıysa (arkadaki oyun dünyası görünür) çok büyüktür.
 * Arayüz sabit olduğu için kaydırarak arama gerekmez; yalnızca işaret bölgesi okunur.
 */
public class PanelStateDetector {

    /** İşaret görüntülerinin classpath'teki klasörü */
    private static final String MARKER_FOLDER = "/panels/";
    /** Piksel başına ortalama fark (0-255) bunu geçmezse panel açık sayılır */
    private static final double MAX_MARKER_DIFFERENCE = 12.0;

    private final CaptureGameWindow capture;
    private final Map<GamePanel, BufferedImage> markers = new EnumMap<>(GamePanel.class);

    public PanelStateDetector(CaptureGameWindow capture) {
        this.capture = capture;
    }

    /**
     * Paneli oyundan yakalayıp açık olup olmadığını döndürür.
     * Bekleme içerdiği için arayüz thread'inde değil, arka planda çağrılmalıdır.
     */
    public boolean isOpen(GamePanel panel) throws Exception {
        return isOpen(panel, capture.capture(panel.getMarker()));
    }

    /** Daha önce yakalanmış bir işaret görüntüsünden panelin açık olup olmadığını döndürür */
    public boolean isOpen(GamePanel panel, BufferedImage markerImage) {
        return difference(markerImage, marker(panel)) <= MAX_MARKER_DIFFERENCE;
    }

    /** Kanal başına ortalama renk farkı (0-255) */
    private static double difference(BufferedImage actual, BufferedImage expected) {
        if (actual.getWidth() != expected.getWidth() || actual.getHeight() != expected.getHeight()) {
            return Double.MAX_VALUE;
        }
        long total = 0;
        for (int y = 0; y < expected.getHeight(); y++) {
            for (int x = 0; x < expected.getWidth(); x++) {
                int a = actual.getRGB(x, y);
                int b = expected.getRGB(x, y);
                total += Math.abs(((a >> 16) & 0xFF) - ((b >> 16) & 0xFF))
                        + Math.abs(((a >> 8) & 0xFF) - ((b >> 8) & 0xFF))
                        + Math.abs((a & 0xFF) - (b & 0xFF));
            }
        }
        return (double) total / (expected.getWidth() * expected.getHeight() * 3);
    }

    /** İşaret görüntüsünü ilk kullanımda yükler */
    private BufferedImage marker(GamePanel panel) {
        return markers.computeIfAbsent(panel, p -> {
            String path = MARKER_FOLDER + p.name() + ".png";
            try (InputStream in = PanelStateDetector.class.getResourceAsStream(path)) {
                if (in == null) {
                    throw new GameException(ErrorType.RESOURCE_NOT_FOUND, path + " not found");
                }
                return ImageIO.read(in);
            } catch (IOException e) {
                throw new GameException(ErrorType.RESOURCE_UNREADABLE, path + " could not be read", e);
            }
        });
    }
}
