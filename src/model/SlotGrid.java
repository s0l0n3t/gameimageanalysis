package model;

import java.awt.*;

/**
 * Oyundaki slot ızgaraları (envanter çantası gibi).
 * <p>
 * Her ızgara bir {@link GameRegion} içinde yer alır. Slot konumları bölgenin sol üst köşesine
 * göre hesaplanır: ilk slotun başlangıcı, slot boyutu ve slotlar arası adım.
 * Yeni bir ızgara (banka, ekipman vb.) eklemek için bu enum'a bir satır eklemek yeterlidir.
 */
public enum SlotGrid {

    /**
     * Envanter çantası: 7 sütun x 4 satır.
     * Slot iç alanı 48x48, slotlar arası adım 49 (aradaki 1 piksel ayırıcı çizgi).
     * İlk slot INVENTORY_BAG içinde (2, 67) noktasında başlar (1280x1024'te ölçüldü).
     */
    INVENTORY_BAG(GameRegion.INVENTORY_BAG, 7, 4, 2, 67, 48, 49);

    private final GameRegion region;
    private final int columns;
    private final int rows;
    /** İlk slotun bölge içindeki x konumu */
    private final int originX;
    /** İlk slotun bölge içindeki y konumu */
    private final int originY;
    /** Bir slotun genişliği ve yüksekliği */
    private final int slotSize;
    /** Bir slotun başlangıcından sonrakinin başlangıcına olan uzaklık */
    private final int pitch;

    SlotGrid(GameRegion region, int columns, int rows, int originX, int originY, int slotSize, int pitch) {
        this.region = region;
        this.columns = columns;
        this.rows = rows;
        this.originX = originX;
        this.originY = originY;
        this.slotSize = slotSize;
        this.pitch = pitch;
    }

    /** Izgaradaki toplam slot sayısı */
    public int size() {
        return columns * rows;
    }

    /**
     * Slotun bölge görüntüsü içindeki alanını döndürür.
     * Slotlar soldan sağa, yukarıdan aşağıya numaralanır (0'dan başlar).
     */
    public Rectangle slotBounds(int index) {
        if (index < 0 || index >= size()) {
            throw new IndexOutOfBoundsException("Slot " + index + ", " + name() + " ızgarasında yok");
        }
        int column = index % columns;
        int row = index / columns;
        return new Rectangle(originX + column * pitch, originY + row * pitch, slotSize, slotSize);
    }

    /** Slotun satırı (0'dan başlar) */
    public int rowOf(int index) {
        return index / columns;
    }

    /** Slotun sütunu (0'dan başlar) */
    public int columnOf(int index) {
        return index % columns;
    }

    public GameRegion getRegion() {
        return region;
    }

    public int getColumns() {
        return columns;
    }

    public int getRows() {
        return rows;
    }
}
