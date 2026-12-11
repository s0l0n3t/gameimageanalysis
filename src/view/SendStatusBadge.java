package view;

import model.SendStatus;
import view.theme.Theme;

import javax.swing.*;

/** Gönderim durumunun rozeti; gönderim tablosunda ve gönderilen veri penceresinde aynı görünür */
final class SendStatusBadge {

    private SendStatusBadge() {
    }

    /** Label'ı durumun adını taşıyan, durumun renginde rozet yapar */
    static void style(JLabel label, SendStatus status) {
        label.setText(status.getDisplayName());
        switch (status) {
            case SENT -> Theme.styleBadge(label, Theme.SUCCESS_BG, Theme.SUCCESS_FG);
            case FAILED -> Theme.styleBadge(label, Theme.FAILED_BG, Theme.FAILED_FG);
            case PENDING -> Theme.styleBadge(label, Theme.WARNING_BG, Theme.WARNING_FG);
            case OFF -> Theme.styleBadge(label, Theme.NEUTRAL_BG, Theme.NEUTRAL_FG);
        }
    }
}
