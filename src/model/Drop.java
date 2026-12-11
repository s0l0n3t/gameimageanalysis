package model;

import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Döngü sırasında envantere düşen bir eşya: türü, kaç adet düştüğü ve fark edildiği an.
 * Bir drop, iki kontrol arasında eşyanın envanterdeki toplamının artmasıyla fark edilir.
 */
@Getter
public class Drop {

    private final InventoryObject.STATUS type;
    private final int count;
    private final LocalDateTime time;

    public Drop(InventoryObject.STATUS type, int count, LocalDateTime time) {
        this.type = type;
        this.count = count;
        this.time = time;
    }
}
