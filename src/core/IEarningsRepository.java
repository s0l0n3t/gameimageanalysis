package core;

import model.InventoryObject;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Günlük kazancın (coin ve droplar) kalıcı olarak saklandığı yer. Uygulaması altyapı katmanındadır
 * (Infrastructure.SqliteEarningsRepository); core yalnızca bu arayüzü bilir.
 * Gün, döngünün başladığı gündür: gece yarısını geçen bir döngünün kazancı başladığı güne yazılır.
 */
public interface IEarningsRepository {

    /**
     * Günün kaydını açar. Gün zaten açıksa dokunulmaz; böylece günün ilk Start saati korunur.
     *
     * @param start döngünün başladığı an
     */
    void startDay(LocalDateTime start);

    /** Günün kazandığı coine ekler */
    void addCoin(LocalDate day, long amount);

    /** Günün o eşyadan düşen adedine ekler */
    void addDrop(LocalDate day, InventoryObject.STATUS item, int count);
}
