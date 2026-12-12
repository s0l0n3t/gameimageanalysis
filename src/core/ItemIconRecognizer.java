package core;

import Exception.GameException;
import model.ErrorType;
import model.InventoryObject;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;

/**
 * Slottaki eşyayı ikonundan tanır (şablon eşleştirme).
 * <p>
 * Her eşya tipi ({@link InventoryObject.STATUS}) için {@code resources/items/<ENUM_ADI>.png}
 * adında bir ikon beklenir. İkon, oyundan kesilmiş herhangi bir boyutta olabilir (slottan büyük olmamak şartıyla).
 * Yeni bir eşya eklemek için enum'a değeri ekleyip aynı isimle ikonu koymak yeterlidir.
 * <p>
 * Oyun ikonları her slota tam aynı noktada çizmez (örneğin 3. sütunda 1 piksel sağa kayar) ve ikonlar
 * slotun farklı noktalarından kesilmiş olabilir. Bu yüzden ikon, slotun içinde küçük bir aralıkta
 * kaydırılarak karşılaştırılır ve en iyi hiza alınır. Oyundaki görseller değişmediği için doğru hizada
 * fark neredeyse sıfırdır; farklı eşyalarda ise çok büyüktür.
 */
public class ItemIconRecognizer {

    /** İkonların classpath'teki klasörü */
    private static final String ICON_FOLDER = "/items/";
    /** İkon, slot kenarlarından bu kadar dışarı taşacak şekilde de denenir (çizim kaymaları için) */
    private static final int SEARCH_MARGIN = 2;
    /** En iyi hizadaki piksel başına ortalama fark (0-255) bunu geçmezse eşya tanınmış sayılır */
    private static final double MAX_ICON_DIFFERENCE = 12.0;
    /** İkonun bu değerden saydam pikselleri karşılaştırmaya katılmaz */
    private static final int MIN_ALPHA = 128;
    /**
     * Slot üzerinde, eşyaya göre değişen yazıların bulunduğu ve karşılaştırmada atlanan alanlar
     * (sol altta adet, sol üstte "+4" gibi yükseltme seviyesi). Koordinatlar slota göredir.
     */
    private static final Rectangle[] IGNORED_AREAS = {
            new Rectangle(0, 33, 28, 10),
            new Rectangle(0, 0, 22, 12)
    };

    private final Map<InventoryObject.STATUS, BufferedImage> icons = loadIcons();

    /**
     * @return en çok benzeyen eşya; hiçbiri yeterince benzemiyorsa {@link InventoryObject.STATUS#ITEM}
     */
    public InventoryObject.STATUS recognize(BufferedImage slotImage) {
        InventoryObject.STATUS best = InventoryObject.STATUS.ITEM;
        double bestDifference = MAX_ICON_DIFFERENCE;
        for (Map.Entry<InventoryObject.STATUS, BufferedImage> entry : icons.entrySet()) {
            double difference = bestAlignmentDifference(slotImage, entry.getValue());
            if (difference <= bestDifference) {
                bestDifference = difference;
                best = entry.getKey();
            }
        }
        return best;
    }

    /** İkonu slotun içinde kaydırarak en iyi hizadaki farkı bulur */
    private static double bestAlignmentDifference(BufferedImage slot, BufferedImage icon) {
        double best = Double.MAX_VALUE;
        for (int offsetY = -SEARCH_MARGIN; offsetY <= slot.getHeight() - icon.getHeight() + SEARCH_MARGIN; offsetY++) {
            for (int offsetX = -SEARCH_MARGIN; offsetX <= slot.getWidth() - icon.getWidth() + SEARCH_MARGIN; offsetX++) {
                best = Math.min(best, difference(slot, icon, offsetX, offsetY));
            }
        }
        return best;
    }

    /** İkon slotun (offsetX, offsetY) noktasına konduğunda, kanal başına ortalama renk farkı */
    private static double difference(BufferedImage slot, BufferedImage icon, int offsetX, int offsetY) {
        long total = 0;
        int samples = 0;
        for (int y = 0; y < icon.getHeight(); y++) {
            int slotY = offsetY + y;
            if (slotY < 0 || slotY >= slot.getHeight()) {
                continue;
            }
            for (int x = 0; x < icon.getWidth(); x++) {
                int slotX = offsetX + x;
                if (slotX < 0 || slotX >= slot.getWidth() || isIgnored(slotX, slotY)) {
                    continue;
                }
                int b = icon.getRGB(x, y);
                if ((b >>> 24) < MIN_ALPHA) {
                    continue;
                }
                int a = slot.getRGB(slotX, slotY);
                total += Math.abs(((a >> 16) & 0xFF) - ((b >> 16) & 0xFF))
                        + Math.abs(((a >> 8) & 0xFF) - ((b >> 8) & 0xFF))
                        + Math.abs((a & 0xFF) - (b & 0xFF));
                samples += 3;
            }
        }
        return samples == 0 ? Double.MAX_VALUE : (double) total / samples;
    }

    private static boolean isIgnored(int x, int y) {
        for (Rectangle area : IGNORED_AREAS) {
            if (area.contains(x, y)) {
                return true;
            }
        }
        return false;
    }

    /** resources/items altında ikonu olan her eşya tipini yükler; ikonu olmayanlar atlanır */
    private static Map<InventoryObject.STATUS, BufferedImage> loadIcons() {
        Map<InventoryObject.STATUS, BufferedImage> icons = new EnumMap<>(InventoryObject.STATUS.class);
        for (InventoryObject.STATUS status : InventoryObject.STATUS.values()) {
            if (status == InventoryObject.STATUS.BLANK || status == InventoryObject.STATUS.ITEM) {
                continue;
            }
            String path = ICON_FOLDER + status.name() + ".png";
            try (InputStream in = ItemIconRecognizer.class.getResourceAsStream(path)) {
                if (in == null) {
                    continue; // bu eşyanın ikonu henüz eklenmemiş
                }
                icons.put(status, ImageIO.read(in));
            } catch (IOException e) {
                throw new GameException(ErrorType.RESOURCE_UNREADABLE, path + " could not be read", e);
            }
        }
        return icons;
    }
}
