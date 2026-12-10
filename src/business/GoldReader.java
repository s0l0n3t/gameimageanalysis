package business;

import model.GameRegion;

import java.awt.image.BufferedImage;
import java.util.Map;

/**
 * Envanterde sarı rakamlarla gösterilen parayı (ör. "29,302,199") okur.
 * <p>
 * Yöntem: para alanı oyundan yakalanır, sarı pikseller işaretlenir, işaretli sütunlar boş sütunlarla
 * karakterlere ayrılır. Taban çizgisinin altına sarkan dar karakterler binlik ayırıcı (virgül) sayılıp atlanır;
 * diğerleri aynı genişlikteki rakam desenleriyle karşılaştırılır ve en yakını seçilir.
 * Oyunun arayüz yazı tipi sabittir (ağırlık satırı da aynı yazı tipini kullanır), bu yüzden desenler değişmez.
 */
public class GoldReader {

    /** Para okunamadığında döner */
    public static final long UNREADABLE = -1;

    /** Bir pikselin sarı sayılması için gereken en düşük sarılık: min(kırmızı, yeşil) - mavi */
    private static final int MIN_YELLOW = 60;
    /** Rakamların para alanındaki üst satırı */
    private static final int TEXT_TOP = 2;
    /** Rakam yüksekliği */
    private static final int TEXT_HEIGHT = 7;
    /** Virgülün başladığı satır (rakamın üst satırına göre); daha yukarıda pikseli olan karakter virgül değildir */
    private static final int SEPARATOR_TOP = 5;
    /** Virgülün en büyük genişliği */
    private static final int SEPARATOR_MAX_WIDTH = 2;
    /** Kenar yumuşatma farklarına tolerans: en çok bu kadar piksel farklı olabilir */
    private static final int MAX_PIXEL_DIFFERENCE = 3;

    /** Arayüz yazı tipinin rakamları (# dolu, . boş); oyundan alındı */
    private static final Map<Integer, String[]> DIGITS = Map.of(
            0, new String[]{".####.", ".#..##", ".#...#", "##...#", ".#...#", ".#..##", ".####."},
            1, new String[]{"..#.", "###.", "..#.", "..#.", "..#.", "..#.", "####"},
            2, new String[]{".####.", "#...##", "....##", "....#.", "..##..", ".#....", "######"},
            3, new String[]{".####.", "....##", "....#.", "..###.", "....##", "#...##", ".####."},
            4, new String[]{"...##.", "..###.", ".##.#.", "##..#.", "######", "....#.", "....#."},
            5, new String[]{".#####", ".#....", ".####.", "....##", ".....#", "#...##", ".####."},
            6, new String[]{"..###.", ".##...", ".#....", "#####.", "##...#", ".#...#", "..###."},
            7, new String[]{"#####", "....#", "...#.", "...#.", "..#..", "..#..", ".#..."},
            8, new String[]{".####.", ".#..##", ".#..##", ".####.", "##...#", "##...#", ".####."},
            9, new String[]{".####.", "##..##", "##...#", ".#####", ".....#", "....#.", ".###.."});

    private final CaptureGameWindow capture;

    public GoldReader(CaptureGameWindow capture) {
        this.capture = capture;
    }

    /**
     * Parayı oyundan yakalayıp okur. Envanter açık olmalıdır.
     * Bekleme içerdiği için arayüz thread'inde değil, arka planda çağrılmalıdır.
     */
    public long read() throws Exception {
        return read(capture.capture(GameRegion.INVENTORY_GOLD));
    }

    /**
     * Daha önce yakalanmış para alanından parayı okur.
     *
     * @return para; tanınmayan karakter varsa veya hiç rakam yoksa {@link #UNREADABLE}
     */
    public long read(BufferedImage goldImage) {
        boolean[][] yellow = yellowPixels(goldImage);
        int width = goldImage.getWidth();

        long value = 0;
        int digitCount = 0;
        int x = 0;
        while (x < width) {
            if (!columnHasPixel(yellow, x)) {
                x++;
                continue;
            }
            int start = x;
            while (x < width && columnHasPixel(yellow, x)) {
                x++;
            }
            if (isSeparator(yellow, start, x)) {
                continue;
            }
            int digit = matchDigit(yellow, start, x);
            if (digit < 0) {
                return UNREADABLE;
            }
            value = value * 10 + digit;
            digitCount++;
        }
        return digitCount == 0 ? UNREADABLE : value;
    }

    private static boolean[][] yellowPixels(BufferedImage image) {
        boolean[][] yellow = new boolean[image.getHeight()][image.getWidth()];
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                yellow[y][x] = Math.min(r, g) - b >= MIN_YELLOW;
            }
        }
        return yellow;
    }

    private static boolean columnHasPixel(boolean[][] pixels, int x) {
        for (boolean[] row : pixels) {
            if (row[x]) {
                return true;
            }
        }
        return false;
    }

    /** Dar ve yalnızca taban çizgisine yakın satırlarda pikseli olan karakter virgüldür */
    private static boolean isSeparator(boolean[][] pixels, int startX, int endX) {
        if (endX - startX > SEPARATOR_MAX_WIDTH) {
            return false;
        }
        for (int y = 0; y < TEXT_TOP + SEPARATOR_TOP; y++) {
            for (int x = startX; x < endX; x++) {
                if (pixels[y][x]) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Aynı genişlikteki desenlerden en yakınını döndürür; yeterince yakın desen yoksa -1 */
    private static int matchDigit(boolean[][] pixels, int startX, int endX) {
        int best = -1;
        int bestDifference = MAX_PIXEL_DIFFERENCE + 1;
        for (Map.Entry<Integer, String[]> entry : DIGITS.entrySet()) {
            String[] pattern = entry.getValue();
            if (pattern[0].length() != endX - startX) {
                continue;
            }
            int difference = 0;
            for (int row = 0; row < TEXT_HEIGHT; row++) {
                for (int col = 0; col < pattern[row].length(); col++) {
                    boolean expected = pattern[row].charAt(col) == '#';
                    if (pixels[TEXT_TOP + row][startX + col] != expected) {
                        difference++;
                    }
                }
            }
            if (difference < bestDifference) {
                bestDifference = difference;
                best = entry.getKey();
            }
        }
        return best;
    }
}
