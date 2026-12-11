package core;

import model.DailyEarnings;
import model.Drop;
import model.InventoryObject;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Günlük kazancın (coin ve droplar) kalıcı olarak saklandığı yer. Uygulaması altyapı katmanındadır
 * (Infrastructure.SqliteEarningsRepository); core yalnızca bu arayüzü bilir.
 * Her karakterin kaydı ayrı tutulur; karakter nickiyle belirtilir.
 * Gün, döngünün başladığı gündür: gece yarısını geçen bir döngünün kazancı başladığı güne yazılır.
 */
public interface IEarningsRepository {

    /**
     * Günün kaydını açar. Gün zaten açıksa dokunulmaz; böylece günün ilk Start saati korunur.
     *
     * @param character karakterin nicki
     * @param start     döngünün başladığı an
     */
    void startDay(String character, LocalDateTime start);

    /** Günün kazandığı coine ekler */
    void addCoin(String character, LocalDate day, long amount);

    /** Dropu günün kaydına ekler: eşyanın günlük adedi artar, drop zamanıyla birlikte saklanır */
    void addDrop(String character, LocalDate day, Drop drop);

    /** Karakterin günlük kaydı; o gün hiç Start yapılmadıysa null */
    DailyEarnings findDay(String character, LocalDate day);

    /**
     * Karakterin verilen günler arasındaki (ikisi de dahil) günlük drop adetleri (haftalık / aylık grafik için).
     *
     * @return gün sırasıyla her günün eşya başına drop adedi; drop olmayan gün haritada bulunmaz
     */
    Map<LocalDate, Map<InventoryObject.STATUS, Integer>> findDrops(String character, LocalDate from, LocalDate to);
}
