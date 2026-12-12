package view;

import view.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Bir kartın her yerini tıklanabilir yapar: üstüne gelince ve basılınca kartın zemini koyulaşır, kartın üstünde
 * bırakılınca verilen iş yapılır (kartın dışında bırakılırsa vazgeçilmiş sayılır). Karttaki butonlar etkilenmez.
 */
public class CardClickListener extends MouseAdapter {

    private final JPanel card;
    private final Runnable action;

    private CardClickListener(JPanel card, Runnable action) {
        this.card = card;
        this.action = action;
    }

    /**
     * @param card   tıklanabilir olacak kart ({@link Theme#styleCard})
     * @param action tıklanınca yapılacak iş
     * @param texts  fare olaylarını karta geçirmeyen, kartın parçası sayılacak bileşenler (ör. metin alanı)
     */
    public static void install(JPanel card, Runnable action, JComponent... texts) {
        CardClickListener listener = new CardClickListener(card, action);
        card.addMouseListener(listener);
        for (JComponent text : texts) {
            text.addMouseListener(listener);
        }
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        card.setBackground(Theme.CARD_HOVER_BG);
    }

    @Override
    public void mouseExited(MouseEvent e) {
        card.setBackground(Theme.SURFACE_BG);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (SwingUtilities.isLeftMouseButton(e)) {
            card.setBackground(Theme.CARD_PRESSED_BG);
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (!SwingUtilities.isLeftMouseButton(e)) {
            return;
        }
        Point point = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), card);
        boolean inside = card.contains(point);
        card.setBackground(inside ? Theme.CARD_HOVER_BG : Theme.SURFACE_BG);
        if (inside) {
            action.run();
        }
    }
}
