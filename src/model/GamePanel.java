package model;

/**
 * Oyunda açılıp kapanan arayüz pencereleri.
 * <p>
 * Her panel, açıkken her zaman aynı görünen bir işaret bölgesiyle ({@link GameRegion}) tanımlanır.
 * İşaretin oyundan alınmış görüntüsü {@code resources/panels/<ENUM_ADI>.png} dosyasındadır.
 * Yeni bir panel (karakter, beceri vb.) eklemek için bu enum'a bir satır ve işaret görüntüsünü eklemek yeterlidir.
 */
public enum GamePanel {

    /** Envanter: başlık çubuğu görünüyorsa açıktır */
    INVENTORY(GameRegion.INVENTORY_TITLE, 'I');

    private final GameRegion marker;
    private final char hotkey;

    GamePanel(GameRegion marker, char hotkey) {
        this.marker = marker;
        this.hotkey = hotkey;
    }

    /** Panel açıkken görünen sabit bölge */
    public GameRegion getMarker() {
        return marker;
    }

    /** Paneli oyunda açan tuş */
    public char getHotkey() {
        return hotkey;
    }
}
