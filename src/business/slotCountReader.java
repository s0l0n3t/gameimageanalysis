package business;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Slotun sol altındaki adet yazısını okur.
 * <p>
 * Oyun adetleri sabit bir piksel fontuyla, beyaz ya da kırmızı ve siyah gölgeli olarak çizer.
 * Her rakam 7 piksel yüksekliğinde ve en fazla 5 piksel genişliğindedir; rakamlar arasında
 * en az bir boş sütun vardır. Bu yüzden yazı sütun sütun rakamlara ayrılır ve her rakam,
 * aşağıdaki desenlerden en yakın olanıyla eşleştirilir (OCR kütüphanesine gerek yoktur).
 * <p>
 * Yeni bir rakam deseni eklemek için {@link #DIGITS} tablosuna bir satır eklemek yeterlidir.
 */
public class slotCountReader {

    /** Slotta adet yazısı yoksa (yığılmayan eşya) dönen değer */
    public static final int NO_COUNT = 1;
    /** Yazı var ama okunamadıysa (deseni tanımlı olmayan rakam) dönen değer */
    public static final int UNREADABLE = -1;

    /** Yazının slot içindeki ilk satırı */
    private static final int TEXT_TOP = 35;
    /** Rakam yüksekliği */
    private static final int TEXT_HEIGHT = 7;
    /** Yazının aranacağı yatay aralık (slotun solundan itibaren) */
    private static final int TEXT_START_X = 1;
    private static final int TEXT_END_X = 28;
    /** Adet her zaman sol kenardan başlar; ilk rakam bundan sağda başlıyorsa bulunan şey ikon çizimidir */
    private static final int FIRST_DIGIT_MAX_X = 5;
    /** Bir rakamın en fazla genişliği */
    private static final int DIGIT_WIDTH = 5;
    /** Rakam bittikten sonra bu kadar boş sütun gelirse yazı bitmiştir */
    private static final int MAX_GAP = 2;
    /** Desene en fazla bu kadar farklı piksel olan rakam kabul edilir */
    private static final int MAX_PIXEL_DIFFERENCE = 3;
    /** Beyaz yazı: üç kanal da bundan parlak */
    private static final int WHITE_MIN = 180;
    /** Kırmızı yazı: kırmızı kanal WHITE_MIN'den parlak, yeşil ve mavi bundan koyu */
    private static final int RED_OTHER_MAX = 80;

    /**
     * Rakam desenleri ('#' yazı pikseli). Her desen 7 satırdır ve ilk dolu sütundan başlar.
     * Desenler oyundan alınan ekran görüntülerinden çıkarılmıştır.
     */
    private static final Map<Integer, String[]> DIGITS = new LinkedHashMap<>();

    static {
        DIGITS.put(0, new String[]{".###.", ".#..#", "##..#", "##..#", "##..#", ".#..#", ".###."});
        DIGITS.put(1, new String[]{"..#..", "###..", "..#..", "..#..", "..#..", "..#..", ".####"});
        DIGITS.put(2, new String[]{"###..", "..##.", "...#.", "..#..", ".##..", "##...", "#####"});
        DIGITS.put(3, new String[]{"####.", "...##", "...##", ".###.", "....#", "....#", "####."});
        DIGITS.put(4, new String[]{"...#.", "..##.", ".#.#.", "...#.", "#####", "...#.", "...#."});
        DIGITS.put(5, new String[]{".####", ".#...", ".###.", "....#", "....#", "....#", "####."});
        DIGITS.put(6, new String[]{"..###", ".#...", ".####", "##..#", "##..#", ".#..#", ".###."});
        DIGITS.put(7, new String[]{"#####", "...##", "...#.", "..##.", "..#..", "..#..", ".##.."});
        DIGITS.put(8, new String[]{".###.", "##..#", ".#..#", ".###.", "##..#", "##..#", ".###."});
        DIGITS.put(9, new String[]{".###.", "##..#", "#...#", "##..#", ".####", "...#.", "####."});
    }

    /**
     * @return adet; yazı yoksa {@link #NO_COUNT}, okunamazsa {@link #UNREADABLE}
     */
    public int read(BufferedImage slotImage) {
        List<boolean[][]> glyphs = splitGlyphs(slotImage);
        if (glyphs.isEmpty()) {
            return NO_COUNT;
        }
        int count = 0;
        for (boolean[][] glyph : glyphs) {
            int digit = recognize(glyph);
            if (digit < 0) {
                return UNREADABLE;
            }
            count = count * 10 + digit;
        }
        return count;
    }

    /** Yazı alanını boş sütunlardan bölerek rakamlara ayırır */
    private static List<boolean[][]> splitGlyphs(BufferedImage image) {
        List<boolean[][]> glyphs = new ArrayList<>();
        int x = TEXT_START_X;
        int gap = 0;
        while (x < TEXT_END_X) {
            if (!columnHasText(image, x)) {
                x++;
                gap++;
                // İlk rakamdan sonra uzun boşluk: yazı bitti (sağdaki ikon çizimine geçilmesin)
                if (!glyphs.isEmpty() && gap > MAX_GAP) {
                    break;
                }
                continue;
            }
            if (glyphs.isEmpty() && x > FIRST_DIGIT_MAX_X) {
                break; // sol kenarda yazı yok: adet gösterilmeyen eşya
            }
            int start = x;
            while (x < TEXT_END_X && columnHasText(image, x)) {
                x++;
            }
            // Bitişik yazılmış rakamlar (ör. "29") arada boş sütun bırakmaz: rakam genişliğinde bölünür
            for (int glyphStart = start; glyphStart < x; glyphStart += DIGIT_WIDTH) {
                glyphs.add(readGlyph(image, glyphStart, Math.min(DIGIT_WIDTH, x - glyphStart)));
            }
            gap = 0;
        }
        return glyphs;
    }

    private static boolean[][] readGlyph(BufferedImage image, int startX, int width) {
        boolean[][] glyph = new boolean[TEXT_HEIGHT][width];
        for (int y = 0; y < TEXT_HEIGHT; y++) {
            for (int x = 0; x < width; x++) {
                glyph[y][x] = isTextPixel(image.getRGB(startX + x, TEXT_TOP + y));
            }
        }
        return glyph;
    }

    /** En yakın deseni bulur; yeterince yakın desen yoksa -1 döner */
    private static int recognize(boolean[][] glyph) {
        if (glyph[0].length > DIGIT_WIDTH) {
            return -1; // iki rakam birleşmiş ya da yazı değil
        }
        int bestDigit = -1;
        int bestDifference = Integer.MAX_VALUE;
        // Rakam, desenden dar okunduysa (ör. kırmızı "1"in soluk sol pikseli eşikte kaybolur)
        // desen içinde kaydırılarak da denenir
        for (Map.Entry<Integer, String[]> entry : DIGITS.entrySet()) {
            for (int offset = 0; offset <= DIGIT_WIDTH - glyph[0].length; offset++) {
                int difference = difference(glyph, entry.getValue(), offset);
                if (difference < bestDifference) {
                    bestDifference = difference;
                    bestDigit = entry.getKey();
                }
            }
        }
        return bestDifference <= MAX_PIXEL_DIFFERENCE ? bestDigit : -1;
    }

    /** Rakam, desenin {@code offset}. sütunundan başlayacak şekilde karşılaştırılır */
    private static int difference(boolean[][] glyph, String[] pattern, int offset) {
        int difference = 0;
        for (int y = 0; y < TEXT_HEIGHT; y++) {
            for (int x = 0; x < DIGIT_WIDTH; x++) {
                int glyphX = x - offset;
                boolean actual = glyphX >= 0 && glyphX < glyph[y].length && glyph[y][glyphX];
                boolean expected = pattern[y].charAt(x) == '#';
                if (actual != expected) {
                    difference++;
                }
            }
        }
        return difference;
    }

    private static boolean columnHasText(BufferedImage image, int x) {
        for (int y = TEXT_TOP; y < TEXT_TOP + TEXT_HEIGHT; y++) {
            if (isTextPixel(image.getRGB(x, y))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isTextPixel(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        boolean white = r > WHITE_MIN && g > WHITE_MIN && b > WHITE_MIN;
        boolean red = r > WHITE_MIN && g < RED_OTHER_MAX && b < RED_OTHER_MAX;
        return white || red;
    }
}
