package model;

import lombok.Getter;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Bir günün kazancı: günün ilk Start anı, kazanılan coin, eşya başına düşen drop adedi ve dropların kendisi (anlarıyla).
 * Gün, döngünün başladığı gündür (gece yarısını geçen döngü başladığı güne sayılır).
 */
@Getter
public class DailyEarnings {

    /** Günün ilk Start anı */
    private final LocalDateTime firstStart;
    private final long coin;
    /** Eşya türüne göre gün içinde düşen adet */
    private final Map<InventoryObject.STATUS, Integer> drops;
    /** Gün içindeki droplar, düştükleri sırayla */
    private final List<Drop> dropEvents;

    public DailyEarnings(LocalDateTime firstStart, long coin, Map<InventoryObject.STATUS, Integer> drops,
                         List<Drop> dropEvents) {
        this.firstStart = firstStart;
        this.coin = coin;
        this.drops = drops;
        this.dropEvents = dropEvents;
    }

    /** Saatlik serinin ilk saati: günün ilk Start'ının saat başı */
    public LocalDateTime firstHour() {
        return firstStart.truncatedTo(ChronoUnit.HOURS);
    }

    /**
     * Saat başına düşen drop adedi (tüm eşyalar toplamı): {@link #firstHour()}'dan verilen anın saatine kadar,
     * her saat için bir değer. Drop olmayan saatler 0'dır.
     *
     * @param until serinin son saatini belirleyen an (genellikle şu an)
     */
    public List<Integer> hourlyDropCounts(LocalDateTime until) {
        int hours = (int) Duration.between(firstHour(), until.truncatedTo(ChronoUnit.HOURS)).toHours() + 1;
        List<Integer> counts = new ArrayList<>(Collections.nCopies(Math.max(hours, 1), 0));
        for (Drop drop : dropEvents) {
            int hour = (int) Duration.between(firstHour(), drop.getTime()).toHours();
            if (hour >= 0 && hour < counts.size()) {
                counts.set(hour, counts.get(hour) + drop.getCount());
            }
        }
        return counts;
    }
}
