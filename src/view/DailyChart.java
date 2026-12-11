package view;

import view.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.Collections;
import java.util.List;

/**
 * Yumuşak çizgi grafik: her değer bir nokta, noktalar kavisli bir çizgiyle birleşir, çizginin altı hafifçe boyanır.
 * Altta her noktanın etiketi (sığmayanlar atlanır), solda en büyük ve en küçük değer yazar.
 * Renk ve yazı tipleri {@link Theme}'den gelir.
 */
public class DailyChart extends JComponent {

    /** Sol eksen yazıları için ayrılan genişlik */
    private static final int AXIS_WIDTH = 26;
    /** Alt eksen çizgisi ile etiketler arasındaki boşluk ve çentik uzunluğu */
    private static final int TICK = 4;
    /** Çizginin üstte bıraktığı boşluk */
    private static final int TOP_PAD = 6;

    private List<Integer> values = Collections.emptyList();
    private List<String> labels = Collections.emptyList();

    /**
     * @param values her noktanın değeri, soldan sağa
     * @param labels her noktanın alt eksendeki etiketi (values ile aynı sayıda)
     */
    public void update(List<Integer> values, List<String> labels) {
        this.values = values;
        this.labels = labels;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(Theme.FONT_SMALL);
        FontMetrics metrics = g.getFontMetrics();

        int left = AXIS_WIDTH;
        int right = getWidth() - 1;
        int bottom = getHeight() - metrics.getHeight() - TICK;
        g.setColor(Theme.CHART_AXIS);
        g.drawLine(left, bottom, right, bottom);
        if (values.isEmpty()) {
            g.dispose();
            return;
        }

        int max = Collections.max(values);
        int min = Collections.min(values);
        double scale = (bottom - TOP_PAD) / (double) Math.max(max, 1);
        double step = (right - left) / (double) Math.max(values.size() - 1, 1);

        // Çizgi: komşu noktalar yatay teğetli kavislerle birleşir (tepe ve çukurlar taşmaz)
        Path2D.Double line = new Path2D.Double();
        line.moveTo(left, bottom - values.get(0) * scale);
        for (int i = 1; i < values.size(); i++) {
            double x0 = left + (i - 1) * step;
            double x1 = left + i * step;
            double y0 = bottom - values.get(i - 1) * scale;
            double y1 = bottom - values.get(i) * scale;
            line.curveTo((x0 + x1) / 2, y0, (x0 + x1) / 2, y1, x1, y1);
        }
        if (values.size() == 1) {
            line.lineTo(right, bottom - values.get(0) * scale); // tek saat: düz çizgi
        }
        Path2D.Double area = new Path2D.Double(line);
        area.lineTo(right, bottom);
        area.lineTo(left, bottom);
        area.closePath();
        g.setColor(Theme.CHART_FILL);
        g.fill(area);
        g.setColor(Theme.CHART_LINE);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(line);

        // Sol eksen: en büyük ve en küçük değer, kendi yüksekliklerinde
        g.setColor(Theme.TEXT_SECONDARY);
        drawValue(g, metrics, max, bottom - max * scale);
        if (min != max) {
            drawValue(g, metrics, min, bottom - min * scale);
        }

        // Alt eksen: çentik ve etiket; etiketler üst üste binmeyecek kadar seyreltilir
        int labelWidth = metrics.stringWidth(labels.get(0)) + 2 * TICK;
        int every = (int) Math.ceil(labelWidth / Math.max(step, 1));
        g.setStroke(new BasicStroke(1f));
        int lastEnd = Integer.MIN_VALUE; // son yazılan etiketin sağ kenarı
        for (int i = 0; i < labels.size(); i += every) {
            int x = (int) Math.round(left + i * step);
            int textWidth = metrics.stringWidth(labels.get(i));
            int textX = Math.min(Math.max(x - textWidth / 2, 0), getWidth() - textWidth);
            if (textX < lastEnd + TICK) {
                continue; // kenara itilen etiket öncekinin üstüne biniyorsa atlanır
            }
            g.setColor(Theme.CHART_AXIS);
            g.drawLine(x, bottom, x, bottom + TICK);
            g.setColor(Theme.TEXT_SECONDARY);
            g.drawString(labels.get(i), textX, bottom + TICK + metrics.getAscent());
            lastEnd = textX + textWidth;
        }
        g.dispose();
    }

    /** Sol eksene, verilen yüksekliğe ortalanmış değer yazar */
    private static void drawValue(Graphics2D g, FontMetrics metrics, int value, double y) {
        String text = String.valueOf(value);
        g.drawString(text, AXIS_WIDTH - TICK - metrics.stringWidth(text), (float) y + metrics.getAscent() / 2f - 1);
    }
}
