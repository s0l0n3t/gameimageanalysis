package view.theme;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;

/**
 * Uygulamanın tüm görünüm ayarları: renkler, yazı tipleri ve boşluklar.
 * Temayı değiştirmek için yalnızca bu sınıftaki sabitleri düzenlemek yeterlidir.
 */
public final class Theme {

    private Theme() {
    }

    // ------------------------------------------------------------------
    // Renkler — zemin ve yüzeyler
    // ------------------------------------------------------------------
    /** Pencerenin genel zemin rengi */
    public static final Color WINDOW_BG = Color.decode("#CBCDCB");
    /** Üst bar (başlık çubuğu) zemin rengi */
    public static final Color HEADER_BG = Color.decode("#DCE5E1");
    /** Kart / panel yüzeyi */
    public static final Color SURFACE_BG = new Color(0xFAFAFA);
    /** Ayırıcı çizgiler ve kart kenarlıkları */
    public static final Color BORDER = Color.decode("#B6B9B6");

    // ------------------------------------------------------------------
    // Renkler — yazı
    // ------------------------------------------------------------------
    /** Başlıklar ve ana metin */
    public static final Color TEXT_PRIMARY = new Color(0x1F1F1F);
    /** Açıklama, sürüm bilgisi gibi ikincil metin */
    public static final Color TEXT_SECONDARY = new Color(0x6B6B6B);
    /** Bağlantılar ("Details" gibi) */
    public static final Color LINK = new Color(0x1F5FBF);

    // ------------------------------------------------------------------
    // Renkler — Foreground yazı rengi, Background arkaplan rengi
    // ------------------------------------------------------------------
    public static final Color SUCCESS_BG = new Color(0xD3EBDD);
    public static final Color SUCCESS_FG = new Color(0x2D7A4B);
    public static final Color SUCCESS_DOT = new Color(0x1E9E4A);

    public static final Color WARNING_BG = new Color(0xF5E3C4);
    public static final Color WARNING_FG = new Color(0xC27C0E);
    public static final Color WARNING_DOT = new Color(0xE69A12);

    public static final Color FAILED_BG = new Color(0xF6AC9D);
    public static final Color FAILED_FG = new Color(0xEA300B);
    public static final Color FAILED_DOT = new Color(0xEA300B);

    public static final Color NEUTRAL_BG = new Color(0xE4E4E4);
    public static final Color NEUTRAL_FG = new Color(0x4A4A4A);

    /** Birincil buton ("Change", "Upload" gibi) */
    public static final Color ACCENT = new Color(0x1D5BD8);
    public static final Color ACCENT_FG = Color.WHITE;

    // ------------------------------------------------------------------
    // Yazı tipleri
    // ------------------------------------------------------------------
    // Yazı tipi dosyaları uygulamanın içinde (resources/fonts) gelir; bilgisayarda kurulu olması gerekmez.
    // Lisans: resources/fonts/Inter-OFL.txt. Yazı tipini değiştirmek için dosyaları değiştirmek yeterlidir.
    /** Yazı tipi dosyalarının classpath'teki klasörü */
    private static final String FONT_FOLDER = "/fonts/";
    /** Normal kalınlık (şu an kullanılmıyor; ince yazı gerektiğinde buradan türetilir) */
    public static final Font FONT_FACE_REGULAR = loadFont("Inter-Regular.ttf");
    /** Biraz kalın: gövde yazıları */
    public static final Font FONT_FACE_MEDIUM = loadFont("Inter-Medium.ttf");
    /** Kalın: başlıklar ve rozetler */
    public static final Font FONT_FACE_BOLD = loadFont("Inter-Bold.ttf");

    public static final Font FONT_BODY = FONT_FACE_MEDIUM.deriveFont(13f);
    public static final Font FONT_SMALL = FONT_FACE_MEDIUM.deriveFont(12f);
    public static final Font FONT_APP_TITLE = FONT_FACE_BOLD.deriveFont(18f);
    public static final Font FONT_SECTION_TITLE = FONT_FACE_BOLD.deriveFont(15f);
    public static final Font FONT_BADGE = FONT_FACE_BOLD.deriveFont(12f);

    // ------------------------------------------------------------------
    // Ölçüler
    // ------------------------------------------------------------------
    /** Rozet iç boşluğu: üst, sol, alt, sağ */
    public static final Insets BADGE_PADDING = new Insets(2, 8, 2, 8);
    /** Durum noktasının (●) çapı */
    public static final int DOT_SIZE = 8;
    /** Durum noktası ile yazı arasındaki boşluk */
    public static final int DOT_GAP = 5;
    /** Kart köşe yuvarlaklığı (çap) */
    public static final int CARD_ARC = 14;
    /** Kart gölgesinin dışa taşma genişliği (0 = gölge yok, yalnızca çerçeve çizgisi) */
    public static final int CARD_SHADOW_SIZE = 0;
    /** Kart ve kart içindeki liste çerçevesinin rengi */
    public static final Color CARD_LINE = BORDER;
    /** Kart içindeki liste çerçevesinin köşe yuvarlaklığı (çap) */
    public static final int LIST_ARC = 10;

    // ------------------------------------------------------------------
    // Kurulum
    // ------------------------------------------------------------------

    /** Uygulama açılırken, herhangi bir pencere oluşturulmadan önce çağrılır. */
    public static void install() {
        FlatLightLaf.setup();

        UIManager.put("defaultFont", FONT_BODY);
        UIManager.put("Panel.background", WINDOW_BG);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Component.accentColor", ACCENT);
        UIManager.put("TitlePane.background", HEADER_BG);
    }

    /**
     * Uygulamanın içindeki yazı tipi dosyasını yükler (1 punto; boyut deriveFont ile verilir).
     * Ayrıca sisteme tanıtılır ki ileride adıyla da kullanılabilsin.
     */
    private static Font loadFont(String fileName) {
        String path = FONT_FOLDER + fileName;
        try (InputStream in = Theme.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException(path + " bulunamadı");
            }
            Font font = Font.createFont(Font.TRUETYPE_FONT, in);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font;
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException(path + " okunamadı", e);
        }
    }

    // ------------------------------------------------------------------
    // Bileşen stilleri — formlarda tekrar tekrar kullanılır
    // ------------------------------------------------------------------

    /** Pencerenin en üstündeki bar: açık zemin ve alt ayırıcı çizgi */
    public static void styleHeader(JPanel panel) {
        panel.setBackground(HEADER_BG);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
    }

    /** Uygulama adı */
    public static void styleAppTitle(JLabel label) {
        label.setFont(FONT_APP_TITLE);
        label.setForeground(TEXT_PRIMARY);
    }

    /** Sürüm, açıklama gibi soluk metin */
    public static void styleSecondary(JLabel label) {
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_SECONDARY);
    }

    /** Köşeleri tamamen yuvarlak durum rozeti ("ready", "module power on" gibi) */
    public static void styleBadge(JLabel label, Color background, Color foreground) {
        label.setFont(FONT_BADGE);
        // Saydam bırakılır: FlatLaf yuvarlak zemini yine çizer ama köşelere üst panelin rengini basmaz
        // (saydam kartların içinde köşelerde gri kare görünmez)
        label.setOpaque(false);
        label.setBackground(background);
        label.setForeground(foreground);
        label.putClientProperty("FlatLaf.style", "arc: 999; border: "
                + BADGE_PADDING.top + "," + BADGE_PADDING.left + ","
                + BADGE_PADDING.bottom + "," + BADGE_PADDING.right);
    }

    /** Köşeleri yuvarlak, hafif gölgeli kart (içerik paneli) */
    public static void styleCard(JPanel panel) {
        panel.setOpaque(false); // zemini RoundedShadowBorder yuvarlak olarak çizer
        panel.setBackground(SURFACE_BG);
        panel.setBorder(new RoundedShadowBorder(CARD_ARC, CARD_SHADOW_SIZE, CARD_LINE, CARD_LINE));
    }

    /**
     * Kart içinde kullanılan liste: küçük, soluk yazı (kartın "Coin" gibi anahtar yazılarıyla aynı renk)
     * ve hafif gölgeli, gri, yuvarlak çerçeve.
     */
    public static void styleCardList(JList<?> list, JScrollPane scrollPane) {
        list.setOpaque(false);
        list.setFont(FONT_SMALL);
        list.setForeground(TEXT_SECONDARY);
        ((JComponent) list.getCellRenderer()).setOpaque(false);
        scrollPane.setOpaque(false); // zemini RoundedShadowBorder yuvarlak olarak çizer
        scrollPane.setBackground(SURFACE_BG);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(new RoundedShadowBorder(LIST_ARC, CARD_SHADOW_SIZE, CARD_LINE, CARD_LINE));
    }

    /** Label'ın yazısının soluna renkli, yuvarlak bir durum noktası (●) ekler */
    public static void addStatusDot(JLabel label, Color color) {
        label.setIcon(dotIcon(color, DOT_SIZE));
        label.setIconTextGap(DOT_GAP);
    }

    /** Verilen renkte ve çapta dolu daire çizen ikon */
    public static Icon dotIcon(Color color, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(x, y, size, size);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
}
