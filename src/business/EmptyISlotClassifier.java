package business;

import model.InventoryObject;

import java.awt.image.BufferedImage;

/**
 * Slotun boş mu dolu mu olduğunu parlaklığa bakarak ayırır.
 * <p>
 * Boş slotlar neredeyse siyahtır (en parlak pikseli ~28). Dolu slotlarda ise eşya ikonu ve
 * etrafındaki açık renkli çerçeve bulunur; parlak piksel oranı en az ~%28'dir.
 * Bu yüzden belli bir eşiğin üstündeki piksellerin oranı sınıflandırma için yeterlidir.
 */
public class EmptyISlotClassifier implements ISlotClassifier {

    /** Slot kenarından içeri doğru atlanan piksel (ayırıcı çizgiye denk gelmemek için) */
    private static final int INSET = 1;
    /** Bu parlaklığın (0-255) üstündeki pikseller "parlak" sayılır */
    private static final int BRIGHTNESS_THRESHOLD = 60;
    /** Parlak piksel oranı bunu geçerse slot doludur */
    private static final double MIN_BRIGHT_RATIO = 0.02;

    @Override
    public InventoryObject classify(BufferedImage slotImage) {
        InventoryObject.STATUS status = brightRatio(slotImage) > MIN_BRIGHT_RATIO
                ? InventoryObject.STATUS.ITEM
                : InventoryObject.STATUS.BLANK;
        // Eşya tanıma henüz yok: ad ve adet bilinmiyor
        return new InventoryObject("", 0, status);
    }

    private static double brightRatio(BufferedImage image) {
        int bright = 0;
        int total = 0;
        for (int y = INSET; y < image.getHeight() - INSET; y++) {
            for (int x = INSET; x < image.getWidth() - INSET; x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                int luminance = (r * 299 + g * 587 + b * 114) / 1000;
                if (luminance > BRIGHTNESS_THRESHOLD) {
                    bright++;
                }
                total++;
            }
        }
        return total == 0 ? 0 : (double) bright / total;
    }
}
