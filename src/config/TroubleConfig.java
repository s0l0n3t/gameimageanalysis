package config;

import model.InventoryObject.STATUS;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Kartın "Trouble" satırındaki sorunların sınırları: envanterdeki toplam sınırı veya altındaysa sorun sayılır.
 * {@link STATUS#BLANK} için eşya yerine boş slot sayısına bakılır.
 * Yazıldığı sıra korunur: kartta ve logda bu sırayla yazılır. Yeni bir kural için bir satır eklemek yeterlidir.
 */
public final class TroubleConfig {

    /** Eşya başına sorun sınırı */
    public static final Map<STATUS, Integer> LIMITS;

    static {
        Map<STATUS, Integer> limits = new LinkedHashMap<>();
        limits.put(STATUS.GENIE, 1);
        limits.put(STATUS.GENIE_HAMMER, 5);
        limits.put(STATUS.WOLF, 50);
        limits.put(STATUS.BLANK, 5);
        LIMITS = Collections.unmodifiableMap(limits);
    }

    private TroubleConfig() {
    }
}
