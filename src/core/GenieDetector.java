package core;

import Exception.GameException;
import model.ErrorType;
import model.GenieState;

import javax.imageio.ImageIO;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;

/**
 * Oyunun Genie'sinin (bot) çalışıp çalışmadığını söyler.
 * <p>
 * Yöntem: "Knight Genie" panelindeki başlat/durdur düğmesi ekranda aranır. Her durumun düğme görüntüsü
 * {@code resources/genie/<DURUM>.png} dosyasındadır (çalışırken turuncu kare, dururken turuncu üçgen);
 * oyun ekranında hangisi bulunursa Genie o durumdadır, hiçbiri yoksa panel kapalıdır.
 * Kullanıcı paneli taşıyabildiği için düğmenin yeri sabit değildir: önce son bulunduğu yere bakılır,
 * orada yoksa ekranın tamamı taranır. Karakterin üstünde dönen "GENIE" yazısı kullanılmaz; o yazı dönerken
 * incelir ve arkadaki pazarcı ışığı gibi sarı şeylerle karışır.
 */
public class GenieDetector implements IGenieControlPoint {

    /** Görüntülerin classpath'teki klasörü */
    private static final String IMAGE_FOLDER = "/genie/";
    /**
     * Piksel başına ortalama fark (0-255) bunu geçmezse düğme bulunmuş sayılır.
     * Ölçülen: aynı durum 0, öbür durum 29.
     */
    private static final double MAX_BUTTON_DIFFERENCE = 10.0;

    private final CaptureGameWindow capture;
    private final Map<GenieState, BufferedImage> images = new EnumMap<>(GenieState.class);
    /** Düğmenin son bulunduğu yer (sol üst köşesi); ilk aramada ve panel taşınınca ekran taranır */
    private Point lastLocation;

    public GenieDetector(CaptureGameWindow capture) {
        this.capture = capture;
    }

    /**
     * Oyun ekranını yakalayıp Genie'nin durumunu döndürür.
     * Bekleme içerdiği için arayüz thread'inde değil, arka planda çağrılmalıdır.
     */
    public GenieState state() throws Exception {
        return state(capture.captureScreen());
    }

    /** Daha önce yakalanmış oyun ekranından Genie'nin durumunu döndürür */
    public GenieState state(BufferedImage screen) {
        // Önce son yere bak: panel taşınmadıysa tarama gerekmez
        if (lastLocation != null) {
            for (GenieState state : searchableStates()) {
                if (matches(screen, image(state), lastLocation.x, lastLocation.y)) {
                    return state;
                }
            }
        }
        for (GenieState state : searchableStates()) {
            Point location = find(screen, image(state));
            if (location != null) {
                lastLocation = location;
                return state;
            }
        }
        return GenieState.UNKNOWN;
    }

    /**
     * Genie çalışıyor mu. Verilen görüntü oyun ekranının tamamı olmalıdır;
     * düğme bulunamazsa ({@link GenieState#UNKNOWN}) çalışmıyor sayılır.
     */
    @Override
    public boolean isGenieActivated(BufferedImage genieAnimationScreenCapture) {
        return state(genieAnimationScreenCapture) == GenieState.ACTIVE;
    }

    /** Ekranda aranabilen durumlar: görüntüsü olanlar (UNKNOWN düğmenin bulunamaması demektir) */
    private static GenieState[] searchableStates() {
        return new GenieState[]{GenieState.ACTIVE, GenieState.INACTIVE};
    }

    /** Düğme görüntüsünü ekranda arar; bulursa sol üst köşesini, bulamazsa null döndürür */
    private static Point find(BufferedImage screen, BufferedImage button) {
        for (int y = 0; y + button.getHeight() <= screen.getHeight(); y++) {
            for (int x = 0; x + button.getWidth() <= screen.getWidth(); x++) {
                if (matches(screen, button, x, y)) {
                    return new Point(x, y);
                }
            }
        }
        return null;
    }

    /**
     * Ekranın (left, top) noktasındaki alan düğme görüntüsüne yeterince benziyor mu.
     * İzin verilen toplam fark aşılır aşılmaz bırakılır; bu yüzden tarama hızlıdır.
     */
    private static boolean matches(BufferedImage screen, BufferedImage button, int left, int top) {
        if (left + button.getWidth() > screen.getWidth() || top + button.getHeight() > screen.getHeight()) {
            return false;
        }
        long allowed = (long) (MAX_BUTTON_DIFFERENCE * button.getWidth() * button.getHeight() * 3);
        long total = 0;
        for (int y = 0; y < button.getHeight(); y++) {
            for (int x = 0; x < button.getWidth(); x++) {
                int a = screen.getRGB(left + x, top + y);
                int b = button.getRGB(x, y);
                total += Math.abs(((a >> 16) & 0xFF) - ((b >> 16) & 0xFF))
                        + Math.abs(((a >> 8) & 0xFF) - ((b >> 8) & 0xFF))
                        + Math.abs((a & 0xFF) - (b & 0xFF));
                if (total > allowed) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Durumun düğme görüntüsünü ilk kullanımda yükler */
    private BufferedImage image(GenieState state) {
        return images.computeIfAbsent(state, s -> {
            String path = IMAGE_FOLDER + s.name() + ".png";
            try (InputStream in = GenieDetector.class.getResourceAsStream(path)) {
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
