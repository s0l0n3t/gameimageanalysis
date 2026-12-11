package view;

import view.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.List;

/**
 * Çubuk grafik: her değer bir çubuk, çubuklar eşit aralıklı dilimlerin ortasında durur.
 * Altta her çubuğun etiketi (sığmayanlar atlanır), solda en büyük değer ve yarısı yazar.
 * Fare bir çubuğun diliminin üstüne gelince o çubuğun açıklaması ipucu olarak görünür.
 * Renk ve yazı tipleri {@link Theme}'den gelir.
 */
public class DropBarChart extends JComponent {

    /** Sol eksen yazıları için ayrılan genişlik */
    private static final int AXIS_WIDTH = 26;
    /** Alt eksen çizgisi ile etiketler arasındaki boşluk */
    private static final int TICK = 4;
    /** En yüksek çubuğun üstte bıraktığı boşluk */
    private static final int TOP_PAD = 6;
    /** Çubuğun diliminden kapladığı oran; kalanı çubuklar arası boşluk */
    private static final double BAR_RATIO = 0.8;

    private List<Integer> values = Collections.emptyList();
    private List<String> labels = Collections.emptyList();
    private List<String> tips = Collections.emptyList();

    public DropBarChart() {
        setToolTipText(""); // ipucu yöneticisine kaydolur; metin fareye göre getToolTipText(MouseEvent)'ten gelir
    }

    /**
     * @param values her çubuğun değeri, soldan sağa
     * @param labels her çubuğun alt eksendeki etiketi
     * @param tips   her çubuğun üstüne gelince görünen açıklama
     */
    public void update(List<Integer> values, List<String> labels, List<String> tips) {
        this.values = values;
        this.labels = labels;
        this.tips = tips;
        repaint();
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        int index = (int) ((event.getX() - AXIS_WIDTH) / slotWidth());
        return event.getX() < AXIS_WIDTH || index >= tips.size() ? null : tips.get(index);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(Theme.FONT_SMALL);
        FontMetrics metrics = g.getFontMetrics();

        int bottom = getHeight() - metrics.getHeight() - TICK;
        g.setColor(Theme.CHART_AXIS);
        g.drawLine(AXIS_WIDTH, bottom, getWidth() - 1, bottom);
        if (values.isEmpty()) {
            g.dispose();
            return;
        }

        int max = Collections.max(values);
        double scale = (bottom - TOP_PAD) / (double) Math.max(max, 1);
        double slot = slotWidth();
        int barWidth = (int) Math.round(slot * BAR_RATIO);

        // Çubuklar: 0 olan gün boş kalır; üst köşeler yuvarlak, alt köşeler eksenin altında kırpılıp düz kalır
        Graphics2D bars = (Graphics2D) g.create();
        bars.clipRect(0, 0, getWidth(), bottom);
        bars.setColor(Theme.CHART_BAR);
        for (int i = 0; i < values.size(); i++) {
            int height = (int) Math.round(values.get(i) * scale);
            if (height > 0) {
                int x = (int) Math.round(AXIS_WIDTH + i * slot + (slot - barWidth) / 2);
                bars.fillRoundRect(x, bottom - height, barWidth, height + Theme.CHART_BAR_ARC,
                        Theme.CHART_BAR_ARC, Theme.CHART_BAR_ARC);
            }
        }
        bars.dispose();

        // Sol eksen: en büyük değer ve yarısı, kendi yüksekliklerinde
        g.setColor(Theme.TEXT_SECONDARY);
        drawValue(g, metrics, max, bottom - max * scale);
        if (max / 2 > 0) {
            drawValue(g, metrics, max / 2, bottom - max / 2 * scale);
        }

        // Alt eksen: etiket çubuğun ortasında; etiketler üst üste binmeyecek kadar seyreltilir
        int labelWidth = metrics.stringWidth(labels.get(0)) + 2 * TICK;
        int every = (int) Math.ceil(labelWidth / Math.max(slot, 1));
        int lastEnd = Integer.MIN_VALUE; // son yazılan etiketin sağ kenarı
        for (int i = 0; i < labels.size(); i += every) {
            int textWidth = metrics.stringWidth(labels.get(i));
            int x = Math.min(Math.max((int) Math.round(AXIS_WIDTH + i * slot + slot / 2) - textWidth / 2, 0),
                    getWidth() - textWidth);
            if (x < lastEnd + TICK) {
                continue; // kenara itilen etiket öncekinin üstüne biniyorsa atlanır
            }
            g.drawString(labels.get(i), x, bottom + TICK + metrics.getAscent());
            lastEnd = x + textWidth;
        }
        g.dispose();
    }

    /** Bir çubuğa düşen dilimin genişliği */
    private double slotWidth() {
        return (getWidth() - AXIS_WIDTH) / (double) Math.max(values.size(), 1);
    }

    /** Sol eksene, verilen yüksekliğe ortalanmış değer yazar */
    private static void drawValue(Graphics2D g, FontMetrics metrics, int value, double y) {
        String text = String.valueOf(value);
        g.drawString(text, AXIS_WIDTH - TICK - metrics.stringWidth(text), (float) y + metrics.getAscent() / 2f - 1);
    }
}
