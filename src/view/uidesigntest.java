/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import business.captureGameWindow;
import business.goldReader;
import business.itemSlotClassifier;
import business.panelGuard;
import business.panelStateDetector;
import business.panelWarning;
import business.slotCountReader;
import business.inventoryAnalyzer;
import model.GamePanel;
import model.InventoryObject;
import model.SlotGrid;
import view.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Administrator
 */
public class uidesigntest extends javax.swing.JFrame implements panelWarning {

    private final captureGameWindow capture = new captureGameWindow();
    private final panelStateDetector panelDetector = new panelStateDetector(capture);
    private final panelGuard panelGuard = new panelGuard(panelDetector, this);
    private final inventoryAnalyzer analyzer = new inventoryAnalyzer(capture, new itemSlotClassifier());
    private final goldReader goldReader = new goldReader(capture);
    /** Envanter listesi (imagePanel içinde) */
    private final DefaultListModel<String> inventoryListModel = new DefaultListModel<>();
    private final JList<String> inventoryList = new JList<>(inventoryListModel);
    private final JScrollPane inventoryScroll = new JScrollPane(inventoryList);

    /**
     * Creates new form uidesigntest
     */
    public uidesigntest() {
        initComponents();
        // Üst bar pencerenin başlık çubuğu olur; Windows 11 butonları sağ üste,
        // titleButtons panelinin yerine çizilir (sürükleme, Snap ve boyutlandırma çalışır)
        getRootPane().putClientProperty("FlatLaf.fullWindowContent", true);
        titleButtons.putClientProperty("FlatLaf.fullWindowContent.buttonsPlaceholder", "win");
        // Yalnızca küçültme ve kapatma butonları kalsın
        getRootPane().putClientProperty("JRootPane.titleBarShowMaximize", false);

        imagePanel.setLayout(new BorderLayout());
        imagePanel.add(inventoryScroll, BorderLayout.CENTER);

        applyTheme();
    }

    /**
     * Envanter açıksa arka planda analiz edip sonucu imagePanel'de listeler;
     * kapalıysa uyarı {@link #panelClosed(GamePanel)} ile verilir.
     */
    private void analyzeInventory() {
        testBtn.setEnabled(false);
        new SwingWorker<List<InventoryObject>, Void>() {
            /** Envanterdeki para; yalnızca envanter açıkken okunur */
            private long gold;

            @Override
            protected List<InventoryObject> doInBackground() throws Exception {
                if (!panelGuard.requireOpen(GamePanel.INVENTORY)) {
                    return null; // uyarı panelGuard tarafından verildi
                }
                gold = goldReader.read();
                return analyzer.analyze(SlotGrid.INVENTORY_BAG);
            }

            @Override
            protected void done() {
                testBtn.setEnabled(true);
                toFront();
                try {
                    List<InventoryObject> slots = get();
                    if (slots != null) {
                        showInventory(SlotGrid.INVENTORY_BAG, slots, gold);
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(uidesigntest.this, cause.getMessage(),
                            "Yakalama hatası", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    /**
     * Panel kapalı uyarısı: şimdilik imagePanel listesine yazılır.
     * Arka plandan çağrıldığı için gösterim arayüz thread'ine aktarılır.
     */
    @Override
    public void panelClosed(GamePanel panel) {
        SwingUtilities.invokeLater(() -> {
            inventoryListModel.clear();
            inventoryListModel.addElement("Envanter: kapalı");
            inventoryListModel.addElement("Oyunda '" + panel.getHotkey() + "' tuşuyla açıp tekrar deneyin.");
        });
    }

    /** Parayı, eşya toplamlarını ve her slotu "Slot n (satır, sütun): içerik" olarak listeler */
    private void showInventory(SlotGrid grid, List<InventoryObject> slots, long gold) {
        inventoryListModel.clear();
        inventoryListModel.addElement("Envanter: açık");
        inventoryListModel.addElement("Para: " + (gold == goldReader.UNREADABLE ? "?" : String.format("%,d", gold)));
        for (Map.Entry<InventoryObject.STATUS, Integer> total : inventoryAnalyzer.totals(slots).entrySet()) {
            String count = total.getValue() == slotCountReader.UNREADABLE ? "?" : String.valueOf(total.getValue());
            inventoryListModel.addElement("Toplam " + total.getKey().name() + ": " + count);
        }
        for (int i = 0; i < slots.size(); i++) {
            inventoryListModel.addElement(String.format("Slot %d (%d, %d): %s",
                    i + 1, grid.rowOf(i) + 1, grid.columnOf(i) + 1, describe(slots.get(i))));
        }
    }

    /** space: boş, item: tanınmayan eşya, diğerleri: "BUS x7" gibi eşya adı ve adedi */
    private static String describe(InventoryObject slot) {
        switch (slot.getStatus()) {
            case BLANK:
                return "space";
            case ITEM:
                return "item";
            default:
                String count = slot.getCount() == slotCountReader.UNREADABLE ? "?" : String.valueOf(slot.getCount());
                return slot.getStatus().name() + " x" + count;
        }
    }

    /** Renk ve yazı tipleri view.theme.Theme sınıfından gelir. */
    private void applyTheme() {
        Theme.styleHeader(jPanel1);
        Theme.styleAppTitle(upperlblfirst);
        Theme.styleCard(imagePanel);
        Theme.styleCardList(inventoryList, inventoryScroll);
        Theme.styleSecondary(upperlblsecond);
        Theme.styleBadge(upperlblstatus, Theme.FAILED_BG, Theme.FAILED_FG);
        Theme.addStatusDot(upperlblstatus, Theme.FAILED_DOT);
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
        testBtn = new javax.swing.JButton();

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
        imagePanel.setPreferredSize(new java.awt.Dimension(400, 600));

        javax.swing.GroupLayout imagePanelLayout = new javax.swing.GroupLayout(imagePanel);
        imagePanel.setLayout(imagePanelLayout);
        imagePanelLayout.setHorizontalGroup(
            imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 344, Short.MAX_VALUE)
        );
        imagePanelLayout.setVerticalGroup(
            imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 395, Short.MAX_VALUE)
        );

        testBtn.setLabel("Confirm");
        testBtn.addActionListener(this::testBtnActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addComponent(imagePanel, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(88, 88, 88)
                .addComponent(testBtn)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addComponent(testBtn))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(imagePanel, javax.swing.GroupLayout.PREFERRED_SIZE, 401, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 199, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void testBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_testBtnActionPerformed
        analyzeInventory();
    }//GEN-LAST:event_testBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel imagePanel;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JButton testBtn;
    private javax.swing.JPanel titleButtons;
    private javax.swing.JLabel upperlblfirst;
    private javax.swing.JLabel upperlblsecond;
    private javax.swing.JLabel upperlblstatus;
    // End of variables declaration//GEN-END:variables
}
