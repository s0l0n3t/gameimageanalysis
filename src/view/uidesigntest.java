/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import core.CaptureGameWindow;
import core.DropTracker;
import core.GoldReader;
import core.ItemISlotClassifier;
import core.NicknameReader;
import core.PanelGuard;
import core.PanelStateDetector;
import core.IPanelWarning;
import core.IAppLogger;
import Infrastructure.AppLogger;
import Exception.GameException;
import core.SlotCountReader;
import core.InventoryAnalyzer;
import model.Drop;
import model.ErrorType;
import model.GamePanel;
import model.InventoryObject;
import model.SlotGrid;
import view.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *
 * @author Administrator
 */
public class uidesigntest extends javax.swing.JFrame implements IPanelWarning {

    private final CaptureGameWindow capture = new CaptureGameWindow();
    private final PanelStateDetector panelDetector = new PanelStateDetector(capture);
    private final PanelGuard panelGuard = new PanelGuard(panelDetector, this);
    private final InventoryAnalyzer analyzer = new InventoryAnalyzer(capture, new ItemISlotClassifier());
    private final GoldReader goldReader = new GoldReader(capture);
    private final NicknameReader nicknameReader = new NicknameReader(capture);
    private final IAppLogger logger = new AppLogger(uidesigntest.class);
    /** Döngüde düşen eşyaları ve kazanılan coini bellekte tutar; her Start'ta sıfırlanır */
    private final DropTracker dropTracker = new DropTracker(DROPS);
    /** Kartın "Malzeme" satırında bitmeye en yakını gösterilen eşyalar; yeni malzeme buraya eklenir */
    private static final Set<InventoryObject.STATUS> MATERIALS = EnumSet.of(
            InventoryObject.STATUS.WOLF, InventoryObject.STATUS.GENIE, InventoryObject.STATUS.GENIE_HAMMER);
    /** Döngü boyunca drop olarak bellekte kaydedilen eşyalar; yeni eşya buraya eklenir */
    private static final Set<InventoryObject.STATUS> DROPS = EnumSet.of(
            InventoryObject.STATUS.MS, InventoryObject.STATUS.BUS);
    /** "Son drop" satırındaki saat biçimi */
    private static final DateTimeFormatter DROP_TIME = DateTimeFormatter.ofPattern("HH:mm");
    /** Sayacın önündeki yazı */
    private static final String RECORDING_TEXT = "recording for ";
    /** Döngü bir hatayla durunca (Stopped) sayacın önündeki yazı */
    private static final String RECORDED_TEXT = "recorded ";
    /** Kart boşken değerlerin yerinde gösterilen yazı */
    private static final String EMPTY_VALUE = "-";
    /** Nick okunmadan önce Name satırında gösterilen yazı */
    private static final String NAME_PLACEHOLDER = "Name";
    /** Details açılınca kartın uzadığı yükseklik; envanter listesi bu alanı doldurur */
    private static final int DETAILS_HEIGHT = 150;
    /** Start'tan sonra kontrolün tekrarlanma aralığı (milisaniye); ihtiyaca göre buradan değiştirilir */
    private static final int CHECK_INTERVAL_MS = 30_000;

    /** Start'a basıldıktan sonra kontrolü her aralıkta yeniden başlatır; Stop ve Reload durdurur */
    private final Timer checkTimer = new Timer(CHECK_INTERVAL_MS, e -> analyzeInventory());
    /** Döngü sürerken "recording for" sayacını her saniye günceller */
    private final Timer recordingTimer = new Timer(1000, e -> showRecordingTime());
    /** Döngünün başladığı an (ms); sayaç buradan sayar */
    private long recordingStart;
    /** Süren (ya da son) kontrol; bitmeden yenisi başlatılmaz, Stop / Reload sonucunu yok sayar */
    private SwingWorker<List<InventoryObject>, Void> analysis;
    /** Bu döngüde okunan karakter nicki; okunana kadar her turda denenir, okununca döngü boyunca tekrar okunmaz */
    private String nickname = "";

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
        // Üst bar pencerenin başlık çubuğu olur; Windows 11 butonları sağ üste,
        // titleButtons panelinin yerine çizilir (sürükleme, Snap ve boyutlandırma çalışır)
        getRootPane().putClientProperty("FlatLaf.fullWindowContent", true);
        titleButtons.putClientProperty("FlatLaf.fullWindowContent.buttonsPlaceholder", "win");
        // Yalnızca küçültme ve kapatma butonları kalsın
        getRootPane().putClientProperty("JRootPane.titleBarShowMaximize", false);
        // Pencere kenarlarından boyutlandırılamaz
        setResizable(false);

        applyTheme();
        resetCard();
    }

    /** Kontrolü hemen bir kez yapar, sonra her {@link #CHECK_INTERVAL_MS} aralığında tekrarlar; buton Stop olur */
    private void startChecking() {
        nickname = ""; // her yeni döngüde nick bir kez yeniden okunur (karakter değişmiş olabilir)
        dropTracker.reset(); // droplar ve kazanılan coin yeni döngüyle sıfırdan sayılır
        recordingStart = System.currentTimeMillis();
        showRecordingTime();
        recordingTimer.start();
        logger.info("Kontrol başladı (her " + CHECK_INTERVAL_MS / 1000 + " saniyede bir)");
        setRunning(true);
        analyzeInventory();
        checkTimer.start();
    }

    /**
     * Tekrarlanan kontrolü durdurur, süren kontrolün sonucunu yok sayar; buton Start olur.
     * Döngü çalışıyorduysa durma nedeni loglanır.
     *
     * @param reason durma nedeni (ör. "Stop'a basıldı", "envanter kapalı")
     */
    private void stopChecking(String reason) {
        if (checkTimer.isRunning()) {
            logger.info("Kontrol durdu: " + reason);
        }
        checkTimer.stop();
        recordingTimer.stop(); // sayaç son değerde kalır
        if (analysis != null) {
            analysis.cancel(false);
        }
        setRunning(false);
    }

    /** Start butonu: kontrol sürerken Reload renginde "Stop", dururken "Start" */
    private void setRunning(boolean running) {
        startBtn.setText(running ? "Stop" : "Start");
        startBtn.setForeground(running ? Theme.FAILED_FG : UIManager.getColor("Button.foreground"));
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
            /** Karakter nicki; döngüde henüz okunmadıysa bu turda sol üstteki panelden okunur */
            private String name = nickname;

            @Override
            protected List<InventoryObject> doInBackground() throws Exception {
                if (name.isEmpty()) {
                    name = nicknameReader.read();
                }
                if (!panelGuard.requireOpen(GamePanel.INVENTORY)) {
                    return null; // uyarı panelGuard tarafından verildi
                }
                gold = goldReader.read();
                return analyzer.analyze(SlotGrid.INVENTORY_BAG);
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
                        showInventory(SlotGrid.INVENTORY_BAG, slots, gold);
                    } else {
                        stopChecking("envanter kapalı"); // Stopped ve uyarı kalır, döngü durur
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    // Uygulamanın kendi hataları türüyle, diğerleri "beklenmeyen" olarak loglanır
                    if (cause instanceof GameException gameError) {
                        logger.error(gameError.getType(), gameError.getMessage());
                    } else {
                        logger.error(ErrorType.UNEXPECTED, String.valueOf(cause));
                    }
                    showStopped("Hata: " + cause.getMessage());
                    stopChecking("hata"); // hata her turda tekrar açılmasın
                    JOptionPane.showMessageDialog(uidesigntest.this, cause.getMessage(),
                            "Yakalama hatası", JOptionPane.ERROR_MESSAGE);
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
            showStopped("Envanter: kapalı",
                    "Oyunda '" + panel.getHotkey() + "' tuşuyla açıp tekrar deneyin.");
        });
    }

    /**
     * Analiz sonucunu karta yazar: döngüde kazanılan coin, malzeme, Bus, MS, son drop;
     * Details altında en üstte envanterdeki tüm coin, ardından her slot. Droplar bellekte kaydedilir.
     */
    private void showInventory(SlotGrid grid, List<InventoryObject> slots, long gold) {
        Map<InventoryObject.STATUS, Integer> totals = InventoryAnalyzer.totals(slots);
        dropTracker.update(totals, gold);

        coinLbl.setText(String.format("%,d", dropTracker.getEarnedGold())); // döngü başladığından beri kazanılan
        Drop lastDrop = dropTracker.lastDrop();
        if (lastDrop != null) {
            lastDropLbl.setText(lastDrop.getType().getDisplayName() + " " + lastDrop.getTime().format(DROP_TIME));
        }
        Map.Entry<InventoryObject.STATUS, Integer> material = InventoryAnalyzer.lowest(totals, MATERIALS);
        materialLbl.setText(material == null ? EMPTY_VALUE
                : material.getKey().getDisplayName() + " " + material.getValue());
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
     * Karttaki son değerler silinmez; durmadan önceki bilgiler görünmeye devam eder.
     *
     * @param reasonLines Details'e yazılacak satırlar (sırasıyla)
     */
    private void showStopped(String... reasonLines) {
        recordingTimer.stop();
        recordingLbl.setText(RECORDED_TEXT + elapsedText(elapsedSeconds()));
        setStatus(CardStatus.STOPPED);
        inventoryListModel.clear();
        for (String line : reasonLines) {
            inventoryListModel.addElement(line);
        }
        showDetails(true);
    }

    /**
     * Details altındaki envanter listesini açar / kapatır.
     * Kartın genişliği formdaki değerde kalır. Yüksekliği, liste kapalıyken içeriğin yüksekliğidir;
     * liste açılınca kart {@link #DETAILS_HEIGHT} kadar uzar ve liste bu alanı doldurur.
     */
    private void showDetails(boolean visible) {
        inventoryScroll.setVisible(false);
        int closedHeight = imagePanel.getLayout().preferredLayoutSize(imagePanel).height;
        inventoryScroll.setVisible(visible);
        detailsLbl.setText((visible ? "▼" : "►") + " Details");
        imagePanel.setPreferredSize(new Dimension(cardWidth, closedHeight + (visible ? DETAILS_HEIGHT : 0)));
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    /** "recording for" satırına döngünün başından beri geçen süreyi yazar */
    private void showRecordingTime() {
        recordingLbl.setText(RECORDING_TEXT + elapsedText(elapsedSeconds()));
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
        Theme.styleBadge(upperlblstatus, Theme.FAILED_BG, Theme.FAILED_FG);
        Theme.addStatusDot(upperlblstatus, Theme.FAILED_DOT);

        // imagePanel kartı
        Theme.styleCard(imagePanel);
        nameLbl.setFont(Theme.FONT_SECTION_TITLE);
        Theme.styleSecondary(recordingLbl);
        for (JLabel key : new JLabel[]{coinKeyLbl, materialKeyLbl, busKeyLbl, msKeyLbl, lastDropKeyLbl}) {
            Theme.styleSecondary(key);
        }
        detailsLbl.setForeground(Theme.LINK);
        detailsLbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Theme.styleCardList(inventoryList, inventoryScroll);
        reloadBtn.setForeground(Theme.FAILED_FG);
        startBtn.setBackground(Theme.NEUTRAL_BG);
        reloadBtn.setBackground(Theme.NEUTRAL_BG);
        materialLbl.setForeground(Theme.WARNING_FG);
        materialLbl.setFont(Theme.FONT_FACE_BOLD.deriveFont(Theme.FONT_BODY.getSize2D()));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        upperlblfirst = new javax.swing.JLabel();
        upperlblsecond = new javax.swing.JLabel();
        upperlblstatus = new javax.swing.JLabel();
        titleButtons = new javax.swing.JPanel();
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

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1000, 700));

        jPanel1.setPreferredSize(new java.awt.Dimension(1000, 50));

        upperlblfirst.setText("Game Image Analysis");

        upperlblsecond.setText("image-analysis v0.1.0");

        upperlblstatus.setText("module activated");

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
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(upperlblfirst)
                            .addComponent(upperlblsecond)
                            .addComponent(upperlblstatus))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        imagePanel.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        imagePanel.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        imagePanel.setPreferredSize(new java.awt.Dimension(350, 299));

        nameLbl.setText("Name");

        statusLbl.setText("Pending");

        recordingLbl.setText("recording for -");

        coinKeyLbl.setText("Coin");

        coinLbl.setText("-");

        materialKeyLbl.setText("Malzeme");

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

        startBtn.setText("Start");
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
                        .addComponent(startBtn)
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
                .addComponent(inventoryScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addGroup(imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(startBtn)
                    .addComponent(reloadBtn))
                .addGap(12, 12, 12))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addComponent(imagePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(imagePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void startBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_startBtnActionPerformed
        if (checkTimer.isRunning()) {
            stopChecking("Stop'a basıldı");
        } else {
            startChecking();
        }
    }//GEN-LAST:event_startBtnActionPerformed

    private void reloadBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_reloadBtnActionPerformed
        stopChecking("Reload'a basıldı");
        resetCard();
        recordingLbl.setText(RECORDING_TEXT + EMPTY_VALUE);
    }//GEN-LAST:event_reloadBtnActionPerformed

    private void detailsLblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_detailsLblMouseClicked
        showDetails(!inventoryScroll.isVisible());
    }//GEN-LAST:event_detailsLblMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel busKeyLbl;
    private javax.swing.JLabel busLbl;
    private javax.swing.JLabel coinKeyLbl;
    private javax.swing.JLabel coinLbl;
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
    private javax.swing.JLabel recordingLbl;
    private javax.swing.JButton reloadBtn;
    private javax.swing.JButton startBtn;
    private javax.swing.JLabel statusLbl;
    private javax.swing.JPanel titleButtons;
    private javax.swing.JLabel upperlblfirst;
    private javax.swing.JLabel upperlblsecond;
    private javax.swing.JLabel upperlblstatus;
    // End of variables declaration//GEN-END:variables
}
