package view.theme;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.ui.FlatNativeWindowsLibrary;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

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
    /** Kartın ikincil butonu (Reload): beyaz, gri yazılı, altında hafif gölge */
    public static final Color SECONDARY_BG = Color.WHITE;
    public static final Color SECONDARY_FG = new Color(0x75757A);
    public static final Color SECONDARY_SHADOW = new Color(0, 0, 0, 28);
    /** Koyu buton (karttaki Start, pencerelerdeki Open / Proceed): griye dönük siyah */
    public static final Color DARK_BG = new Color(0x2E2E2E);
    public static final Color DARK_FG = SURFACE_BG;

    // ------------------------------------------------------------------
    // Yazı tipleri
    // ------------------------------------------------------------------
    // Yazı tipi dosyaları uygulamanın içinde (resources/fonts) gelir; bilgisayarda kurulu olması gerekmez.
    // Lisans: resources/fonts/Inter-OFL.txt. Yazı tipini değiştirmek için dosyaları değiştirmek yeterlidir.
    /** Yazı tipi dosyalarının classpath'teki klasörü */
    private static final String FONT_FOLDER = "/fonts/";
    /** Uygulamanın simgesi (pencere ve görev çubuğu); kare görüntü */
    private static final String APP_ICON_FILE = "/app/icon.png";
    /** Uygulamanın renksiz simgesi: gizli simgelerdeyken kontrol çalışmıyorsa görünür */
    private static final String INACTIVE_ICON_FILE = "/app/GIA_deactive_icon.png";
    /** Hakkında penceresindeki görsel: simgedeki cin, çerçevesiz ve arka planı saydam */
    private static final String ABOUT_ICON_FILE = "/app/about.png";
    /** Windows'un pencere / görev çubuğu / Alt+Tab için seçtiği simge boyları */
    private static final int[] APP_ICON_SIZES = {16, 20, 24, 32, 40, 48, 64, 128, 256};
    /** Normal kalınlık: Start butonu */
    public static final Font FONT_FACE_REGULAR = loadFont("Inter-Regular.ttf");
    /** Biraz kalın: gövde yazıları */
    public static final Font FONT_FACE_MEDIUM = loadFont("Inter-Medium.ttf");
    /** Kalın: başlıklar ve rozetler */
    public static final Font FONT_FACE_BOLD = loadFont("Inter-Bold.ttf");

    public static final Font FONT_BODY = FONT_FACE_MEDIUM.deriveFont(13f);
    public static final Font FONT_SMALL = FONT_FACE_MEDIUM.deriveFont(12f);
    /** Gizli simgelerdeki sağ tık menüsünün yazısı */
    public static final Font FONT_MENU = new Font("Segoe UI", Font.PLAIN, 12);
    /** Sağ tık menüsünün ana seçeneği */
    public static final Font FONT_MENU_MAIN = FONT_MENU.deriveFont(Font.BOLD);
    /** Karttaki Start butonunun yazısı */
    public static final Font FONT_ACTION = FONT_FACE_REGULAR.deriveFont(12f);
    public static final Font FONT_APP_TITLE = FONT_FACE_BOLD.deriveFont(18f);
    public static final Font FONT_SECTION_TITLE = FONT_FACE_BOLD.deriveFont(15f);
    public static final Font FONT_BADGE = FONT_FACE_BOLD.deriveFont(12f);
    /** Tıklanabilir öğelerin üstünde görünen Windows el imleci */
    public static final Cursor HAND_CURSOR = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
    /** Kart içindeki tablonun satır yazısı */
    public static final Font FONT_TABLE = FONT_FACE_MEDIUM.deriveFont(11.5f);
    /** Kart içindeki tablonun başlık yazısı */
    public static final Font FONT_TABLE_SMALL = FONT_FACE_MEDIUM.deriveFont(11f);
    /** Kart içindeki tablonun rozet yazısı */
    public static final Font FONT_TABLE_BADGE = FONT_FACE_BOLD.deriveFont(11f);
    /** Kartlardaki büyük değer (ör. "1 MS 2 BUS"): orta kalınlık, büyük boyutta Inter gibi hafif sıkı harf aralığı */
    public static final Font FONT_METRIC = FONT_FACE_MEDIUM.deriveFont(16f)
            .deriveFont(Map.of(TextAttribute.TRACKING, -0.015f));

    // Bildirim Windows'un kendi yazı tipini kullanır (Segoe UI); Windows'ta kuruludur, uygulamayla dağıtılmaz
    public static final Font FONT_NOTIFICATION_TITLE = new Font("Segoe UI Semibold", Font.PLAIN, 16);
    public static final Font FONT_NOTIFICATION_HEADLINE = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    public static final Font FONT_NOTIFICATION_TEXT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_NOTIFICATION_BUTTON = new Font("Segoe UI Semibold", Font.PLAIN, 12);
    public static final Font FONT_NOTIFICATION_TIME = new Font("Segoe UI", Font.PLAIN, 12);

    // ------------------------------------------------------------------
    // Ölçüler
    // ------------------------------------------------------------------
    /** Rozet iç boşluğu: üst, sol, alt, sağ */
    public static final Insets BADGE_PADDING = new Insets(2, 8, 2, 8);
    /** Durum noktasının (●) çapı */
    public static final int DOT_SIZE = 8;
    /** Durum noktası ile yazı arasındaki boşluk */
    public static final int DOT_GAP = 5;
    /** Bilgi simgesinin (ⓘ) çapı; tek sayı olmalı ki "i" çizgisi tam bir pikselin ortasına düşsün (keskin görünür) */
    public static final int INFO_ICON_SIZE = 15;
    /** Bilgi simgesi ile yazı arasındaki boşluk */
    public static final int INFO_ICON_GAP = 6;
    /** Dışarı açma simgesinin (kare ve köşeden çıkan ok) boyu */
    public static final int LINK_ICON_SIZE = 12;

    // ------------------------------------------------------------------
    // Hareket
    // ------------------------------------------------------------------
    /** Açılıp kapanan alanların hareket süresi (ms) */
    public static final int ANIMATION_MS = 280;
    /** Hareketin kare aralığı (ms): saniyede ~60 kare */
    private static final int ANIMATION_FRAME_MS = 16;

    /**
     * from'dan to'ya Apple tarzı yumuşak geçiş: hızlı başlar, sona doğru yavaşlayarak süzülür (ease-out).
     * Her karede step yeni değerle çağrılır, son kare tam to'dur; ardından done çalışır. Arayüz thread'inde çalışır.
     *
     * @return geçişin zamanlayıcısı; yarıda yeni bir geçiş başlatılacaksa önce durdurulur
     */
    public static Timer animate(int from, int to, java.util.function.IntConsumer step, Runnable done) {
        long start = System.nanoTime();
        Timer timer = new Timer(ANIMATION_FRAME_MS, null);
        timer.addActionListener(e -> {
            double t = Math.min(1, (System.nanoTime() - start) / 1e6 / ANIMATION_MS);
            double eased = 1 - Math.pow(1 - t, 3); // ease-out cubic: sonda uzun süre neredeyse durmaz
            step.accept((int) Math.round(from + (to - from) * eased));
            if (t >= 1) {
                timer.stop();
                done.run();
            }
        });
        timer.start();
        return timer;
    }
    /** Kart köşe yuvarlaklığı (çap) */
    public static final int CARD_ARC = 14;
    /** Kart gölgesinin dışa taşma genişliği (0 = gölge yok, yalnızca çerçeve çizgisi) */
    public static final int CARD_SHADOW_SIZE = 0;
    /** Kart ve kart içindeki liste çerçevesinin rengi */
    public static final Color CARD_LINE = BORDER;
    /** Tıklanabilir kartın (ör. bildirim) zemini: üstüne gelince */
    public static final Color CARD_HOVER_BG = new Color(0xF3F3F3);
    /** Tıklanabilir kartın zemini: basılıyken */
    public static final Color CARD_PRESSED_BG = new Color(0xE6E6E6);
    /** Kart içindeki liste çerçevesinin köşe yuvarlaklığı (çap) */
    public static final int LIST_ARC = 10;
    /** Başlıklı kartta başlık şeridinin yüksekliği (kartın üst kenarından) */
    public static final int CARD_HEADER_HEIGHT = 34;
    /** Sayfalı tablo kartının alt şeridinin yüksekliği (sayfa butonları bu şeridin ortasında durur) */
    public static final int CARD_FOOTER_HEIGHT = 34;
    /** Tablo başlığı ve kategori hücresindeki simgenin boyu */
    public static final int TABLE_ICON_SIZE = 13;
    /** Tablo başlığındaki sıralama okunun boyu */
    public static final int SORT_ICON_SIZE = 11;
    /** Hakkında penceresinin ortasındaki görselin boyu */
    private static final int ABOUT_ICON_SIZE = 112;
    /** Bildirim penceresindeki kapatma (X) simgesinin boyu */
    public static final int CLOSE_ICON_SIZE = 13;
    /** Üst bardaki bağlantı (wifi) simgesinin boyu */
    public static final int MODULE_ICON_SIZE = 18;
    /** Bildirim penceresinin ekranın sağ ve alt kenarına uzaklığı */
    public static final int NOTIFICATION_MARGIN = 16;
    /** Pencere içeriğinin fare tekerleğiyle bir adımda kaydığı mesafe */
    public static final int WINDOW_SCROLL_STEP = 24;
    /** Kart içindeki kaydırma çubuğunun tutamacı */
    public static final Color SCROLL_THUMB = new Color(BORDER.getRed(), BORDER.getGreen(), BORDER.getBlue(), 150);
    /** Kaydırma çubuğunun tutamacı: üstüne gelince / sürüklerken */
    public static final Color SCROLL_THUMB_ACTIVE = BORDER;
    /** Seçili segmentin (ör. "15 rows") köşe yuvarlaklığı (çap) */
    public static final int SEGMENT_ARC = 8;
    /** Seçili segmentin ince, yarı saydam çerçevesi */
    public static final Color SEGMENT_BORDER = new Color(BORDER.getRed(), BORDER.getGreen(), BORDER.getBlue(), 140);
    /** Seçili segmentin altındaki çok hafif gölge */
    public static final Color SEGMENT_SHADOW = new Color(0, 0, 0, 22);
    /** Segmentin iç boşluğu */
    public static final Insets SEGMENT_PADDING = new Insets(3, 8, 3, 8);
    /** Başlıklı kartta başlık şeridinin zemini */
    public static final Color CARD_HEADER_BG = HEADER_BG;
    /** Çizgi grafiğin çizgisi */
    public static final Color CHART_LINE = TEXT_SECONDARY;
    /** Çizgi grafiğin altındaki alan: çizgi renginin çok saydam hali */
    public static final Color CHART_FILL = new Color(CHART_LINE.getRed(), CHART_LINE.getGreen(), CHART_LINE.getBlue(), 18);
    /** Çizgi grafiğin ekseni */
    public static final Color CHART_AXIS = BORDER;
    /** Çubuk grafiğin çubukları */
    public static final Color CHART_BAR = TEXT_SECONDARY;
    /** Çubukların üst köşe yuvarlaklığı (çap) */
    public static final int CHART_BAR_ARC = 4;
    /** Kart içindeki tablonun satır yüksekliği */
    public static final int TABLE_ROW_HEIGHT = 36;
    /** Tablo satırları arasındaki çizgi */
    public static final Color TABLE_GRID = NEUTRAL_BG;

    // ------------------------------------------------------------------
    // Kurulum
    // ------------------------------------------------------------------

    /** Uygulama açılırken, herhangi bir pencere oluşturulmadan önce çağrılır. */
    public static void install() {
        // Java 22 harf aralığı motorunu ilk yazıda yavaş açılan yeni bir yolla (FFM) çağırır; eski yol aynı motoru
        // aynı sonuçla kullanır ve pencerenin açılışını hızlandırır
        System.setProperty("sun.font.layout.ffm", "false");
        FlatLightLaf.setup();

        UIManager.put("defaultFont", FONT_BODY);
        UIManager.put("Panel.background", WINDOW_BG);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Component.accentColor", ACCENT);
        UIManager.put("TitlePane.background", HEADER_BG);
    }

    /**
     * Uygulamanın simgesi, Windows'un kullandığı her boyda yumuşak küçültülmüş olarak
     * (pencere başlığı, görev çubuğu ve Alt+Tab en uygun boyu kendisi seçer).
     */
    public static List<Image> appIcons() {
        BufferedImage icon = loadImage(APP_ICON_FILE);
        List<Image> icons = new ArrayList<>();
        for (int size : APP_ICON_SIZES) {
            icons.add(icon.getScaledInstance(size, size, Image.SCALE_SMOOTH));
        }
        return icons;
    }

    /**
     * Uygulamanın gizli simgelerdeki (sistem tepsisi) simgesi, ekran ölçeğine göre yumuşak küçültülmüş olarak.
     *
     * @param running kontrol çalışıyorsa renkli, çalışmıyorsa renksiz simge
     */
    public static Image trayIcon(boolean running) {
        double scale = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                .getDefaultConfiguration().getDefaultTransform().getScaleX();
        int size = (int) Math.round(SystemTray.getSystemTray().getTrayIconSize().width * scale);
        return loadImage(running ? APP_ICON_FILE : INACTIVE_ICON_FILE).getScaledInstance(size, size, Image.SCALE_SMOOTH);
    }

    /** Hakkında penceresinin ortasındaki görsel */
    public static Icon aboutIcon() {
        return new ImageIcon(loadImage(ABOUT_ICON_FILE)
                .getScaledInstance(ABOUT_ICON_SIZE, ABOUT_ICON_SIZE, Image.SCALE_SMOOTH));
    }

    private static BufferedImage loadImage(String path) {
        try (InputStream in = Theme.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException(path + " bulunamadı");
            }
            return ImageIO.read(in);
        } catch (IOException e) {
            throw new IllegalStateException(path + " okunamadı", e);
        }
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
            // Swing harf çifti aralıklarını (kerning) ve ligatürleri kendiliğinden uygulamaz;
            // Inter bunlarla tasarlandığı için açılmazsa harf aralıkları düzensiz ve eski görünür.
            // Buradan türeyen tüm yazı tipleri bu ayarı taşır.
            return font.deriveFont(Map.of(
                    TextAttribute.KERNING, TextAttribute.KERNING_ON,
                    TextAttribute.LIGATURES, TextAttribute.LIGATURES_ON));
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

    /** Bildirimin başlığı (uygulamanın adı) */
    public static void styleNotificationTitle(JLabel label) {
        label.setFont(FONT_NOTIFICATION_TITLE);
        label.setForeground(TEXT_PRIMARY);
    }

    /** Açıklamanın üstündeki kısa, öne çıkan satır (ör. bildirimde ne olduğu) */
    public static void styleHeadline(JLabel label) {
        label.setFont(FONT_NOTIFICATION_HEADLINE);
        label.setForeground(TEXT_PRIMARY);
    }

    /** Dialogdaki soluk, tek satırlık yazı (ör. sorulan soru); {@link #styleMessage} ile aynı yazı */
    public static void styleNotificationText(JLabel label) {
        label.setFont(FONT_NOTIFICATION_TEXT);
        label.setForeground(TEXT_SECONDARY);
    }

    /** Tıklanınca bir sayfa açan yazı */
    public static void styleLink(JLabel label) {
        label.setFont(FONT_NOTIFICATION_TEXT);
        label.setForeground(LINK);
        label.setCursor(HAND_CURSOR);
    }

    /** Köşede duran küçük, soluk saat */
    public static void styleTimestamp(JLabel label) {
        label.setFont(FONT_NOTIFICATION_TIME);
        label.setForeground(TEXT_SECONDARY);
    }

    /** Sürüm, açıklama gibi soluk metin */
    public static void styleSecondary(JLabel label) {
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_SECONDARY);
    }

    /** Köşeleri tamamen yuvarlak durum rozeti ("Ready", "Stopped" gibi) */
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
        panel.setBorder(new RoundedBorder(CARD_ARC, CARD_SHADOW_SIZE, CARD_LINE, CARD_LINE));
    }

    /**
     * Tamamı tek karttan oluşan çerçevesiz pencere (ör. bildirim). Köşeleri Windows 11 yuvarlar; pencere saydam
     * yapılmaz, çünkü saydam pencerede yazılar ana penceredekinden ince ve soluk çizilir. Pencere oluşturulduktan
     * (pack) sonra çağrılmalıdır.
     */
    public static void styleCardWindow(RootPaneContainer window) {
        window.getContentPane().setBackground(SURFACE_BG);
        if (FlatNativeWindowsLibrary.isLoaded() && FlatNativeWindowsLibrary.isDwmRoundedCornersSupported()) {
            long handle = FlatNativeWindowsLibrary.getHWND((Window) window);
            FlatNativeWindowsLibrary.dwmSetWindowCornerPreference(handle, FlatNativeWindowsLibrary.DWMWCP_ROUND);
            FlatNativeWindowsLibrary.dwmSetWindowAttributeCOLORREF(handle,
                    FlatNativeWindowsLibrary.DWMWA_BORDER_COLOR, CARD_LINE);
        }
    }

    /**
     * Üstünde başlık şeridi olan kart: {@link #styleCard} gibi, ayrıca üstte {@link #CARD_HEADER_HEIGHT} yüksekliğinde
     * {@link #CARD_HEADER_BG} zeminli, alt çizgili bir şerit çizilir. Başlık yazısı formda bu şeridin içine yerleştirilir.
     */
    public static void styleHeaderCard(JPanel panel) {
        styleCard(panel);
        panel.setBorder(new RoundedBorder(CARD_ARC, CARD_SHADOW_SIZE, CARD_LINE, CARD_LINE,
                CARD_HEADER_HEIGHT, CARD_HEADER_BG));
    }

    /** Pencerenin kartları taşıyan, dikey kaydırılan içeriği: çerçevesiz, pencere zemininde */
    public static void styleWindowScroll(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(WINDOW_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(WINDOW_SCROLL_STEP);
    }

    /** Sayfalı tablo kartı: başlık şeridinde sütun başlıkları, alt şeritte sayfa butonları */
    public static void styleTableCard(JPanel panel) {
        styleCard(panel);
        panel.setBorder(new RoundedBorder(CARD_ARC, CARD_SHADOW_SIZE, CARD_LINE, CARD_LINE,
                CARD_HEADER_HEIGHT, CARD_FOOTER_HEIGHT, CARD_HEADER_BG));
    }

    /**
     * Kart içinde kullanılan liste: küçük, soluk yazı (kartın "Coin" gibi anahtar yazılarıyla aynı renk)
     * ve hafif gölgeli, gri, yuvarlak çerçeve.
     */
    public static void styleCardList(JList<?> list, JScrollPane scrollPane) {
        list.setOpaque(false);
        list.setFont(FONT_SMALL);
        list.setForeground(TEXT_SECONDARY);
        // Uzun satırlar (ör. hata açıklaması) sağa taşmaz, kelime sonundan alt satıra geçer; satır tamamı görünür
        JTextArea cell = new JTextArea();
        cell.setLineWrap(true);
        cell.setWrapStyleWord(true);
        cell.setOpaque(false);
        cell.setFont(FONT_SMALL);
        cell.setForeground(TEXT_SECONDARY);
        cell.setBorder(UIManager.getBorder("List.cellNoFocusBorder"));
        list.setCellRenderer((l, value, index, selected, focus) -> {
            cell.setText(String.valueOf(value));
            // Satırın boyu listenin görünen genişliğine göre hesaplanır
            cell.setSize(Math.max(scrollPane.getViewport().getWidth(), 1), Short.MAX_VALUE);
            return cell;
        });
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        // Genişlik değişince satır boyları yeniden hesaplanır (JList boyları önbellekte tutar). Yalnız boy değişince
        // (ör. Details açılıp kapanırken her karede) hesaplanmaz; yoksa dolu listede animasyon takılır.
        scrollPane.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            private int width;

            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (e.getComponent().getWidth() == width) {
                    return;
                }
                width = e.getComponent().getWidth();
                list.setFixedCellHeight(0);
                list.setFixedCellHeight(-1);
            }
        });
        styleCardScroll(scrollPane);
    }

    /** Kart içinde kullanılan, salt okunur metin alanı (ör. gönderilen veri): {@link #styleCardList} ile aynı çerçeve */
    public static void styleCardText(JTextArea text, JScrollPane scrollPane) {
        text.setOpaque(false);
        text.setFont(FONT_SMALL);
        text.setForeground(TEXT_PRIMARY);
        text.setBorder(BorderFactory.createEmptyBorder());
        styleCardScroll(scrollPane);
    }

    /** Kartın üstünde düz yazı gibi duran, alt satıra geçen salt okunur, soluk açıklama */
    public static void styleMessage(JTextArea text) {
        text.setOpaque(false);
        text.setFont(FONT_NOTIFICATION_TEXT);
        text.setForeground(TEXT_SECONDARY);
        // Sağdaki pay: ekran ölçeğinde (ör. %150) yazı biraz genişleyince satırın son harfi kesilmez
        text.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        text.setFocusable(false);
        text.setHighlighter(null); // üstünde fare sürüklenince yazı seçilmez
    }

    /** Kart içindeki liste / metin alanının kaydırma çerçevesi: gri, yuvarlak, zemini kart rengi */
    private static void styleCardScroll(JScrollPane scrollPane) {
        scrollPane.setOpaque(false); // zemini RoundedShadowBorder yuvarlak olarak çizer
        scrollPane.setBackground(SURFACE_BG);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(new RoundedBorder(LIST_ARC, CARD_SHADOW_SIZE, CARD_LINE, CARD_LINE));
    }

    /**
     * Başlık şeritli kartın ({@link #styleHeaderCard}) içindeki tablo: sütun başlıkları şeridin içinde soluk ve küçük,
     * satırlar kart zemininde, aralarında ince çizgi; dikey çizgi, çerçeve ve seçim vurgusu yok.
     *
     * @param headerIcon başlık yazısının solundaki simge (sütun sırasıyla; yoksa null)
     * @param sortIcon   başlık yazısının sağındaki sıralama oku (sütun sırasıyla; sıralanmayan sütunda null)
     */
    public static void styleCardTable(JTable table, JScrollPane scrollPane, IntFunction<Icon> headerIcon,
                                      IntFunction<Icon> sortIcon) {
        table.setOpaque(false);
        table.setFont(FONT_TABLE);
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(TABLE_ROW_HEIGHT);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(TABLE_GRID);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setRowSelectionAllowed(false);
        table.setFocusable(false);
        ((JComponent) table.getDefaultRenderer(Object.class)).setOpaque(false);

        javax.swing.table.JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        // Başlığın üstüne gelince / basınca zemin rengi değişmez
        header.putClientProperty("FlatLaf.style", "hoverBackground: #00000000; pressedBackground: #00000000");
        header.setResizingAllowed(false);
        header.setOpaque(false);
        // Başlık, kartın üst kenar boşluğunun altından şeridin ayırıcı çizgisine kadar uzanır
        header.setPreferredSize(new Dimension(0, CARD_HEADER_HEIGHT - CARD_ARC / 2));
        header.setDefaultRenderer((t, value, selected, focus, row, column) -> {
            JLabel label = new JLabel(String.valueOf(value), headerIcon.apply(column), SwingConstants.LEADING);
            label.setFont(FONT_TABLE_SMALL);
            label.setForeground(TEXT_SECONDARY);
            label.setIconTextGap(INFO_ICON_GAP);
            Icon sort = sortIcon.apply(column);
            if (sort == null) {
                return label;
            }
            // Sıralama oku yazının hemen sağında; ikisi dikeyde ortalı
            Box cell = Box.createHorizontalBox();
            cell.add(label);
            cell.add(Box.createHorizontalStrut(INFO_ICON_GAP));
            cell.add(new JLabel(sort));
            cell.add(Box.createHorizontalGlue());
            return cell;
        });

        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setColumnHeader(new JViewport());
        scrollPane.getColumnHeader().setOpaque(false);
        scrollPane.setColumnHeaderView(header);
        // Sağ üst köşe dolu olunca kaydırma çubuğu başlık şeridine taşmaz, tablo satırlarının yanında başlar
        JPanel corner = new JPanel();
        corner.setOpaque(false);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, corner);
        // Kaydırma çubuğunun yolu ayrı gri şerit olarak çizilmez; kart zemininde yalnız tutamaç görünür.
        // FlatLaf tutamaç renklerini yolun renginden türettiği için ayrıca verilir.
        JScrollBar bar = scrollPane.getVerticalScrollBar();
        bar.setOpaque(false);
        bar.putClientProperty("FlatLaf.style", "track: #00000000; hoverTrackColor: #00000000; pressedTrackColor: #00000000"
                + "; thumb: " + hex(SCROLL_THUMB) + "; hoverThumbColor: " + hex(SCROLL_THUMB_ACTIVE)
                + "; pressedThumbColor: " + hex(SCROLL_THUMB_ACTIVE));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
    }

    /**
     * Sayfa boyutu seçici gibi yan yana seçenek düğmeleri: seçili olan kart zemininde, ince çerçeveli, hafif gölgeli,
     * yuvarlak köşeli küçük kutu; diğerleri yalnız yazı.
     */
    public static void styleSegment(AbstractButton button) {
        button.setFont(FONT_SMALL);
        button.setForeground(TEXT_PRIMARY);
        button.setCursor(HAND_CURSOR);
        button.setFocusable(false); // gölge payı odak halkası olarak çizilmez
        button.putClientProperty("FlatLaf.style", "arc: " + SEGMENT_ARC + "; minimumWidth: 0"
                + "; margin: " + SEGMENT_PADDING.top + "," + SEGMENT_PADDING.left + ","
                + SEGMENT_PADDING.bottom + "," + SEGMENT_PADDING.right
                + "; background: " + hex(SURFACE_BG) + "; selectedBackground: " + hex(SURFACE_BG)
                + "; borderColor: " + hex(SEGMENT_BORDER) + "; borderWidth: 1"
                + "; focusWidth: 1; innerFocusWidth: 0; shadowWidth: 1; shadowColor: " + hex(SEGMENT_SHADOW));
        button.addItemListener(e -> segmentType(button));
        segmentType(button);
    }

    /** Seçili segment normal (çerçeveli) buton, diğerleri çerçevesiz araç çubuğu butonu */
    private static void segmentType(AbstractButton button) {
        button.putClientProperty("JButton.buttonType", button.isSelected() ? null : "toolBarButton");
    }

    /** Rengin FlatLaf stil yazısındaki biçimi (#RRGGBBAA) */
    private static String hex(Color color) {
        return String.format("#%06X%02X", color.getRGB() & 0xFFFFFF, color.getAlpha());
    }

    /**
     * Uygulamanın standart butonu (Logs, Copy, Close, Prev, Next): FlatLaf butonu, açık gri zemin.
     * Tüm butonlar buradan biçimlenir; görünüm tek yerden değişir.
     */
    public static void styleButton(AbstractButton button) {
        button.setBackground(NEUTRAL_BG);
        button.setCursor(HAND_CURSOR);
        button.setFocusPainted(false); // basıldıktan sonra odak çerçevesi kalmaz
    }

    /** Kartın ana butonu: koyu, düz, köşeleri hafif yuvarlak */
    public static void stylePrimaryButton(AbstractButton button) {
        styleActionButton(button, FONT_ACTION, DARK_BG, DARK_FG, "lighten", "borderWidth: 0; focusWidth: 0");
    }

    /** Kartın ikincil butonu: beyaz, çerçeve yerine hafif gölgeli */
    public static void styleSecondaryButton(AbstractButton button) {
        styleActionButton(button, FONT_SMALL, SECONDARY_BG, SECONDARY_FG, "darken", "borderWidth: 1; focusWidth: 2; paintShadow: true; shadowWidth: 2"
                + "; borderColor: " + hex(SEGMENT_SHADOW) + "; hoverBorderColor: " + hex(SEGMENT_SHADOW)
                + "; shadowColor: " + hex(SECONDARY_SHADOW));
    }

    /** Kart butonlarının ortak biçimi; shade, üstüne gelince ve basınca zeminin açılacağını / koyulacağını belirler */
    private static void styleActionButton(AbstractButton button, Font font, Color background, Color foreground,
                                          String shade, String edge) {
        String base = hex(background);
        button.setFont(font);
        button.setCursor(HAND_CURSOR);
        button.setFocusPainted(false); // basıldıktan sonra odak çerçevesi kalmaz
        button.putClientProperty("FlatLaf.style", "arc: 4; margin: 4,16,4,16; innerFocusWidth: 0; " + edge
                + "; background: " + base + "; foreground: " + hex(foreground)
                + "; hoverBackground: " + shade + "(" + base + ",5%); pressedBackground: " + shade + "(" + base + ",10%)"
                + "; disabledBackground: " + base + "; disabledText: " + hex(foreground));
    }

    /** Bildirimin butonu: {@link #styleButton} ile aynı, bildirimin yazı tipiyle */
    public static void styleNotificationButton(AbstractButton button) {
        styleButton(button);
        button.setFont(FONT_NOTIFICATION_BUTTON);
        button.setForeground(TEXT_PRIMARY);
    }

    /** Butonu öne çıkarır: koyu zemin, açık yazı; üstüne gelince ve basınca biraz açılır */
    public static void styleDarkButton(AbstractButton button) {
        button.setBackground(DARK_BG);
        button.setForeground(DARK_FG);
        String dark = hex(DARK_BG);
        button.putClientProperty("FlatLaf.style", "borderColor: " + dark + "; hoverBorderColor: " + dark
                + "; hoverBackground: lighten(" + dark + ",8%); pressedBackground: lighten(" + dark + ",14%)");
    }

    /** Yalnız X simgesinden oluşan, çerçevesiz kapatma butonu */
    public static void styleCloseButton(AbstractButton button) {
        button.setIcon(new LineIcon(LineIcon.Shape.CLOSE, TEXT_SECONDARY, CLOSE_ICON_SIZE));
        button.putClientProperty("JButton.buttonType", "toolBarButton");
        button.putClientProperty("FlatLaf.style", "toolbar.margin: 2,2,2,2; toolbar.spacingInsets: 0,0,0,0"); // X kenara yaslanır
        button.setCursor(HAND_CURSOR);
        button.setFocusable(false); // pencere açılınca odak X'te değil, butonlarda başlar
    }

    /**
     * Dışarı açma simgesi: sağ üst köşesi açık ince kare ve merkezden o köşeye çıkan ok (uçları yuvarlak).
     */
    public static Icon linkIcon(Color color, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.setColor(color);
                // 18 birimlik ızgarada çizilir: kare sol altta (0-15), sağ üst köşesi açık; ok merkezden
                // karenin dışına, simgenin sağ üst köşesine çıkar
                float unit = size / 18f;
                g2.setStroke(new BasicStroke(2 * unit, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                java.awt.geom.Path2D.Float box = new java.awt.geom.Path2D.Float();
                box.moveTo(x + 15 * unit, y + 10 * unit);
                box.lineTo(x + 15 * unit, y + 16 * unit);
                box.quadTo(x + 15 * unit, y + 18 * unit, x + 13 * unit, y + 18 * unit);
                box.lineTo(x + 2 * unit, y + 18 * unit);
                box.quadTo(x, y + 18 * unit, x, y + 16 * unit);
                box.lineTo(x, y + 5 * unit);
                box.quadTo(x, y + 3 * unit, x + 2 * unit, y + 3 * unit);
                box.lineTo(x + 8 * unit, y + 3 * unit);
                g2.draw(box);
                g2.draw(new java.awt.geom.Line2D.Float(x + 7 * unit, y + 11 * unit, x + 18 * unit, y));
                java.awt.geom.Path2D.Float head = new java.awt.geom.Path2D.Float();
                head.moveTo(x + 12 * unit, y);
                head.lineTo(x + 18 * unit, y);
                head.lineTo(x + 18 * unit, y + 6 * unit);
                g2.draw(head);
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

    /** Label'ın yazısının soluna renkli, yuvarlak bir durum noktası (●) ekler */
    public static void addStatusDot(JLabel label, Color color) {
        label.setIcon(dotIcon(color, DOT_SIZE));
        label.setIconTextGap(DOT_GAP);
    }

    /**
     * Label'ın yazısının sağına bilgi simgesi (ⓘ) ekler; fare üstüne gelince açıklama görünür.
     *
     * @param description simgenin açıklaması (tooltip)
     */
    public static void addInfoIcon(JLabel label, String description) {
        label.setIcon(infoIcon(label.getForeground(), INFO_ICON_SIZE));
        label.setHorizontalTextPosition(SwingConstants.LEADING);
        label.setIconTextGap(INFO_ICON_GAP);
        label.setToolTipText(description);
    }

    /** Verilen renkte, içinde "i" olan çember çizen ikon (ⓘ) */
    public static Icon infoIcon(Color color, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.setColor(color);
                // İnce çember; içinde küçük yuvarlak nokta ve altında kısa, uçları yuvarlak çizgi (ince "i")
                float stroke = size / 13f;
                g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new java.awt.geom.Ellipse2D.Float(x + stroke / 2, y + stroke / 2, size - stroke, size - stroke));
                float center = x + size / 2f;
                float dot = stroke * 0.75f;
                g2.fill(new java.awt.geom.Ellipse2D.Float(center - dot, y + size * 0.30f - dot, dot * 2, dot * 2));
                g2.draw(new java.awt.geom.Line2D.Float(center, y + size * 0.45f, center, y + size * 0.74f));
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
