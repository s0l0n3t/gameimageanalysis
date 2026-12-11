package core;

import model.GameRegion;

import java.awt.image.BufferedImage;
import java.util.Map;

/**
 * Sol üstteki karakter panelinde yazan "Lv66 MALZEMECI" başlığından karakter nickini okur.
 * <p>
 * Yöntem: başlık alanı oyundan yakalanır, her pikselin parlaklığı 0-6 arası bir seviyeye indirilir.
 * Soldan sağa ilk dolu sütundan başlayarak harf desenleri aynı konuma oturtulur, en az farklı olan seçilir
 * ve desen genişliği kadar ilerlenir (oyunda bazı harfler birbirine değdiği için boş sütunla ayrılamazlar).
 * Geniş boşluk kelime arası sayılır. Seviye ön eki ("Lv66") ilk boşluktan önce kaldığı için atılır.
 * <p>
 * Desenler oyundan alındı; yeni bir harf için {@link #GLYPHS}'e bir satır eklemek yeterlidir.
 * Tanınmayan harfin yerine {@link #UNKNOWN} yazılır.
 */
public class NicknameReader implements IPanelNicknameCapture {

    /** Tanınmayan harfin yerine yazılan karakter */
    public static final char UNKNOWN = '?';

    /** Desenlerin bölgedeki üst satırı: büyük harflerin bir satır üstü (i, j noktaları için) */
    private static final int TEXT_TOP = 1;
    /** Desen yüksekliği: üst satır + 8 satır büyük harf + 2 satır alta sarkan kısım (g, j, p, q, y) */
    private static final int TEXT_HEIGHT = 11;
    /** Bir parlaklık seviyesinin genişliği: seviye = en düşük renk kanalı / 28 (yazının en parlak hali 169 = 6) */
    private static final int LEVEL_STEP = 28;
    /** Bu seviye ve üstündeki piksel yazıya aittir; altı, başlığın arkasından sızan zemin sayılıp yok sayılır */
    private static final int MIN_INK_LEVEL = 2;
    /**
     * Her harfte bu seviyede en az bir piksel (harfin parlak çekirdeği) bulunur.
     * Başlığın sağ kenarındaki gölge bu seviyeye çıkmaz; tanınmayan bir şekil bu yüzden harf sayılmaz.
     */
    private static final int MIN_TEXT_LEVEL = 4;
    /** İki harf arasında en az bu kadar boş sütun varsa araya boşluk konur */
    private static final int MIN_SPACE_WIDTH = 4;
    /** Desen ile görüntü arasında piksel başına izin verilen ortalama seviye farkı */
    private static final double MAX_AVERAGE_DIFFERENCE = 0.5;

    /**
     * Oyunun arayüz yazı tipindeki harfler ve rakamlar (A-Z, a-z, 0-9): her rakam bir pikselin parlaklık seviyesi
     * (0 boş, 6 en parlak). Oyunun sohbet kutusuna yazılan alfabeden alındı; başlık aynı yazı tipini kullanır.
     */
    private static final Map<Character, String[]> GLYPHS = Map.ofEntries(
            Map.entry('A', new String[]{"00000000", "00264000", "00426000", "00604200", "03402500", "05100510", "16666630", "43000160", "60000042", "00000000", "00000000"}),
            Map.entry('B', new String[]{"000000", "666650", "500043", "500040", "666660", "500006", "500005", "500026", "666660", "000000", "000000"}),
            Map.entry('C', new String[]{"00000000", "00366664", "04500005", "25000000", "33000000", "33000000", "25000000", "05500004", "00366664", "00000000", "00000000"}),
            Map.entry('D', new String[]{"0000000", "6666500", "5000260", "5000025", "5000006", "5000006", "5000024", "5000260", "6666500", "0000000", "0000000"}),
            Map.entry('E', new String[]{"000000", "266666", "240000", "240000", "266666", "240000", "240000", "240000", "266666", "000000", "000000"}),
            Map.entry('F', new String[]{"000000", "266663", "240000", "240000", "266660", "240000", "240000", "240000", "240000", "000000", "000000"}),
            Map.entry('G', new String[]{"00000000", "00466662", "05300005", "24000000", "42000000", "42003665", "34000025", "05400025", "00466660", "00000000", "00000000"}),
            Map.entry('H', new String[]{"0000000", "2400024", "2400024", "2400024", "2666664", "2400024", "2400024", "2400024", "2400024", "0000000", "0000000"}),
            Map.entry('I', new String[]{"0000", "2664", "0240", "0240", "0240", "0240", "0240", "0240", "2664", "0000", "0000"}),
            Map.entry('J', new String[]{"0000", "0664", "0024", "0024", "0024", "0024", "0024", "0034", "6660", "0000", "0000"}),
            Map.entry('K', new String[]{"0000000", "5000362", "5003500", "5035000", "5350000", "6460000", "5006000", "5000600", "5000062", "0000000", "0000000"}),
            Map.entry('L', new String[]{"000000", "240000", "240000", "240000", "240000", "240000", "240000", "240000", "266664", "000000", "000000"}),
            Map.entry('M', new String[]{"00000000", "26200064", "25500354", "24420524", "24242324", "24055024", "24024024", "24000024", "24000024", "00000000", "00000000"}),
            Map.entry('N', new String[]{"0000000", "2630024", "2460024", "2434024", "2406024", "2403424", "2400634", "2400264", "2400054", "0000000", "0000000"}),
            Map.entry('O', new String[]{"00000000", "00566620", "06300062", "34000025", "42000006", "42000006", "34000025", "06300062", "00566620", "00000000", "00000000"}),
            Map.entry('P', new String[]{"000000", "666620", "500060", "500042", "500060", "666600", "500000", "500000", "500000", "000000", "000000"}),
            Map.entry('Q', new String[]{"00000000", "00566620", "06300062", "34000025", "42000006", "42000006", "34000025", "06300062", "00666600", "00000500", "00000466"}),
            Map.entry('R', new String[]{"0000000", "6666000", "5000600", "5000600", "5002500", "6664000", "5006000", "5002600", "5000362", "0000000", "0000000"}),
            Map.entry('S', new String[]{"0000000", "0366662", "2500024", "3300000", "0666000", "0000664", "0000006", "4200024", "0666650", "0000000", "0000000"}),
            Map.entry('T', new String[]{"0000000", "6666664", "0024000", "0024000", "0024000", "0024000", "0024000", "0024000", "0024000", "0000000", "0000000"}),
            Map.entry('U', new String[]{"0000000", "2400005", "2400005", "2400005", "2400005", "2400005", "2400024", "0600053", "0266640", "0000000", "0000000"}),
            Map.entry('V', new String[]{"0000000", "6000005", "4300006", "0500033", "0500060", "0340250", "0060420", "0042600", "0026400", "0000000", "0000000"}),
            Map.entry('W', new String[]{"00000000000", "24200350006", "03400460005", "00500532033", "00500424050", "00423205060", "00244005340", "00065003530", "00054002600", "00000000000", "00000000000"}),
            Map.entry('X', new String[]{"0000000", "4400026", "0530060", "0060430", "0026400", "0026500", "0060530", "0520060", "5400026", "0000000", "0000000"}),
            Map.entry('Y', new String[]{"0000000", "6200053", "2500340", "0430600", "0065200", "0024000", "0024000", "0024000", "0024000", "0000000", "0000000"}),
            Map.entry('Z', new String[]{"0000000", "3666666", "0000053", "0000440", "0003400", "0035000", "0250000", "0600000", "4666666", "0000000", "0000000"}),
            Map.entry('a', new String[]{"000000", "000000", "000000", "066660", "000034", "046664", "440024", "420044", "066644", "000000", "000000"}),
            Map.entry('b', new String[]{"040000", "240000", "240000", "246660", "260025", "240006", "240006", "240025", "266660", "000000", "000000"}),
            Map.entry('c', new String[]{"000000", "000000", "000000", "036660", "250022", "420000", "420000", "350022", "036660", "000000", "000000"}),
            Map.entry('d', new String[]{"000004", "000024", "000024", "046664", "250024", "420024", "420024", "340044", "056644", "000000", "000000"}),
            Map.entry('e', new String[]{"000000", "000000", "000000", "036660", "240005", "466666", "420000", "260005", "036664", "000000", "000000"}),
            Map.entry('f', new String[]{"0365", "0500", "2400", "6663", "2400", "2400", "2400", "2400", "2400", "0000", "0000"}),
            Map.entry('g', new String[]{"000000", "000000", "000000", "036664", "250024", "420024", "420024", "340034", "056654", "000043", "066640"}),
            Map.entry('h', new String[]{"040000", "240000", "240000", "246660", "260034", "240005", "240005", "240005", "240005", "000000", "000000"}),
            Map.entry('i', new String[]{"04", "00", "00", "24", "24", "24", "24", "24", "24", "00", "00"}),
            Map.entry('j', new String[]{"034", "000", "000", "464", "024", "024", "024", "024", "024", "033", "660"}),
            Map.entry('k', new String[]{"500000", "500000", "500000", "500360", "503400", "544000", "646000", "502600", "500263", "000000", "000000"}),
            Map.entry('l', new String[]{"04", "24", "24", "24", "24", "24", "24", "24", "24", "00", "00"}),
            Map.entry('m', new String[]{"0000000000", "0000000000", "0000000000", "2466606660", "2600360034", "2400240024", "2400240024", "2400240024", "2400240024", "0000000000", "0000000000"}),
            Map.entry('n', new String[]{"000000", "000000", "000000", "246660", "260034", "240005", "240005", "240005", "240005", "000000", "000000"}),
            Map.entry('o', new String[]{"000000", "000000", "000000", "046660", "350025", "420006", "420006", "350035", "036660", "000000", "000000"}),
            Map.entry('p', new String[]{"000000", "000000", "000000", "246660", "260025", "240006", "240006", "240025", "266660", "040000", "040000"}),
            Map.entry('q', new String[]{"000000", "000000", "000000", "046664", "350024", "420024", "420024", "340034", "056654", "000004", "000004"}),
            Map.entry('r', new String[]{"0000", "0000", "0000", "5464", "6200", "5000", "5000", "5000", "5000", "0000", "0000"}),
            Map.entry('s', new String[]{"00000", "00000", "00000", "06665", "42004", "36400", "00266", "50005", "36663", "00000", "00000"}),
            Map.entry('t', new String[]{"0000", "3300", "3300", "6662", "3300", "3300", "3300", "3400", "0662", "0000", "0000"}),
            Map.entry('u', new String[]{"000000", "000000", "000000", "240024", "240024", "240024", "240024", "250044", "056644", "000000", "000000"}),
            Map.entry('v', new String[]{"000000", "000000", "000000", "520006", "240024", "060050", "034250", "006420", "004600", "000000", "000000"}),
            Map.entry('w', new String[]{"00000000", "00000000", "00000000", "42025005", "33046005", "05053323", "05230532", "04600560", "02500350", "00000000", "00000000"}),
            Map.entry('x', new String[]{"000000", "000000", "000000", "540026", "053060", "006600", "005600", "043060", "540026", "000000", "000000"}),
            Map.entry('y', new String[]{"000000", "000000", "000000", "520006", "250034", "052060", "024240", "006600", "003400", "005000", "035000"}),
            Map.entry('z', new String[]{"000000", "000000", "000000", "566660", "000440", "003500", "035000", "260000", "566662", "000000", "000000"}),
            Map.entry('0', new String[]{"000000", "036650", "060043", "330005", "330005", "330005", "330005", "060043", "036650", "000000", "000000"}),
            Map.entry('1', new String[]{"00000", "00500", "56500", "00500", "00500", "00500", "00500", "00500", "56663", "00000", "00000"}),
            Map.entry('2', new String[]{"000000", "066650", "230043", "000023", "000052", "000430", "005300", "062000", "366666", "000000", "000000"}),
            Map.entry('3', new String[]{"000000", "066660", "030034", "000043", "004630", "000034", "000005", "320034", "066650", "000000", "000000"}),
            Map.entry('4', new String[]{"000000", "000260", "000560", "006060", "050060", "420060", "566666", "000060", "000060", "000000", "000000"}),
            Map.entry('5', new String[]{"000000", "066665", "060000", "060000", "066660", "000034", "000005", "220034", "066650", "000000", "000000"}),
            Map.entry('6', new String[]{"000000", "005662", "053000", "240000", "366660", "330025", "330006", "060025", "026660", "000000", "000000"}),
            Map.entry('7', new String[]{"000000", "366666", "000024", "000050", "000240", "000600", "003400", "006000", "044000", "000000", "000000"}),
            Map.entry('8', new String[]{"000000", "036660", "250034", "240024", "036650", "040033", "420006", "350025", "046660", "000000", "000000"}),
            Map.entry('9', new String[]{"000000", "046640", "340043", "420005", "340005", "056665", "000024", "000060", "056600", "000000", "000000"}));

    private final CaptureGameWindow capture;

    public NicknameReader(CaptureGameWindow capture) {
        this.capture = capture;
    }

    /**
     * Nick tam okundu mu: boş değil ve yalnızca harf ve rakamdan oluşuyor ({@link #UNKNOWN} ya da boşluk yok).
     * Karakterin kayıt klasörü nickten oluştuğu için yalnızca tam okunan nick kullanılır.
     */
    public static boolean isComplete(String nickname) {
        return !nickname.isEmpty() && nickname.chars().allMatch(Character::isLetterOrDigit);
    }

    /**
     * Nicki oyundan yakalayıp okur.
     * Bekleme içerdiği için arayüz thread'inde değil, arka planda çağrılmalıdır.
     */
    public String read() throws Exception {
        return captureNicknameOnWindow(capture.capture(GameRegion.CHARACTER_NICKNAME));
    }

    /**
     * Daha önce yakalanmış başlık alanından nicki okur.
     *
     * @return nick; tanınmayan harflerin yerinde {@link #UNKNOWN}, hiç yazı yoksa boş metin
     */
    @Override
    public String captureNicknameOnWindow(BufferedImage characterPanelImage) {
        int[][] levels = levels(characterPanelImage);
        int width = characterPanelImage.getWidth();

        StringBuilder text = new StringBuilder();
        int lastEnd = -1;
        int x = 0;
        while (x < width) {
            if (!columnHasInk(levels, x)) {
                x++;
                continue;
            }
            boolean space = lastEnd >= 0 && x - lastEnd >= MIN_SPACE_WIDTH;
            Map.Entry<Character, String[]> glyph = matchGlyph(levels, x);
            char character;
            if (glyph == null) {
                int start = x;
                while (x < width && columnHasInk(levels, x)) {
                    x++; // tanınmayan kısmı boş sütuna kadar atla
                }
                if (!hasTextCore(levels, start, x)) {
                    continue; // parlak çekirdeği yok: başlığın kenar gölgesi, harf değil
                }
                character = UNKNOWN;
            } else {
                character = glyph.getKey();
                x += glyph.getValue()[0].length();
            }
            if (space) {
                text.append(' ');
            }
            text.append(character);
            lastEnd = x;
        }


        int space = text.indexOf(" ");
        return space < 0 ? text.toString() : text.substring(space + 1);
    }

    private static int[][] levels(BufferedImage image) {
        int[][] levels = new int[TEXT_HEIGHT][image.getWidth()];
        for (int row = 0; row < TEXT_HEIGHT; row++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int rgb = image.getRGB(x, TEXT_TOP + row);
                int lowest = Math.min((rgb >> 16) & 0xFF, Math.min((rgb >> 8) & 0xFF, rgb & 0xFF));
                int level = lowest / LEVEL_STEP;
                levels[row][x] = level >= MIN_INK_LEVEL ? level : 0;
            }
        }
        return levels;
    }

    private static boolean columnHasInk(int[][] levels, int x) {
        for (int[] row : levels) {
            if (row[x] >= MIN_INK_LEVEL) {
                return true;
            }
        }
        return false;
    }

    /** [startX, endX) sütunlarında harfin parlak çekirdeği kadar parlak piksel var mı */
    private static boolean hasTextCore(int[][] levels, int startX, int endX) {
        for (int[] row : levels) {
            for (int x = startX; x < endX; x++) {
                if (row[x] >= MIN_TEXT_LEVEL) {
                    return true;
                }
            }
        }
        return false;
    }

    /** x sütunundan başlayan harfe en yakın deseni döndürür; yeterince yakın desen yoksa null */
    private static Map.Entry<Character, String[]> matchGlyph(int[][] levels, int startX) {
        Map.Entry<Character, String[]> best = null;
        double bestDifference = MAX_AVERAGE_DIFFERENCE;
        for (Map.Entry<Character, String[]> entry : GLYPHS.entrySet()) {
            String[] pattern = entry.getValue();
            int glyphWidth = pattern[0].length();
            if (startX + glyphWidth > levels[0].length) {
                continue;
            }
            int difference = 0;
            for (int row = 0; row < TEXT_HEIGHT; row++) {
                for (int col = 0; col < glyphWidth; col++) {
                    difference += Math.abs(levels[row][startX + col] - (pattern[row].charAt(col) - '0'));
                }
            }
            double average = (double) difference / (TEXT_HEIGHT * glyphWidth);
            // eşitlikte geniş desen seçilir: dar bir desen geniş bir harfin başına da oturabilir
            if (average < bestDifference || (average == bestDifference && best != null
                    && glyphWidth > best.getValue()[0].length())) {
                bestDifference = average;
                best = entry;
            }
        }
        return best;
    }
}
