package core;

import model.Drop;
import model.InventoryObject;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Döngü boyunca düşen eşyaları ve kazanılan coini bellekte tutar.
 * <p>
 * Her kontrolde envanterdeki toplamlar bir önceki kontrolle karşılaştırılır:
 * izlenen bir eşyanın toplamı arttıysa artış kadar bir {@link Drop} kaydedilir, coin arttıysa artış kazanca eklenir.
 * Azalmalar (eşya kullanmak, coin harcamak) drop ya da kazancı düşürmez, yalnızca yeni karşılaştırma noktası olur.
 * Okunamayan değerler o kontrolde atlanır. Döngünün ilk kontrolü yalnızca başlangıç noktasıdır.
 */
public class DropTracker {

    /** Drop olarak izlenen eşyalar */
    private final Set<InventoryObject.STATUS> tracked;
    /** İzlenen eşyaların son kontroldeki toplamı */
    private final Map<InventoryObject.STATUS, Integer> lastTotals = new EnumMap<>(InventoryObject.STATUS.class);
    /** Döngüde düşen eşyalar, düştükleri sırayla */
    private final List<Drop> drops = new ArrayList<>();
    /** Son kontroldeki coin; henüz okunmadıysa {@link GoldReader#UNREADABLE} */
    private long lastGold = GoldReader.UNREADABLE;
    /** Döngüde kazanılan coin (yalnızca artışlar) */
    private long earnedGold;

    /** @param tracked drop olarak izlenecek eşyalar */
    public DropTracker(Set<InventoryObject.STATUS> tracked) {
        this.tracked = tracked;
    }

    /** Yeni döngü: droplar, kazanç ve karşılaştırma noktaları silinir */
    public void reset() {
        lastTotals.clear();
        drops.clear();
        lastGold = GoldReader.UNREADABLE;
        earnedGold = 0;
    }

    /**
     * Bir kontrolün sonucunu işler.
     *
     * @param totals eşya türüne göre envanterdeki toplamlar ({@link InventoryAnalyzer#totals})
     * @param gold   envanterdeki coin; okunamadıysa {@link GoldReader#UNREADABLE}
     */
    public void update(Map<InventoryObject.STATUS, Integer> totals, long gold) {
        LocalDateTime now = LocalDateTime.now();
        for (InventoryObject.STATUS type : tracked) {
            int total = totals.getOrDefault(type, 0);
            if (total == SlotCountReader.UNREADABLE) {
                continue;
            }
            Integer last = lastTotals.put(type, total);
            if (last != null && total > last) {
                drops.add(new Drop(type, total - last, now));
            }
        }
        if (gold != GoldReader.UNREADABLE) {
            if (lastGold != GoldReader.UNREADABLE && gold > lastGold) {
                earnedGold += gold - lastGold;
            }
            lastGold = gold;
        }
    }

    /** Döngüde düşen eşyalar, düştükleri sırayla */
    public List<Drop> getDrops() {
        return Collections.unmodifiableList(drops);
    }

    /** Son düşen eşya; döngüde henüz drop yoksa null */
    public Drop lastDrop() {
        return drops.isEmpty() ? null : drops.get(drops.size() - 1);
    }

    /** Döngüde kazanılan coin */
    public long getEarnedGold() {
        return earnedGold;
    }
}
