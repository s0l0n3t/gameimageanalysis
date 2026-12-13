/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import core.CaptureGameWindow;
import core.DropTracker;
import core.GenieDetector;
import core.GenieGuard;
import core.GoldReader;
import core.ItemISlotClassifier;
import core.NicknameReader;
import core.PanelGuard;
import core.PanelStateDetector;
import core.IPanelWarning;
import core.IGenieWarning;
import core.IApiClient;
import core.IAppLogger;
import core.IEarningsRepository;
import core.IHotkeyListener;
import core.INotifier;
import Infrastructure.AppLogger;
import Infrastructure.HttpApiClient;
import Infrastructure.SqliteEarningsRepository;
import Infrastructure.WindowsHotkeyListener;
import core.ApiPublisher;
import core.SlotCountReader;
import core.InventoryAnalyzer;
import config.ApiConfig;
import config.HotkeyConfig;
import config.TroubleConfig;
import model.ApiCategory;
import model.ApiRecord;
import model.DailyEarnings;
import model.SendStatus;
import model.StopReason;
import model.Drop;
import model.ErrorLog;
import model.ErrorSeverity;
import model.ErrorType;
import model.GamePanel;
import model.GenieState;
import model.InventoryObject;
import model.SlotGrid;
import view.theme.LineIcon;
import view.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 *
 * @author Administrator
 */
public class uidesigntest extends javax.swing.JFrame implements IPanelWarning, IGenieWarning {

    private final CaptureGameWindow capture = new CaptureGameWindow();
    private final PanelStateDetector panelDetector = new PanelStateDetector(capture);
    private final PanelGuard panelGuard = new PanelGuard(panelDetector, this);
    private final GenieGuard genieGuard = new GenieGuard(new GenieDetector(capture), this);
    private final InventoryAnalyzer analyzer = new InventoryAnalyzer(capture, new ItemISlotClassifier());
    private final GoldReader goldReader = new GoldReader(capture);
    private final NicknameReader nicknameReader = new NicknameReader(capture);
    private final IAppLogger logger = new AppLogger(uidesigntest.class);
    /** Döngünün başlayıp durduğunu, onu durduran hataları ve envanter sorunlarını ekranın sağ altında bildirir; Open oyunu öne getirir */
    private final INotifier notifier = new NotificationPresenter(this::openGame);
    /** Kısayol tuşlarını hangi program öndeyse ondan bağımsız dinler (tuşlar config.HotkeyConfig'te) */
    private final IHotkeyListener hotkeys = new WindowsHotkeyListener(new AppLogger(WindowsHotkeyListener.class));
    /** Pencere küçültülünce gizli simgelere indirir; simge kontrolün durumunu, üstüne gelince {@link #summary} özetini gösterir */
    private final AppTray tray = new AppTray(this, this::summary, () -> this.startBtn.doClick());
    /** Döngüde düşen eşyaları ve kazanılan coini tutar (her Start'ta sıfırlanır); günlük kazancı karakterin veritabanına yazar */
    private final IEarningsRepository earnings = new SqliteEarningsRepository();
    /** Uzak sunucu (REST API); ulaşılabiliyorsa üst bardaki modül aktif görünür */
    private final IApiClient apiClient = new HttpApiClient();
    /**
     * Kayıtları REST API'ye gönderir (adres config.ApiConfig'te) ve son gönderilenleri gönderim tablosu için tutar.
     * Hatalar AppLogger'dan, droplar DropTracker'dan, başlama, durma ve günlük özet buradan gelir.
     */
    private final ApiPublisher apiPublisher = new ApiPublisher(apiClient, ApiConfig.HISTORY_LIMIT, ApiConfig.RETRY_DELAYS);
    private final DropTracker dropTracker = new DropTracker(DROPS, earnings, new AppLogger(DropTracker.class), apiPublisher);
    /** Gönderim tablosunun içeriği: kayıtların gösterilen sayfası */
    private final ApiRecordTableModel apiModel = new ApiRecordTableModel();
    /** Gönderim tablosunda gösterilen sayfa (0 = en yeni kayıtlar) */
    private int apiPage;
    /** Gönderim tablosunda bir sayfadaki kayıt sayısı; formda seçili gelen "10 rows" düğmesiyle aynı */
    private int apiPageSize = 10;
    /** Gönderim tablosunun kaydırmadan gösterdiği satır sayısı (en küçük sayfa); daha fazlası kaydırılarak görülür */
    private static final int API_VISIBLE_ROWS = 10;
    /** Gönderim kartının en kısa boyu: ana kartın kapalı (Details kapalı) boyu; satırlar sığmazsa kart aşağı uzar */
    private int apiCardMinHeight;
    /** Gönderim tablosunun hücrelerinde tekrar kullanılan bileşenler ({@link #createTableCells}) */
    private final JLabel categoryLabel = new JLabel();
    private final Map<SendStatus, JLabel> statusBadges = new EnumMap<>(SendStatus.class);
    private final Map<SendStatus, JPanel> statusCells = new EnumMap<>(SendStatus.class);
    private JPanel logsCell;
    /**
     * Drop olarak izlenen eşyalar; yeni eşya buraya eklenir.
     * Yazıldığı sıra korunur: günlük kartta bu sırayla yazılır ("1 MS 2 BUS").
     */
    private static final Set<InventoryObject.STATUS> DROPS = new LinkedHashSet<>(List.of(
            InventoryObject.STATUS.MS, InventoryObject.STATUS.BUS));
    /** "Son drop" satırındaki saat biçimi */
    private static final DateTimeFormatter DROP_TIME = DateTimeFormatter.ofPattern("HH:mm");
    /** Modül aktif değilken Start'a basılınca sorulan soru ve üstüne gelince görünen Türkçesi */
    private static final String MODULE_MESSAGE = "Unable to connect to the remote server.";
    private static final String MODULE_QUESTION = "Do you still want to proceed?";
    private static final String MODULE_TRANSLATION =
            "Uzak sunucu ile iletişim kurulamadı. Gene de başlatmak istiyor musunuz?";
    /** Kontrol sürerken uygulama kapatılınca sorulan soru ve üstüne gelince görünen Türkçesi */
    private static final String EXIT_MESSAGE = "The service is still running.";
    private static final String EXIT_QUESTION = "Do you still want to exit?";
    private static final String EXIT_TRANSLATION =
            "Servis hâlâ çalışıyor. Gene de çıkmak istiyor musunuz?";
    /** Sayacın önündeki yazı */
    private static final String RECORDING_TEXT = "recording for ";
    /** Döngü bir hatayla durunca (Stopped) sayacın önündeki yazı */
    private static final String RECORDED_TEXT = "recorded ";
    /** Kart boşken değerlerin yerinde gösterilen yazı */
    private static final String EMPTY_VALUE = "-";
    /** Nick okunmadan önce Name satırında gösterilen yazı */
    private static final String NAME_PLACEHOLDER = "Name";
    /** Details açılınca kartın uzadığı yükseklik; envanter listesi bu alanı doldurur. Daha büyüğü pencereye sığmaz */
    private static final int DETAILS_HEIGHT = 133;
    /** Details açık mı (açılış / kapanış hareketi sürerken de hedef durumu gösterir) */
    private boolean detailsOpen;
    /** Süren Details hareketi; yarıda tekrar basılırsa durdurulup bulunduğu yerden geri döner */
    private Timer detailsAnimation;
    /** Start'tan sonra kontrolün tekrarlanma aralığı (milisaniye); ihtiyaca göre buradan değiştirilir */
    private static final int CHECK_INTERVAL_MS = 30_000;

    /** Start'a basıldıktan sonra kontrolü her aralıkta yeniden başlatır; Stop ve Reload durdurur */
    private final Timer checkTimer = new Timer(CHECK_INTERVAL_MS, e -> analyzeInventory());
    /** Döngü sürerken "recording for" sayacını her saniye günceller */
    private final Timer recordingTimer = new Timer(1000, e -> showRecordingTime());
    /** Döngünün başladığı an (ms); sayaç buradan sayar */
    private long recordingStart;
    /** Kartta en son gösterilen çalışma süresi; döngü durunca son değerde kalır */
    private String elapsed = EMPTY_VALUE;
    /** Başladı bildirimi bu döngüde henüz gösterilmedi */
    private boolean startPending;
    /** Süren (ya da son) kontrol; bitmeden yenisi başlatılmaz, Stop / Reload sonucunu yok sayar */
    private SwingWorker<List<InventoryObject>, Void> analysis;
    /**
     * Bu döngüde okunan karakter nicki; tam okunana kadar her turda denenir, okununca döngü boyunca tekrar okunmaz.
     * Kazanç ve loglar bu karakterin klasörüne yazılır; nick tam okunmadıkça kazanç kaydedilmez.
     */
    private String nickname = "";
    /** Trouble satırında son gösterilen sorunlar; değişince loglanır (her döngüde bir kez yeniden loglanır) */
    private String lastTrouble = "";
    /**
     * Günlük kartın saatlik drop grafiği. Formda yerini dailyChartPanel tutar; grafik constructor'da içine eklenir
     * (form düzenleyicisi derlenmemiş özel bileşeni yükleyemeyip formdan sildiği için formda standart panel durur).
     */
    private final DailyChart dailyChart = new DailyChart();
    /** Günlük grafiğin alt eksenindeki saat biçimi */
    private static final DateTimeFormatter HOUR_LABEL = DateTimeFormatter.ofPattern("HH:00");
    /** Günlük kartın gösterdiği gün: döngünün başladığı gün (açılışta bugün) */
    private LocalDate day = LocalDate.now();
    /** Günlük kartın verisi; her turdan sonra arka planda karakterin veritabanından okunur, nick ya da gün kaydı yoksa null */
    private volatile DailyEarnings daily;
    /**
     * Haftalık / aylık kartın çubuk grafiği. Formda yerini periodChartPanel tutar (dailyChart ile aynı nedenle).
     */
    private final DropBarChart periodChart = new DropBarChart();
    /**
     * Haftalık / aylık kartın gösterebildiği dönemler; başlığa tıklanınca sıradakine geçilir.
     * Her çubuk bir birimdir (gün, ay): o birimde düşen dropların toplamı. Son çubuk bugünün birimidir.
     * Yeni bir dönem için buraya bir satır eklemek yeterlidir.
     */
    /** Her dönemin açıklamasının sonuna eklenen ortak kullanım notu */
    private static final String PERIOD_HINT =
            " Geçmek için başlığa tıklayın; çubuğun üstüne gelince o gün / ayın sayıları görünür.";

    private enum Period {
        /** Son 7 gün, her gün bir çubuk */
        WEEK("Weekly drops", "Son 7 günün her günü için düşen drop adedi (BUS, MS).", 7, ChronoUnit.DAYS, date -> date, "MMM d"),
        /** Son 6 ay, her ay bir çubuk (ayın toplamı) */
        MONTH("Monthly drops", "Son 6 ayın her ayı için düşen drop adedi (BUS, MS).", 6, ChronoUnit.MONTHS, TemporalAdjusters.firstDayOfMonth(), "MMM yyyy");

        private final String title;
        /** Başlıktaki bilgi simgesinin açıklaması (tooltip) */
        private final String description;
        /** Çubuk sayısı */
        private final int bars;
        /** Bir çubuğun kapsadığı süre */
        private final ChronoUnit unit;
        /** Bir günün ait olduğu çubuğun ilk günü (ay için ayın 1'i) */
        private final TemporalAdjuster barStart;
        /** Çubuğun alt eksendeki ve ipucundaki adı ("Dec 11", "Dec 2026") */
        private final DateTimeFormatter label;

        Period(String title, String description, int bars, ChronoUnit unit, TemporalAdjuster barStart, String label) {
            this.title = title;
            this.description = description;
            this.bars = bars;
            this.unit = unit;
            this.barStart = barStart;
            this.label = DateTimeFormatter.ofPattern(label, Locale.ENGLISH);
        }

        /** Başlığa tıklanınca geçilen dönem (sonuncudan sonra ilkine döner) */
        private Period next() {
            return values()[(ordinal() + 1) % values().length];
        }

        /** Dönemin ilk çubuğunun ilk günü */
        private LocalDate firstDay(LocalDate today) {
            return today.with(barStart).minus(bars - 1, unit);
        }

        /** Tüm dönemlerin en eski günü: veritabanından buradan itibaren okunur, dönem değişince yeniden okunmaz */
        private static LocalDate earliest(LocalDate today) {
            return Arrays.stream(values()).map(period -> period.firstDay(today))
                    .min(LocalDate::compareTo).orElse(today);
        }
    }
    /** Haftalık / aylık kartta gösterilen dönem */
    private Period period = Period.WEEK;
    /**
     * Haftalık / aylık kartın verisi: en uzun dönemin günlük dropları; her turdan sonra arka planda okunur.
     * Nick okunana kadar null (kart boş).
     */
    private volatile Map<LocalDate, Map<InventoryObject.STATUS, Integer>> history;

    /** Details altındaki envanter listesinin içeriği (liste formda, inventoryList) */
    private final DefaultListModel<String> inventoryListModel = new DefaultListModel<>();
    /** Kartın genişliği: formda imagePanel'e verilen preferredSize'ın genişliği (yüksekliği içerikten hesaplanır) */
    private int cardWidth;

    /**
     * Creates new form uidesigntest
     */
    public uidesigntest() {
        initComponents();
        cardWidth = imagePanel.getPreferredSize().width;
        inventoryScroll.setMinimumSize(new Dimension(0, 0)); // Details hareketinde liste 0'dan büyüyebilsin
        // Üst bar pencerenin başlık çubuğu olur; Windows 11 butonları sağ üste,
        // titleButtons panelinin yerine çizilir (sürükleme, Snap ve boyutlandırma çalışır)
        getRootPane().putClientProperty("FlatLaf.fullWindowContent", true);
        titleButtons.putClientProperty("FlatLaf.fullWindowContent.buttonsPlaceholder", "win");
        // Yalnızca küçültme ve kapatma butonları kalsın
        getRootPane().putClientProperty("JRootPane.titleBarShowMaximize", false);
        // Pencere kenarlarından boyutlandırılamaz
        setResizable(false);
        setIconImages(Theme.appIcons()); // pencere ve görev çubuğu simgesi

        dailyChartPanel.add(dailyChart);
        AppLogger.publishTo(apiPublisher); // bundan sonraki hatalar REST API'ye de gider
        apiPublisher.onChange(() -> SwingUtilities.invokeLater(this::showApiRecords));
        // Tablo başlığı formun bileşeni değil (tablo kendisi oluşturur); sıralama olayları burada bağlanır
        apiTable.getTableHeader().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                apiHeaderClicked(evt);
            }
        });
        apiTable.getTableHeader().addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent evt) {
                apiHeaderMoved(evt);
            }
        });
        periodChartPanel.add(periodChart);
        applyTheme();
        resetCard();
        showDaily(); // karakter ilk turda okunur; o zamana kadar günlük ve haftalık / aylık kart boştur
        showPeriod();
        checkModule(active -> { }); // rozet açılışta gerçek durumu göstersin
        hotkeys.listen(Map.of(HotkeyConfig.START, () -> SwingUtilities.invokeLater(this::startByHotkey)));
    }

    /** Başlatma kısayolu: kontrol duruyorsa Start'a basılmış gibi başlatır, sürüyorsa bir şey yapmaz */
    private void startByHotkey() {
        if (!checkTimer.isRunning()) {
            startBtn.doClick();
        }
    }

    /**
     * Uzak sunucuya ulaşılıp ulaşılamadığını arka planda denetler ve üst bardaki rozete yazar.
     *
     * @param then sonuç (modül aktif mi) belli olunca arayüz thread'inde yapılacak iş
     */
    private void checkModule(Consumer<Boolean> then) {
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return apiClient.isReachable();
            }

            @Override
            protected void done() {
                boolean active = resultNow();
                setModuleStatus(active ? ModuleStatus.ACTIVE : ModuleStatus.INACTIVE);
                then.accept(active);
            }
        }.execute();
    }

    /**
     * Modül aktifse kontrolü başlatır; değilse önce yine de başlatılsın mı diye sorar.
     * Denetim sürerken Start'a yeniden basılamaz.
     */
    private void requestStart() {
        startBtn.setEnabled(false);
        checkModule(active -> {
            startBtn.setEnabled(true);
            if (active || ConfirmDialog.ask(this, MODULE_MESSAGE, MODULE_QUESTION, MODULE_TRANSLATION)) {
                startChecking();
            }
        });
    }

    /** Kontrolü hemen bir kez yapar, sonra her {@link #CHECK_INTERVAL_MS} aralığında tekrarlar; buton Stop olur */
    private void startChecking() {
        nickname = ""; // her yeni döngüde nick bir kez yeniden okunur (karakter değişmiş olabilir)
        lastTrouble = ""; // süren sorunlar yeni döngünün logunda da görünsün
        LocalDateTime start = LocalDateTime.now();
        dropTracker.reset(start); // droplar ve kazanılan coin yeni döngüyle sıfırdan sayılır
        day = start.toLocalDate();
        recordingStart = System.currentTimeMillis();
        startPending = true;
        showRecordingTime();
        recordingTimer.start();
        logger.info("Kontrol başladı (her " + CHECK_INTERVAL_MS / 1000 + " saniyede bir)");
        apiPublisher.publish(ApiRecord.started(null, CHECK_INTERVAL_MS / 1000)); // karakter ilk turda okunur
        setRunning(true);
        analyzeInventory();
        checkTimer.start();
    }

    /**
     * Döngünün ilk başarılı turunda başladığını bildirir. Start'a basılınca değil burada gösterilir:
     * ekran görüntüsü alınırken açık olan bildirim oyunun üstünü kapatabilir.
     */
    private void showStarted() {
        if (startPending) {
            startPending = false;
            notifier.inform("Service started", "Checking every " + CHECK_INTERVAL_MS / 1000 + " seconds.");
        }
    }

    /** Kullanıcı Stop ya da Reload'a bastı: döngü sürüyorsa durdurur ve durduğunu bildirir */
    private void stopByUser(StopReason reason) {
        boolean running = checkTimer.isRunning();
        stopChecking(reason);
        if (running) {
            notifier.inform("Service stopped", "Running time: " + elapsedText(elapsedSeconds()));
        }
    }

    /**
     * Tekrarlanan kontrolü durdurur, süren kontrolün sonucunu yok sayar; buton Start olur.
     * Döngü çalışıyorduysa durma nedeni loglanır.
     *
     * @param reason durma nedeni; loga ve REST API'ye yazılır
     */
    private void stopChecking(StopReason reason) {
        if (checkTimer.isRunning()) {
            logger.info("Kontrol durdu: " + reason.getText());
            boolean known = NicknameReader.isComplete(nickname);
            apiPublisher.publish(ApiRecord.stopped(known ? nickname : null, reason));
            DailyEarnings today = daily;
            if (today != null && known) { // günün toplamı REST API'ye gider
                apiPublisher.publish(ApiRecord.daily(nickname, day, today.getCoin(), today.getDrops(),
                        dropsText(today.getDrops())));
            }
        }
        checkTimer.stop();
        recordingTimer.stop(); // sayaç son değerde kalır
        if (analysis != null) {
            analysis.cancel(false);
        }
        setRunning(false);
    }

    /** Start butonu: kontrol sürerken "Stop", dururken "Start service"; gizli simgelerdeki simge de değişir */
    private void setRunning(boolean running) {
        startBtn.setText(running ? "Stop" : "Start service");
        tray.setRunning(running);
    }

    /**
     * Envanter açıksa arka planda analiz edip sonucu karta yazar;
     * kapalıysa uyarı {@link #panelClosed(GamePanel)} ile verilir.
     * Önceki kontrol henüz bitmediyse bu tur atlanır.
     */
    private void analyzeInventory() {
        if (analysis != null && !analysis.isDone()) {
            return;
        }
        analysis = new SwingWorker<List<InventoryObject>, Void>() {
            /** Envanterdeki para; yalnızca envanter açıkken okunur */
            private long gold;
            /** Tur bir uyarıyla durduysa (null döndüyse) durma nedeni; log satırına yazılır */
            private StopReason stopReason;
            /** Karakter nicki; döngüde henüz okunmadıysa bu turda sol üstteki panelden okunur */
            private String name = nickname;

            @Override
            protected List<InventoryObject> doInBackground() throws Exception {
                if (!NicknameReader.isComplete(name)) {
                    name = nicknameReader.read();
                    if (NicknameReader.isComplete(name)) {
                        AppLogger.useCharacter(name); // bundan sonraki loglar karakterin klasörüne
                    }
                }
                if (!panelGuard.requireOpen(GamePanel.INVENTORY)) {
                    stopReason = StopReason.PANEL_CLOSED;
                    return null; // uyarı panelGuard tarafından verildi
                }
                if (!genieGuard.requireActive()) {
                    stopReason = StopReason.GENIE_NOT_ACTIVE;
                    return null; // uyarı genieGuard tarafından verildi
                }
                gold = goldReader.read();
                List<InventoryObject> slots = analyzer.analyze(SlotGrid.INVENTORY_BAG);
                // Droplar ve kazanç burada işlenir: günlük kazanç karakterin veritabanına yazılır, arayüz beklemez
                if (NicknameReader.isComplete(name)) {
                    dropTracker.update(name, InventoryAnalyzer.totals(slots), gold);
                    daily = earnings.findDay(name, day);
                    history = earnings.findDrops(name, Period.earliest(day), day);
                }
                return slots;
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return; // Stop ya da Reload'a basıldı
                }
                toFront();
                try {
                    List<InventoryObject> slots = get();
                    nickname = name;
                    showNickname();
                    if (slots != null) {
                        showStarted(); // envanterde sorun varsa onun bildirimi bunun yerine geçer
                        showInventory(SlotGrid.INVENTORY_BAG, slots, gold);
                        showDaily();
                        showPeriod();
                    } else {
                        stopChecking(stopReason); // Stopped ve uyarı kalır, döngü durur
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    logger.error(cause); // hata kodu ve log seviyesi hatanın türünden gelir
                    showStopped("An error occurred, service stopped", cause.getMessage());
                    stopChecking(StopReason.ERROR); // hata her turda tekrar açılmasın
                    JOptionPane.showMessageDialog(uidesigntest.this, cause.getMessage(),
                            "Capture error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        analysis.execute();
    }

    /**
     * Panel kapalı uyarısı: kart Stopped (hata) durumuna geçer, uyarı Details listesinin en üstüne yazılır.
     * Karttaki son değerler silinmez; durmadan önceki bilgiler görünmeye devam eder.
     * Arka plandan çağrıldığı için gösterim arayüz thread'ine aktarılır.
     */
    @Override
    public void panelClosed(GamePanel panel) {
        logger.error(ErrorType.PANEL_CLOSED, panel.name() + " kapalı; oyunda '" + panel.getHotkey() + "' tuşuyla açılmalı");
        SwingUtilities.invokeLater(() -> {
            showStopped("Inventory is closed, service stopped",
                    "Open it in the game with the '" + panel.getHotkey() + "' key, then start again.");
        });
    }

    /**
     * Genie çalışmıyor uyarısı: envanter kapalı uyarısı gibi kart Stopped olur, neden Details'e yazılır.
     * Arka plandan çağrıldığı için gösterim arayüz thread'ine aktarılır.
     */
    @Override
    public void genieNotActive(GenieState state) {
        boolean stopped = state == GenieState.INACTIVE;
        logger.error(ErrorType.GENIE_NOT_ACTIVE, stopped
                ? "Genie durmuş; oyunda Knight Genie panelinden başlatılmalı"
                : "Genie düğmesi ekranda bulunamadı; Knight Genie paneli açık ve görünür olmalı");
        SwingUtilities.invokeLater(() -> {
            showStopped(stopped ? "Genie has stopped, service stopped" : "Genie not found, service stopped",
                    stopped ? "Start Genie in the game, then start again."
                            : "Keep the Genie panel visible, then start again.");
        });
    }

    /**
     * Bildirimdeki Open: oyunu arka planda öne getirir (pencerenin açılması beklenir) ve bildirimi kapatır;
     * getirilemezse nedeni loglanır ve bildirimde gösterilir.
     */
    private void openGame() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                capture.focus();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    notifier.clear();
                } catch (Exception ex) {
                    ErrorLog log = logger.error(ex.getCause() != null ? ex.getCause() : ex);
                    notifier.show("Could not bring the game to front", log.getDetail(), ErrorSeverity.ERROR);
                }
            }
        }.execute();
    }

    /**
     * Analiz sonucunu karta yazar: döngüde kazanılan coin, sorunlar (Trouble; değişince loglanır), Bus, MS, son drop;
     * Details altında en üstte envanterdeki tüm coin, ardından her slot.
     */
    private void showInventory(SlotGrid grid, List<InventoryObject> slots, long gold) {
        Map<InventoryObject.STATUS, Integer> totals = InventoryAnalyzer.totals(slots);

        coinLbl.setText(String.format("%,d", dropTracker.getEarnedGold())); // döngü başladığından beri kazanılan
        Drop lastDrop = dropTracker.lastDrop();
        if (lastDrop != null) {
            lastDropLbl.setText(lastDrop.getType().getDisplayName() + " " + lastDrop.getTime().format(DROP_TIME));
        }
        // Sorunlar ("WOLF 30" gibi): tamamı loga ve ipucuna yazılır; kartta yer dar olduğu için ilki ve kalan sayısı
        List<String> troubles = InventoryAnalyzer.troubles(slots, TroubleConfig.LIMITS).entrySet().stream()
                .map(entry -> entry.getKey().getDisplayName() + " " + entry.getValue())
                .toList();
        String trouble = String.join(", ", troubles);
        if (!trouble.isEmpty() && !trouble.equals(lastTrouble)) {
            logger.error(ErrorType.INVENTORY_TROUBLE, trouble);
            notifier.show("Inventory trouble", trouble, ErrorSeverity.WARNING);
        }
        lastTrouble = trouble;
        materialLbl.setText(troubles.isEmpty() ? EMPTY_VALUE
                : troubles.get(0) + (troubles.size() > 1 ? " +" + (troubles.size() - 1) : ""));
        materialLbl.setToolTipText(troubles.isEmpty() ? null : trouble);
        busLbl.setText(countText(totals.getOrDefault(InventoryObject.STATUS.BUS, 0)));
        msLbl.setText(countText(totals.getOrDefault(InventoryObject.STATUS.MS, 0)));

        inventoryListModel.clear();
        inventoryListModel.addElement("Coin: " + (gold == GoldReader.UNREADABLE ? "?" : String.format("%,d", gold))); // envanterdeki tüm coin
        for (int i = 0; i < slots.size(); i++) {
            inventoryListModel.addElement(String.format("Slot %d (%d, %d): %s",
                    i + 1, grid.rowOf(i) + 1, grid.columnOf(i) + 1, describe(slots.get(i))));
        }
        setStatus(CardStatus.READY);
    }

    /** Döngüde okunan nicki Name satırına yazar; henüz okunamadıysa yer tutucu görünür */
    private void showNickname() {
        nameLbl.setText(nickname.isEmpty() ? NAME_PLACEHOLDER : nickname);
    }

    /** Kartı ilk haline döndürür: Pending, değerler boş, Details kapalı */
    private void resetCard() {
        setStatus(CardStatus.PENDING);
        nameLbl.setText(NAME_PLACEHOLDER);
        for (JLabel value : new JLabel[]{coinLbl, materialLbl, busLbl, msLbl, lastDropLbl}) {
            value.setText(EMPTY_VALUE);
        }
        inventoryListModel.clear();
        showDetails(false);
    }

    /** Üst bardaki modülün durumları ve simgeleri: uzak sunucuya ulaşılabiliyorsa aktif */
    private enum ModuleStatus {
        ACTIVE("Connected", LineIcon.Shape.WIFI),
        INACTIVE("Unable to connect to the remote server", LineIcon.Shape.WIFI_OFF);

        private final String text;
        private final LineIcon.Shape icon;

        ModuleStatus(String text, LineIcon.Shape icon) {
            this.text = text;
            this.icon = icon;
        }
    }

    /** Üst bardaki modül simgesini verilen duruma geçirir; açıklaması üstüne gelince görünür */
    private void setModuleStatus(ModuleStatus status) {
        upperlblstatus.setIcon(new LineIcon(status.icon, Theme.TEXT_PRIMARY, Theme.MODULE_ICON_SIZE));
        upperlblstatus.setToolTipText(status.text);
    }

    /**
     * Kartın durum rozetindeki durumlar ve temadaki renkleri.
     * Yeni bir durum için buraya bir satır eklemek yeterlidir.
     */
    private enum CardStatus {
        /** Henüz okunmadı (ilk hal, Reload sonrası) */
        PENDING("Pending", Theme.WARNING_BG, Theme.WARNING_FG, Theme.WARNING_DOT),
        /** Envanter okundu, değerler güncel */
        READY("Ready", Theme.SUCCESS_BG, Theme.SUCCESS_FG, Theme.SUCCESS_DOT),
        /** Döngü sırasında okuma yapılamadı (ör. envanter kapalı); hata durumu */
        STOPPED("Stopped", Theme.FAILED_BG, Theme.FAILED_FG, Theme.FAILED_DOT);

        private final String text;
        private final Color background;
        private final Color foreground;
        private final Color dot;

        CardStatus(String text, Color background, Color foreground, Color dot) {
            this.text = text;
            this.background = background;
            this.foreground = foreground;
            this.dot = dot;
        }
    }

    /** Durum rozetini verilen duruma getirir; Name'in solundaki nokta da aynı renkte olur */
    private void setStatus(CardStatus status) {
        statusLbl.setText(status.text);
        Theme.styleBadge(statusLbl, status.background, status.foreground);
        Theme.addStatusDot(nameLbl, status.dot);
    }

    /**
     * Döngü bir hatayla durdu: kart Stopped olur, sayaç durup "recorded" ile geçen süreyi gösterir,
     * Details listesinde yalnızca durma nedeni kalır (coin ve slot satırları kaldırılır) ve liste açılır.
     * Aynı satırlar sağ alttaki bildirimde de gösterilir.
     * Karttaki son değerler silinmez; durmadan önceki bilgiler görünmeye devam eder.
     *
     * @param reason ne olduğu, kısa (bildirimde kalın satır)
     * @param detail ayrıntı ya da kullanıcının yapması gereken
     */
    private void showStopped(String reason, String detail) {
        recordingTimer.stop();
        elapsed = elapsedText(elapsedSeconds());
        recordingLbl.setText(RECORDED_TEXT + elapsed);
        setStatus(CardStatus.STOPPED);
        inventoryListModel.clear();
        inventoryListModel.addElement(reason);
        inventoryListModel.addElement(detail);
        showDetails(true);
        notifier.show(reason, detail, ErrorSeverity.ERROR);
    }

    /**
     * Details altındaki envanter listesini açar / kapatır.
     * Kartın genişliği formdaki değerde kalır. Yüksekliği, liste kapalıyken içeriğin yüksekliğidir;
     * liste açılınca kart {@link #DETAILS_HEIGHT} kadar uzar ve liste bu alanı doldurur.
     * Pencere ekrandayken kart yeni yüksekliğine yumuşakça kayar ({@link Theme#animate}); liste hareket boyunca
     * görünür kalır, kapanınca sonunda gizlenir.
     */
    private void showDetails(boolean visible) {
        detailsOpen = visible;
        inventoryScroll.setVisible(false);
        int closedHeight = imagePanel.getLayout().preferredLayoutSize(imagePanel).height;
        int targetHeight = closedHeight + (visible ? DETAILS_HEIGHT : 0);
        // Gönderim kartı en az kapalı kartın boyundadır; altındaki haftalık / aylık kart bu yüzden kart uzayınca kaymaz
        apiCardMinHeight = closedHeight;
        fitApiCard();
        inventoryScroll.setVisible(true);
        detailsLbl.setText((visible ? "▼" : "►") + " Details");
        if (detailsAnimation != null) {
            detailsAnimation.stop();
        }
        Runnable done = () -> inventoryScroll.setVisible(visible);
        if (isShowing()) {
            detailsAnimation = Theme.animate(imagePanel.getHeight(), targetHeight, this::setCardHeight, done);
        } else {
            setCardHeight(targetHeight);
            done.run();
        }
    }

    /** Kartın yüksekliğini değiştirir; altındaki günlük kart da birlikte kayar */
    private void setCardHeight(int height) {
        imagePanel.setPreferredSize(new Dimension(cardWidth, height));
        // Yalnız yerleşim yenilenir: boyu / yeri değişen kartlar kendi eski ve yeni alanlarını yeniden çizer.
        // Bütün pencere yeniden çizilmez; sağdaki kartlar (ör. gönderim tablosu) her karede çizilirse animasyon takılır.
        contentPanel.revalidate();
    }

    /**
     * Günlük kart: üstte gün içinde düşen droplar ("1 MS 2 BUS"), altında günün ilk Start saatinden
     * şu ana kadar saat başına düşen drop adedinin grafiği. Gün kaydı yoksa grafik boş kalır.
     */
    private void showDaily() {
        DailyEarnings today = daily;
        if (today == null) {
            dailyDropsLbl.setText(EMPTY_VALUE);
            dailyChart.update(List.of(), List.of());
            return;
        }
        dailyDropsLbl.setText(dropsText(today.getDrops()));

        List<Integer> counts = today.hourlyDropCounts(LocalDateTime.now());
        List<String> hours = new ArrayList<>();
        for (int i = 0; i < counts.size(); i++) {
            hours.add(today.firstHour().plusHours(i).format(HOUR_LABEL));
        }
        dailyChart.update(counts, hours);
    }

    /**
     * Haftalık / aylık kart: üstte dönemde düşen droplar ("3 MS 10 BUS"), altında dönemin her birimi (gün, ay)
     * için bir çubuk (o birimdeki toplam drop adedi). Çubuğun üstüne gelince o birimin MS ve BUS sayısı görünür.
     */
    /**
     * Gönderim tablosu: REST API'ye gönderilen kayıtların seçili sayfası (en yenisi üstte).
     * Prev daha yeni, Next daha eski kayıtlara geçer; sayfa sayısı değişince sayfa sınırda tutulur.
     */
    private void showApiRecords() {
        List<ApiRecord> records = apiModel.sort(apiPublisher.records());
        int pages = Math.max(1, (records.size() + apiPageSize - 1) / apiPageSize);
        apiPage = Math.max(0, Math.min(apiPage, pages - 1));
        int from = apiPage * apiPageSize;
        apiModel.setRows(records.subList(from, Math.min(from + apiPageSize, records.size())));
        prevBtn.setEnabled(apiPage > 0);
        nextBtn.setEnabled(apiPage < pages - 1);
    }

    /**
     * Gönderim kartının boyu: tablo {@link #API_VISIBLE_ROWS} satırı kaydırmadan gösterir, sayfadaki fazlası tablonun
     * kaydırma çubuğuyla görülür. Kart en az ana kartın kapalı boyundadır.
     */
    private void fitApiCard() {
        int tableHeight = apiTable.getTableHeader().getPreferredSize().height + API_VISIBLE_ROWS * apiTable.getRowHeight();
        // En küçük boy olarak verilir: formdaki tasarım boyu (NetBeans'in yazdığı sabit) bundan küçükse geçersiz kalır
        apiScroll.setMinimumSize(new Dimension(0, tableHeight));
        apiPanel.setPreferredSize(null); // boy, formdaki düzenden (tablo + sayfa butonları) yeniden hesaplanır
        int height = Math.max(apiCardMinHeight, apiPanel.getPreferredSize().height);
        apiPanel.setPreferredSize(new Dimension(apiPanel.getPreferredSize().width, height));
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * Sıralanabilen sütunun başlığındaki ok: sırasızken ⇅, artanda ↑, azalanda ↓; hepsi başlık yazısıyla aynı soluk renkte.
     * Sıralanmayan sütunda ok yoktur.
     */
    private Icon sortIcon(int column) {
        if (!ApiRecordTableModel.Column.values()[column].isSortable()) {
            return null;
        }
        return switch (apiModel.sortOrder(column)) {
            case ASCENDING -> new LineIcon(LineIcon.Shape.SORT_UP, Theme.TEXT_SECONDARY, Theme.SORT_ICON_SIZE);
            case DESCENDING -> new LineIcon(LineIcon.Shape.SORT_DOWN, Theme.TEXT_SECONDARY, Theme.SORT_ICON_SIZE);
            case UNSORTED -> new LineIcon(LineIcon.Shape.SORT, Theme.TEXT_SECONDARY, Theme.SORT_ICON_SIZE);
        };
    }

    /** Sıralanabilen sütunun başlığına basılınca tablo o sütuna göre sıralanır ve ilk sayfaya dönülür */
    private void apiHeaderClicked(java.awt.event.MouseEvent evt) {
        int column = apiTable.columnAtPoint(evt.getPoint());
        if (column < 0 || !ApiRecordTableModel.Column.values()[column].isSortable()) {
            return;
        }
        apiModel.toggleSort(column);
        apiPage = 0;
        showApiRecords();
        apiTable.getTableHeader().repaint();
    }

    /** Sıralanabilen sütunun başlığında el imleci görünür; başlığın rengi değişmez */
    private void apiHeaderMoved(java.awt.event.MouseEvent evt) {
        int column = apiTable.columnAtPoint(evt.getPoint());
        boolean sortable = column >= 0 && ApiRecordTableModel.Column.values()[column].isSortable();
        apiTable.getTableHeader().setCursor(sortable ? Theme.HAND_CURSOR : Cursor.getDefaultCursor());
    }

    /** "rows" yazısı yalnız seçili sayfa boyutunun yanında durur: "10 rows  15" → "10  15 rows" */
    private void showRowsLabels() {
        for (AbstractButton button : new AbstractButton[]{rows10Btn, rows15Btn}) {
            String size = button.getText().replaceAll("\\D", "");
            button.setText(button.isSelected() ? size + " rows" : size);
        }
    }

    /**
     * Tablo hücrelerinin bileşenlerini bir kez oluşturur; hücreler her çizimde bunları yeniden kullanır.
     * Tablo pencere her yeniden çizildiğinde (ör. Details açılırken her karede) çizildiği için hücre başına yeni
     * bileşen ve stil oluşturmak animasyonu takıldırır.
     */
    private void createTableCells() {
        categoryLabel.setFont(Theme.FONT_TABLE);
        categoryLabel.setIconTextGap(Theme.INFO_ICON_GAP);
        for (SendStatus status : SendStatus.values()) {
            JLabel badge = new JLabel();
            SendStatusBadge.style(badge, status);
            badge.setFont(Theme.FONT_TABLE_BADGE);
            statusBadges.put(status, badge);
            statusCells.put(status, tableCell(badge));
        }
        JButton logs = new JButton("Logs"); // tablo modelinde Logs sütununun değeri
        Theme.styleButton(logs);
        logs.setIcon(Theme.linkIcon(Theme.TEXT_PRIMARY, Theme.LINK_ICON_SIZE));
        logs.setIconTextGap(Theme.INFO_ICON_GAP);
        logsCell = tableCell(logs);
    }

    private Component categoryCell(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
        ApiCategory category = apiModel.recordAt(row).getCategory();
        Color color = ApiRecordTableModel.categoryColor(category);
        categoryLabel.setText(String.valueOf(value));
        categoryLabel.setIcon(new LineIcon(ApiRecordTableModel.categoryIcon(category), color, Theme.TABLE_ICON_SIZE));
        categoryLabel.setForeground(color);
        return categoryLabel;
    }

    /** Status sütunu: gönderim durumunun rozeti; üstüne gelince sunucunun yanıtı (ör. "HTTP 200") görünür */
    private Component statusCell(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
        SendStatus status = (SendStatus) value;
        statusBadges.get(status).setToolTipText(apiModel.recordAt(row).getResponse());
        return statusCells.get(status);
    }

    /** Logs sütunu: tıklanınca satırın gönderilen verisini açan buton (tıklama apiTableMouseClicked'te) */
    private Component logsCell(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
        return logsCell;
    }

    /** Tablo hücresine konan bileşeni dikeyde ortalar, solda tutar */
    private static JPanel tableCell(JComponent content) {
        JPanel cell = new JPanel(new GridBagLayout());
        cell.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.weightx = 1;
        constraints.anchor = GridBagConstraints.WEST;
        cell.add(content, constraints);
        return cell;
    }

    /** Kaydın REST API'ye gönderilen verisini ve gönderim sonucunu kart görünümlü pencerede gösterir */
    private void showPayload(ApiRecord record) {
        new PayloadDialog(this, record).setVisible(true);
    }

    private void showPeriod() {
        periodTitleLbl.setText(period.title);
        Theme.addInfoIcon(periodTitleLbl, period.description + PERIOD_HINT);
        Map<LocalDate, Map<InventoryObject.STATUS, Integer>> days = history;
        if (days == null) {
            periodDropsLbl.setText(EMPTY_VALUE);
            periodChart.update(List.of(), List.of(), List.of());
            return;
        }
        Map<InventoryObject.STATUS, Integer> total = new EnumMap<>(InventoryObject.STATUS.class);
        List<Integer> counts = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        List<String> tips = new ArrayList<>();
        for (LocalDate start = period.firstDay(day); !start.isAfter(day); start = start.plus(1, period.unit)) {
            LocalDate end = start.plus(1, period.unit); // çubuğun bittiği gün (hariç)
            Map<InventoryObject.STATUS, Integer> drops = new EnumMap<>(InventoryObject.STATUS.class);
            for (Map.Entry<LocalDate, Map<InventoryObject.STATUS, Integer>> date : days.entrySet()) {
                if (!date.getKey().isBefore(start) && date.getKey().isBefore(end)) {
                    date.getValue().forEach((item, count) -> drops.merge(item, count, Integer::sum));
                }
            }
            int count = 0;
            for (InventoryObject.STATUS item : DROPS) {
                count += drops.getOrDefault(item, 0);
                total.merge(item, drops.getOrDefault(item, 0), Integer::sum);
            }
            counts.add(count);
            labels.add(start.format(period.label));
            tips.add(start.format(period.label) + ": " + dropsText(drops));
        }
        periodDropsLbl.setText(dropsText(total));
        periodChart.update(counts, labels, tips);
    }

    /** İzlenen dropların adetleri, {@link #DROPS} sırasıyla: "1 MS 2 BUS" (düşmeyen eşya 0) */
    private static String dropsText(Map<InventoryObject.STATUS, Integer> drops) {
        StringBuilder text = new StringBuilder();
        for (InventoryObject.STATUS item : DROPS) {
            text.append(drops.getOrDefault(item, 0)).append(' ').append(item).append(' ');
        }
        return text.toString().trim();
    }

    /** "recording for" satırına döngünün başından beri geçen süreyi yazar */
    private void showRecordingTime() {
        elapsed = elapsedText(elapsedSeconds());
        recordingLbl.setText(RECORDING_TEXT + elapsed);
    }

    /** Gizli simgelerdeki simgenin üstüne gelince çıkan yazı: geçen süre ve bu sürede düşen bus ve ms */
    private String summary() {
        if (elapsed.equals(EMPTY_VALUE)) {
            return getTitle(); // döngü hiç başlamadı ya da Reload'a basıldı
        }
        return "Elapsed: " + elapsed
                + "\nBus: " + dropTracker.countOf(InventoryObject.STATUS.BUS)
                + "\nMS: " + dropTracker.countOf(InventoryObject.STATUS.MS);
    }

    /** Döngünün başından beri geçen saniye */
    private long elapsedSeconds() {
        return (System.currentTimeMillis() - recordingStart) / 1000;
    }

    /** Süreyi okunur yazar: 45 sec, 1 min 1 sec, 1 h 2 min 3 sec */
    private static String elapsedText(long seconds) {
        long hours = seconds / 3600;
        long minutes = seconds % 3600 / 60;
        long secs = seconds % 60;
        if (hours > 0) {
            return hours + " h " + minutes + " min " + secs + " sec";
        }
        if (minutes > 0) {
            return minutes + " min " + secs + " sec";
        }
        return secs + " sec";
    }

    private static String countText(int count) {
        return count == SlotCountReader.UNREADABLE ? "?" : String.valueOf(count);
    }

    /** space: boş, item: tanınmayan eşya, diğerleri: "BUS x7" gibi eşya adı ve adedi */
    private static String describe(InventoryObject slot) {
        switch (slot.getStatus()) {
            case BLANK:
                return "space";
            case ITEM:
                return "item";
            default:
                String count = slot.getCount() == SlotCountReader.UNREADABLE ? "?" : String.valueOf(slot.getCount());
                return slot.getName() + " x" + count;
        }
    }

    /** Renk ve yazı tipleri view.theme.Theme sınıfından gelir. */
    private void applyTheme() {
        Theme.styleHeader(jPanel1);
        Theme.styleAppTitle(upperlblfirst);
        Theme.styleSecondary(upperlblsecond);
        setModuleStatus(ModuleStatus.INACTIVE); // denetim bitene kadar

        // imagePanel kartı
        Theme.styleCard(imagePanel);
        nameLbl.setFont(Theme.FONT_METRIC);
        Theme.styleSecondary(recordingLbl);
        for (JLabel key : new JLabel[]{coinKeyLbl, materialKeyLbl, busKeyLbl, msKeyLbl, lastDropKeyLbl}) {
            Theme.styleSecondary(key);
        }
        detailsLbl.setForeground(Theme.LINK);
        detailsLbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Theme.styleCardList(inventoryList, inventoryScroll);
        Theme.stylePrimaryButton(startBtn);
        Theme.styleSecondaryButton(reloadBtn);
        materialLbl.setForeground(Theme.WARNING_FG);
        materialLbl.setFont(Theme.FONT_FACE_BOLD.deriveFont(Theme.FONT_BODY.getSize2D()));

        // Günlük kart
        Theme.styleHeaderCard(dailyPanel);
        Theme.styleSecondary(dailyTitleLbl);
        Theme.addInfoIcon(dailyTitleLbl, "Günün ilk başlangıç saatinden itibaren şu ana kadar saat başına düşen drop adedi (BUS, MS)");
        dailyDropsLbl.setFont(Theme.FONT_METRIC);
        Theme.styleWindowScroll(contentScroll);
        Theme.styleTableCard(apiPanel);
        Theme.styleCardTable(apiTable, apiScroll, index -> {
            LineIcon.Shape icon = ApiRecordTableModel.Column.values()[index].getIcon();
            return icon == null ? null : new LineIcon(icon, Theme.TEXT_SECONDARY, Theme.TABLE_ICON_SIZE);
        }, this::sortIcon);
        for (ApiRecordTableModel.Column column : ApiRecordTableModel.Column.values()) {
            apiTable.getColumnModel().getColumn(column.ordinal()).setPreferredWidth(column.getWidth());
        }
        createTableCells();
        apiTable.getColumnModel().getColumn(ApiRecordTableModel.Column.CATEGORY.ordinal()).setCellRenderer(this::categoryCell);
        apiTable.getColumnModel().getColumn(ApiRecordTableModel.Column.STATUS.ordinal()).setCellRenderer(this::statusCell);
        apiTable.getColumnModel().getColumn(ApiRecordTableModel.Column.LOGS.ordinal()).setCellRenderer(this::logsCell);
        for (AbstractButton button : new AbstractButton[]{prevBtn, nextBtn}) {
            Theme.styleButton(button);
            button.setFont(Theme.FONT_SMALL);
        }
        for (AbstractButton button : new AbstractButton[]{rows10Btn, rows15Btn}) {
            Theme.styleSegment(button);
        }
        showApiRecords();
        Theme.styleHeaderCard(periodPanel);
        Theme.styleSecondary(periodTitleLbl);
        periodTitleLbl.setCursor(Theme.HAND_CURSOR);
        periodDropsLbl.setFont(Theme.FONT_METRIC);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        rowsGroup = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        upperlblfirst = new javax.swing.JLabel();
        upperlblsecond = new javax.swing.JLabel();
        upperlblstatus = new javax.swing.JLabel();
        titleButtons = new javax.swing.JPanel();
        contentScroll = new javax.swing.JScrollPane();
        contentPanel = new javax.swing.JPanel();
        imagePanel = new javax.swing.JPanel();
        nameLbl = new javax.swing.JLabel();
        statusLbl = new javax.swing.JLabel();
        recordingLbl = new javax.swing.JLabel();
        coinKeyLbl = new javax.swing.JLabel();
        coinLbl = new javax.swing.JLabel();
        materialKeyLbl = new javax.swing.JLabel();
        materialLbl = new javax.swing.JLabel();
        busKeyLbl = new javax.swing.JLabel();
        busLbl = new javax.swing.JLabel();
        msKeyLbl = new javax.swing.JLabel();
        msLbl = new javax.swing.JLabel();
        lastDropKeyLbl = new javax.swing.JLabel();
        lastDropLbl = new javax.swing.JLabel();
        detailsLbl = new javax.swing.JLabel();
        inventoryScroll = new javax.swing.JScrollPane();
        inventoryList = new javax.swing.JList<>();
        startBtn = new javax.swing.JButton();
        reloadBtn = new javax.swing.JButton();
        dailyPanel = new javax.swing.JPanel();
        dailyTitleLbl = new javax.swing.JLabel();
        dailyDropsLbl = new javax.swing.JLabel();
        dailyChartPanel = new javax.swing.JPanel();
        apiPanel = new javax.swing.JPanel();
        apiScroll = new javax.swing.JScrollPane();
        apiTable = new javax.swing.JTable();
        prevBtn = new javax.swing.JButton();
        nextBtn = new javax.swing.JButton();
        rows10Btn = new javax.swing.JToggleButton();
        rows15Btn = new javax.swing.JToggleButton();
        periodPanel = new javax.swing.JPanel();
        periodTitleLbl = new javax.swing.JLabel();
        periodDropsLbl = new javax.swing.JLabel();
        periodChartPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1010, 700));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        jPanel1.setPreferredSize(new java.awt.Dimension(1000, 50));

        upperlblfirst.setText("Game Image Analysis");

        upperlblsecond.setText("image-analysis v0.1.0");

        titleButtons.setOpaque(false);

        javax.swing.GroupLayout titleButtonsLayout = new javax.swing.GroupLayout(titleButtons);
        titleButtons.setLayout(titleButtonsLayout);
        titleButtonsLayout.setHorizontalGroup(
            titleButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 138, Short.MAX_VALUE)
        );
        titleButtonsLayout.setVerticalGroup(
            titleButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 32, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(upperlblfirst)
                .addGap(10, 10, 10)
                .addComponent(upperlblsecond)
                .addGap(10, 10, 10)
                .addComponent(upperlblstatus)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 504, Short.MAX_VALUE)
                .addComponent(titleButtons, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(titleButtons, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(upperlblfirst)
                                .addComponent(upperlblsecond))
                            .addComponent(upperlblstatus))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        contentScroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        imagePanel.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        imagePanel.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        imagePanel.setPreferredSize(new java.awt.Dimension(350, 299));

        nameLbl.setText("Name");

        statusLbl.setText("Pending");

        recordingLbl.setText("recording for -");

        coinKeyLbl.setText("Coin");

        coinLbl.setText("-");

        materialKeyLbl.setText("Trouble");

        materialLbl.setText("-");

        busKeyLbl.setText("Bus");

        busLbl.setText("-");

        msKeyLbl.setText("MS");

        msLbl.setText("-");

        lastDropKeyLbl.setText("Son drop");

        lastDropLbl.setText("-");

        detailsLbl.setText("► Details");
        detailsLbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                detailsLblMouseClicked(evt);
            }
        });

        inventoryList.setModel(inventoryListModel);
        inventoryScroll.setViewportView(inventoryList);

        startBtn.setText("Start service");
        startBtn.addActionListener(this::startBtnActionPerformed);

        reloadBtn.setText("Reload");
        reloadBtn.addActionListener(this::reloadBtnActionPerformed);

        javax.swing.GroupLayout imagePanelLayout = new javax.swing.GroupLayout(imagePanel);
        imagePanel.setLayout(imagePanelLayout);
        imagePanelLayout.setHorizontalGroup(
            imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(imagePanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(imagePanelLayout.createSequentialGroup()
                        .addComponent(nameLbl)
                        .addGap(8, 8, 8)
                        .addComponent(statusLbl))
                    .addComponent(recordingLbl)
                    .addGroup(imagePanelLayout.createSequentialGroup()
                        .addGroup(imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(coinKeyLbl)
                            .addComponent(materialKeyLbl)
                            .addComponent(busKeyLbl)
                            .addComponent(msKeyLbl)
                            .addComponent(lastDropKeyLbl))
                        .addGap(20, 20, 20)
                        .addGroup(imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(coinLbl)
                            .addComponent(materialLbl)
                            .addComponent(busLbl)
                            .addComponent(msLbl)
                            .addComponent(lastDropLbl)))
                    .addComponent(detailsLbl)
                    .addComponent(inventoryScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                    .addGroup(imagePanelLayout.createSequentialGroup()
                        .addComponent(startBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(reloadBtn)))
                .addGap(12, 12, 12))
        );
        imagePanelLayout.setVerticalGroup(
            imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(imagePanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nameLbl)
                    .addComponent(statusLbl))
                .addGap(4, 4, 4)
                .addComponent(recordingLbl)
                .addGap(16, 16, 16)
                .addGroup(imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(coinKeyLbl)
                    .addComponent(coinLbl))
                .addGap(6, 6, 6)
                .addGroup(imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(materialKeyLbl)
                    .addComponent(materialLbl))
                .addGap(6, 6, 6)
                .addGroup(imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(busKeyLbl)
                    .addComponent(busLbl))
                .addGap(6, 6, 6)
                .addGroup(imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(msKeyLbl)
                    .addComponent(msLbl))
                .addGap(16, 16, 16)
                .addGroup(imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lastDropKeyLbl)
                    .addComponent(lastDropLbl))
                .addGap(16, 16, 16)
                .addComponent(detailsLbl)
                .addGap(6, 6, 6)
                .addComponent(inventoryScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 15, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addGroup(imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(startBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(reloadBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12))
        );

        dailyPanel.setPreferredSize(new java.awt.Dimension(350, 185));

        dailyTitleLbl.setText("Daily drops");

        dailyDropsLbl.setText("-");

        dailyChartPanel.setOpaque(false);
        dailyChartPanel.setLayout(new java.awt.BorderLayout());

        javax.swing.GroupLayout dailyPanelLayout = new javax.swing.GroupLayout(dailyPanel);
        dailyPanel.setLayout(dailyPanelLayout);
        dailyPanelLayout.setHorizontalGroup(
            dailyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dailyPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(dailyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dailyTitleLbl)
                    .addComponent(dailyDropsLbl)
                    .addComponent(dailyChartPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 334, Short.MAX_VALUE))
                .addGap(8, 8, 8))
        );
        dailyPanelLayout.setVerticalGroup(
            dailyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dailyPanelLayout.createSequentialGroup()
                .addGap(2, 2, 2)
                .addComponent(dailyTitleLbl)
                .addGap(19, 19, 19)
                .addComponent(dailyDropsLbl)
                .addGap(6, 6, 6)
                .addComponent(dailyChartPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 126, Short.MAX_VALUE))
        );

        apiPanel.setPreferredSize(new java.awt.Dimension(560, 299));

        apiScroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        apiTable.setModel(apiModel);
        apiTable.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseMoved(java.awt.event.MouseEvent evt) {
                apiTableMouseMoved(evt);
            }
        });
        apiTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                apiTableMouseClicked(evt);
            }
        });
        apiScroll.setViewportView(apiTable);

        prevBtn.setText("‹ Prev");
        prevBtn.addActionListener(this::prevBtnActionPerformed);

        nextBtn.setText("Next ›");
        nextBtn.addActionListener(this::nextBtnActionPerformed);

        rowsGroup.add(rows10Btn);
        rows10Btn.setSelected(true);
        rows10Btn.setText("10 rows");
        rows10Btn.addActionListener(this::rowsBtnActionPerformed);

        rowsGroup.add(rows15Btn);
        rows15Btn.setText("15");
        rows15Btn.addActionListener(this::rowsBtnActionPerformed);

        javax.swing.GroupLayout apiPanelLayout = new javax.swing.GroupLayout(apiPanel);
        apiPanel.setLayout(apiPanelLayout);
        apiPanelLayout.setHorizontalGroup(
            apiPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(apiScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 560, Short.MAX_VALUE)
            .addGroup(apiPanelLayout.createSequentialGroup()
                .addComponent(prevBtn)
                .addGap(4, 4, 4)
                .addComponent(nextBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(rows10Btn)
                .addGap(2, 2, 2)
                .addComponent(rows15Btn))
        );
        apiPanelLayout.setVerticalGroup(
            apiPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(apiPanelLayout.createSequentialGroup()
                .addComponent(apiScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 269, Short.MAX_VALUE)
                .addGap(7, 7, 7)
                .addGroup(apiPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(prevBtn)
                    .addComponent(nextBtn)
                    .addComponent(rows10Btn)
                    .addComponent(rows15Btn)))
        );

        periodPanel.setPreferredSize(new java.awt.Dimension(560, 185));

        periodTitleLbl.setText("Weekly drops");
        periodTitleLbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                periodTitleLblMouseClicked(evt);
            }
        });

        periodDropsLbl.setText("-");

        periodChartPanel.setOpaque(false);
        periodChartPanel.setLayout(new java.awt.BorderLayout());

        javax.swing.GroupLayout periodPanelLayout = new javax.swing.GroupLayout(periodPanel);
        periodPanel.setLayout(periodPanelLayout);
        periodPanelLayout.setHorizontalGroup(
            periodPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(periodPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(periodPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(periodTitleLbl)
                    .addComponent(periodDropsLbl)
                    .addComponent(periodChartPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(8, 8, 8))
        );
        periodPanelLayout.setVerticalGroup(
            periodPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(periodPanelLayout.createSequentialGroup()
                .addGap(2, 2, 2)
                .addComponent(periodTitleLbl)
                .addGap(19, 19, 19)
                .addComponent(periodDropsLbl)
                .addGap(6, 6, 6)
                .addComponent(periodChartPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 126, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout contentPanelLayout = new javax.swing.GroupLayout(contentPanel);
        contentPanel.setLayout(contentPanelLayout);
        contentPanelLayout.setHorizontalGroup(
            contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(contentPanelLayout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(imagePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(contentPanelLayout.createSequentialGroup()
                        .addComponent(dailyPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(apiPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(periodPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        contentPanelLayout.setVerticalGroup(
            contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(contentPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(contentPanelLayout.createSequentialGroup()
                        .addComponent(imagePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(dailyPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(contentPanelLayout.createSequentialGroup()
                        .addComponent(apiPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(periodPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        contentScroll.setViewportView(contentPanel);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(contentScroll)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(contentScroll))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        // Gizli simgelerdeki Exit de buraya gelir
        if (!checkTimer.isRunning() || ConfirmDialog.ask(this, EXIT_MESSAGE, EXIT_QUESTION, EXIT_TRANSLATION)) {
            System.exit(0);
        }
    }//GEN-LAST:event_formWindowClosing

    private void startBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_startBtnActionPerformed
        notifier.clear();
        if (checkTimer.isRunning()) {
            stopByUser(StopReason.STOP_BUTTON);
        } else {
            requestStart();
        }
    }//GEN-LAST:event_startBtnActionPerformed

    private void reloadBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_reloadBtnActionPerformed
        notifier.clear();
        stopByUser(StopReason.RELOAD_BUTTON);
        resetCard();
        elapsed = EMPTY_VALUE;
        recordingLbl.setText(RECORDING_TEXT + elapsed);
    }//GEN-LAST:event_reloadBtnActionPerformed

    private void detailsLblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_detailsLblMouseClicked
        showDetails(!detailsOpen);
    }//GEN-LAST:event_detailsLblMouseClicked

    private void periodTitleLblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_periodTitleLblMouseClicked
        period = period.next(); // Weekly ↔ Monthly
        showPeriod();
    }//GEN-LAST:event_periodTitleLblMouseClicked

    private void apiTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_apiTableMouseClicked
        int row = apiTable.rowAtPoint(evt.getPoint());
        if (row >= 0 && apiTable.columnAtPoint(evt.getPoint()) == ApiRecordTableModel.Column.LOGS.ordinal()) {
            showPayload(apiModel.recordAt(row));
        }
    }//GEN-LAST:event_apiTableMouseClicked

    private void apiTableMouseMoved(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_apiTableMouseMoved
        // Logs butonları tablonun çizimi olduğundan el imleci, imleç o sütundaki bir satırdayken tabloya verilir
        boolean onLogs = apiTable.rowAtPoint(evt.getPoint()) >= 0
                && apiTable.columnAtPoint(evt.getPoint()) == ApiRecordTableModel.Column.LOGS.ordinal();
        apiTable.setCursor(onLogs ? Theme.HAND_CURSOR : Cursor.getDefaultCursor());
    }//GEN-LAST:event_apiTableMouseMoved

    private void prevBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_prevBtnActionPerformed
        apiPage--; // daha yeni kayıtlar
        showApiRecords();
    }//GEN-LAST:event_prevBtnActionPerformed

    private void nextBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_nextBtnActionPerformed
        apiPage++; // daha eski kayıtlar
        showApiRecords();
    }//GEN-LAST:event_nextBtnActionPerformed

    private void rowsBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rowsBtnActionPerformed
        // Sayfa boyutu düğmenin yazısındaki sayıdır ("10 rows" → 10)
        apiPageSize = Integer.parseInt(((AbstractButton) evt.getSource()).getText().replaceAll("\\D", ""));
        apiPage = 0;
        showRowsLabels();
        showApiRecords();
    }//GEN-LAST:event_rowsBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel apiPanel;
    private javax.swing.JScrollPane apiScroll;
    private javax.swing.JTable apiTable;
    private javax.swing.JLabel busKeyLbl;
    private javax.swing.JLabel busLbl;
    private javax.swing.JLabel coinKeyLbl;
    private javax.swing.JLabel coinLbl;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JScrollPane contentScroll;
    private javax.swing.JPanel dailyChartPanel;
    private javax.swing.JLabel dailyDropsLbl;
    private javax.swing.JPanel dailyPanel;
    private javax.swing.JLabel dailyTitleLbl;
    private javax.swing.JLabel detailsLbl;
    private javax.swing.JPanel imagePanel;
    private javax.swing.JList<String> inventoryList;
    private javax.swing.JScrollPane inventoryScroll;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lastDropKeyLbl;
    private javax.swing.JLabel lastDropLbl;
    private javax.swing.JLabel materialKeyLbl;
    private javax.swing.JLabel materialLbl;
    private javax.swing.JLabel msKeyLbl;
    private javax.swing.JLabel msLbl;
    private javax.swing.JLabel nameLbl;
    private javax.swing.JButton nextBtn;
    private javax.swing.JPanel periodChartPanel;
    private javax.swing.JLabel periodDropsLbl;
    private javax.swing.JPanel periodPanel;
    private javax.swing.JLabel periodTitleLbl;
    private javax.swing.JButton prevBtn;
    private javax.swing.JLabel recordingLbl;
    private javax.swing.JButton reloadBtn;
    private javax.swing.JToggleButton rows10Btn;
    private javax.swing.JToggleButton rows15Btn;
    private javax.swing.ButtonGroup rowsGroup;
    private javax.swing.JButton startBtn;
    private javax.swing.JLabel statusLbl;
    private javax.swing.JPanel titleButtons;
    private javax.swing.JLabel upperlblfirst;
    private javax.swing.JLabel upperlblsecond;
    private javax.swing.JLabel upperlblstatus;
    // End of variables declaration//GEN-END:variables
}
