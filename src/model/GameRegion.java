package model;

import Exception.GameException;

import java.awt.*;

/**
 * Oyun ekranında sabit duran arayüz bölgeleri.
 * <p>
 * Her bölge boyutu ve bağlı olduğu köşeye olan uzaklığıyla tanımlanır.
 * Oyunun arayüzü çözünürlükle ölçeklenmediği için bölgenin konumu,
 * oyunun çizim alanının (client area) boyutundan hesaplanır.
 * Yeni bir bölge eklemek için bu enum'a bir satır eklemek yeterlidir.
 */
public enum GameRegion {

    /** Envanter: sağ kenara yapışık, üstten 81 piksel aşağıda (1280x1024'te ölçüldü) */
    INVENTORY(387, 556, Anchor.TOP_RIGHT, 0, 81),

    /**
     * Envanterin eşya çantası (alttaki 7x4 slot alanı, Weight/para satırıyla birlikte).
     * INVENTORY içinde (18, 271) noktasında, sağında 24 piksel boşluk var:
     * sağa uzaklık = 0 + 24, üste uzaklık = 81 + 271
     */
    INVENTORY_BAG(345, 264, Anchor.TOP_RIGHT, 0 + 24, 81 + 271),

    /**
     * Envanterin "Inventory" yazılı başlık çubuğu; envanterin açık olduğunu gösteren sabit işaret.
     * INVENTORY içinde (100, 14) noktasında, 180x20:
     * sağa uzaklık = 0 + (387 - 100 - 180), üste uzaklık = 81 + 14
     */
    INVENTORY_TITLE(180, 20, Anchor.TOP_RIGHT, 0 + 107, 81 + 14),

    /**
     * Envanterdeki para (sarı rakamlar) alanı; yazı sağa yaslı, sayı büyüdükçe sola uzar.
     * INVENTORY içinde (62, 301) noktasında, 92x11:
     * sağa uzaklık = 0 + (387 - 62 - 92), üste uzaklık = 81 + 301
     */
    INVENTORY_GOLD(92, 11, Anchor.TOP_RIGHT, 0 + 233, 81 + 301),

    /**
     * Sol üstteki karakter panelinin başlığı ("Lv66 MALZEMECI"); yazı sola yaslı, nick uzadıkça sağa uzar.
     * Soldan 30, üstten 14 piksel içeride, 145x12 (yazı bölgenin 2. satırından başlar, 8 piksel yüksek).
     * Sağ ucu başlığın açılan kenarından önce biter; oradaki parlak gölge yazı sanılır.
     */
    CHARACTER_NICKNAME(145, 12, Anchor.TOP_LEFT, 30, 14);

    /** Bölgenin konumlandığı köşe */
    public enum Anchor {
        TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT
    }

    private final int width;
    private final int height;
    private final Anchor anchor;
    /** Bağlı olduğu köşeye yatay uzaklık */
    private final int offsetX;
    /** Bağlı olduğu köşeye dikey uzaklık */
    private final int offsetY;

    GameRegion(int width, int height, Anchor anchor, int offsetX, int offsetY) {
        this.width = width;
        this.height = height;
        this.anchor = anchor;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
    }

    /**
     * Bölgenin oyunun çizim alanı içindeki konumunu hesaplar.
     *
     * @param clientWidth  oyunun çizim alanı genişliği
     * @param clientHeight oyunun çizim alanı yüksekliği
     * @return çizim alanının sol üst köşesine göre bölge
     */
    public Rectangle locate(int clientWidth, int clientHeight) {
        boolean right = anchor == Anchor.TOP_RIGHT || anchor == Anchor.BOTTOM_RIGHT;
        boolean bottom = anchor == Anchor.BOTTOM_LEFT || anchor == Anchor.BOTTOM_RIGHT;

        int x = right ? clientWidth - offsetX - width : offsetX;
        int y = bottom ? clientHeight - offsetY - height : offsetY;

        if (x < 0 || y < 0 || x + width > clientWidth || y + height > clientHeight) {
            throw new GameException(ErrorType.REGION_OUT_OF_SCREEN, name() + " region does not fit the game screen ("
                    + clientWidth + "x" + clientHeight + ")");
        }
        return new Rectangle(x, y, width, height);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Anchor getAnchor() {
        return anchor;
    }
}
