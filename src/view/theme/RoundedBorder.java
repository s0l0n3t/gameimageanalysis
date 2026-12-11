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
public class RoundedBorder extends AbstractBorder {

    private final int arc;
    private final int shadowSize;
    private final Color shadowColor;
    private final Color lineColor;
    /** Üstteki başlık şeridinin yüksekliği; 0 ise şerit yok */
    private final int headerHeight;
    private final int footerHeight;
    private final Color headerColor;

    /**
     * @param arc         köşe yuvarlaklığı (çap)
     * @param shadowSize  gölgenin kart dışına taşan genişliği
     * @param shadowColor gölge rengi (saydamlığı katman sayısına göre otomatik azaltılır)
     * @param lineColor   kartın dış çizgi rengi
     */
    public RoundedBorder(int arc, int shadowSize, Color shadowColor, Color lineColor) {
        this(arc, shadowSize, shadowColor, lineColor, 0, 0, null);
    }

    /**
     * Üstünde başlık şeridi olan kart kenarlığı.
     *
     * @param headerHeight başlık şeridinin kartın üst kenarından yüksekliği
     * @param headerColor  başlık şeridinin zemini
     */
    public RoundedBorder(int arc, int shadowSize, Color shadowColor, Color lineColor, int headerHeight, Color headerColor) {
        this(arc, shadowSize, shadowColor, lineColor, headerHeight, 0, headerColor);
    }

    /**
     * Üstünde başlık, altında alt şeridi olan kart kenarlığı (ör. sayfalı tablo kartı).
     *
     * @param headerHeight başlık şeridinin kartın üst kenarından yüksekliği (0: yok)
     * @param footerHeight alt şeridin kartın alt kenarından yüksekliği (0: yok)
     * @param stripColor   şeritlerin zemini
     */
    public RoundedBorder(int arc, int shadowSize, Color shadowColor, Color lineColor, int headerHeight, int footerHeight,
                         Color stripColor) {
        this.arc = arc;
        this.shadowSize = shadowSize;
        this.shadowColor = shadowColor;
        this.lineColor = lineColor;
        this.headerHeight = headerHeight;
        this.footerHeight = footerHeight;
        this.headerColor = stripColor;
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

        // Başlık şeridi: kartın yuvarlak üst köşelerine kırpılır, altında ayırıcı çizgi
        if (headerHeight > 0) {
            Graphics2D header = (Graphics2D) g2.create();
            header.clip(new java.awt.geom.RoundRectangle2D.Float(cardX, cardY, cardW, cardH, arc, arc));
            header.setColor(headerColor);
            header.fillRect(cardX, cardY, cardW, headerHeight);
            header.setColor(lineColor);
            header.drawLine(cardX, cardY + headerHeight, cardX + cardW, cardY + headerHeight);
            header.dispose();
        }

        // Alt şerit: kartın yuvarlak alt köşelerine kırpılır, üstünde ayırıcı çizgi
        if (footerHeight > 0) {
            Graphics2D footer = (Graphics2D) g2.create();
            footer.clip(new java.awt.geom.RoundRectangle2D.Float(cardX, cardY, cardW, cardH, arc, arc));
            footer.setColor(headerColor);
            footer.fillRect(cardX, cardY + cardH - footerHeight, cardW, footerHeight);
            footer.setColor(lineColor);
            footer.drawLine(cardX, cardY + cardH - footerHeight, cardX + cardW, cardY + cardH - footerHeight);
            footer.dispose();
        }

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
