package view.theme;

import javax.swing.border.AbstractBorder;
import java.awt.*;

/**
 * Köşeleri yuvarlak, hafif gölgeli kart kenarlığı.
 * <p>
 * Kenarlık; gölgeyi, bileşenin arka plan rengiyle yuvarlak zemini ve ince dış çizgiyi çizer.
 * Bu yüzden kullanılan panel saydam olmalıdır (setOpaque(false)); aksi halde köşelerde
 * dikdörtgen zemin görünür. {@link Theme#styleCard} bunu otomatik yapar.
 */
public class RoundedShadowBorder extends AbstractBorder {

    private final int arc;
    private final int shadowSize;
    private final Color shadowColor;
    private final Color lineColor;

    /**
     * @param arc         köşe yuvarlaklığı (çap)
     * @param shadowSize  gölgenin kart dışına taşan genişliği
     * @param shadowColor gölge rengi (saydamlığı katman sayısına göre otomatik azaltılır)
     * @param lineColor   kartın dış çizgi rengi
     */
    public RoundedShadowBorder(int arc, int shadowSize, Color shadowColor, Color lineColor) {
        this.arc = arc;
        this.shadowSize = shadowSize;
        this.shadowColor = shadowColor;
        this.lineColor = lineColor;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cardX = x + shadowSize;
        int cardY = y + shadowSize;
        int cardW = width - shadowSize * 2;
        int cardH = height - shadowSize * 2;

        // Gölge: dışa doğru açılan, giderek saydamlaşan katmanlar (biraz aşağı kaydırılmış)
        for (int i = shadowSize; i > 0; i--) {
            int alpha = shadowColor.getAlpha() * (shadowSize - i + 1) / (shadowSize * shadowSize);
            g2.setColor(new Color(shadowColor.getRed(), shadowColor.getGreen(), shadowColor.getBlue(), alpha));
            g2.fillRoundRect(cardX - i, cardY - i + 1, cardW + i * 2, cardH + i * 2, arc + i * 2, arc + i * 2);
        }

        // Kart zemini
        g2.setColor(c.getBackground());
        g2.fillRoundRect(cardX, cardY, cardW, cardH, arc, arc);

        // Dış çizgi
        g2.setColor(lineColor);
        g2.drawRoundRect(cardX, cardY, cardW - 1, cardH - 1, arc, arc);

        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        // Gölge payı + kart içi boşluk
        int pad = shadowSize + arc / 2;
        insets.set(pad, pad, pad, pad);
        return insets;
    }
}
