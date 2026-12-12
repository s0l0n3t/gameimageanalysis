package core;

import model.ApiRecord;
import model.Drop;
import model.InventoryObject;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Döngü boyunca düşen eşyaları ve kazanılan coini bellekte tutar.
 * <p>
 * Her kontrolde envanterdeki toplamlar bir önceki kontrolle karşılaştırılır:
 * izlenen bir eşyanın toplamı arttıysa artış kadar bir {@link Drop} kaydedilir, coin arttıysa artış kazanca eklenir.
 * Azalmalar (eşya kullanmak, coin harcamak) drop ya da kazancı düşürmez, yalnızca yeni karşılaştırma noktası olur.
 * Okunamayan değerler o kontrolde atlanır. Döngünün ilk kontrolü yalnızca başlangıç noktasıdır.
 * <p>
 * Bulunan her artış {@link IEarningsRepository}'ye karakterin kaydına da yazılır (günlük kazanç).
 * Gün, döngünün başladığı gündür.
 * Her drop ayrıca {@link IAppLogger} ile log dosyasına yazılır ve {@link ApiPublisher} ile REST API'ye gönderilir.
 * Depoya yazım {@link #update} içinde yapılır; bu yüzden update arka planda çağrılmalıdır.
 */
public class DropTracker {

    /** Drop olarak izlenen eşyalar */
    private final Set<InventoryObject.STATUS> tracked;
    /** İzlenen eşyaların son kontroldeki toplamı */
    private final Map<InventoryObject.STATUS, Integer> lastTotals = new EnumMap<>(InventoryObject.STATUS.class);
    /** Döngüde düşen eşyalar, düştükleri sırayla */
    private final List<Drop> drops = new CopyOnWriteArrayList<>(); // arka planda eklenirken arayüz okuyabilir
    /** Son kontroldeki coin; henüz okunmadıysa {@link GoldReader#UNREADABLE} */
    private long lastGold = GoldReader.UNREADABLE;
    /** Döngüde kazanılan coin (yalnızca artışlar) */
    private long earnedGold;
    /** Günlük kazancın kalıcı olarak yazıldığı yer */
    private final IEarningsRepository repository;
    /** Dropların yazıldığı log */
    private final IAppLogger logger;
    /** Dropların REST API'ye gönderildiği yayıncı */
    private final ApiPublisher publisher;
    /** Döngünün başladığı an; kazanç bu anın gününe yazılır */
    private LocalDateTime start;
    /** Döngünün günü depoda açıldı mı (ilk kontrolde açılır) */
    private boolean dayStarted;

    /**
     * @param tracked    drop olarak izlenecek eşyalar
     * @param repository günlük kazancın yazılacağı yer
     * @param logger     dropların yazılacağı log
     * @param publisher  dropların REST API'ye gönderileceği yayıncı
     */
    public DropTracker(Set<InventoryObject.STATUS> tracked, IEarningsRepository repository, IAppLogger logger,
                       ApiPublisher publisher) {
        this.tracked = tracked;
        this.repository = repository;
        this.logger = logger;
        this.publisher = publisher;
    }

    /**
     * Yeni döngü: droplar, kazanç ve karşılaştırma noktaları silinir.
     * Günün depodaki kaydı ilk kontrolde açılır (disk yazımı arayüz thread'inde yapılmasın).
     *
     * @param start döngünün başladığı an
     */
    public void reset(LocalDateTime start) {
        this.start = start;
        dayStarted = false;
        lastTotals.clear();
        drops.clear();
        lastGold = GoldReader.UNREADABLE;
        earnedGold = 0;
    }

    /**
     * Bir kontrolün sonucunu işler.
     *
     * @param character karakterin nicki; kazanç bu karakterin kaydına yazılır
     * @param totals    eşya türüne göre envanterdeki toplamlar ({@link InventoryAnalyzer#totals})
     * @param gold      envanterdeki coin; okunamadıysa {@link GoldReader#UNREADABLE}
     */
    public void update(String character, Map<InventoryObject.STATUS, Integer> totals, long gold) {
        LocalDateTime now = LocalDateTime.now();
        LocalDate day = start.toLocalDate();
        if (!dayStarted) {
            repository.startDay(character, start);
            dayStarted = true;
        }
        for (InventoryObject.STATUS type : tracked) {
            int total = totals.getOrDefault(type, 0);
            if (total == SlotCountReader.UNREADABLE) {
                continue;
            }
            Integer last = lastTotals.put(type, total);
            if (last != null && total > last) {
                Drop drop = new Drop(type, total - last, now);
                repository.addDrop(character, day, drop);
                drops.add(drop);
                publisher.publish(ApiRecord.drop(character, drop, total));
                logger.info("Drop: " + type + " +" + (total - last) + " (envanterde " + total + ")");
            }
        }
        if (gold != GoldReader.UNREADABLE) {
            if (lastGold != GoldReader.UNREADABLE && gold > lastGold) {
                repository.addCoin(character, day, gold - lastGold);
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

    /** Döngüde verilen eşyadan düşen toplam adet */
    public int countOf(InventoryObject.STATUS type) {
        return drops.stream().filter(drop -> drop.getType() == type).mapToInt(Drop::getCount).sum();
    }

    /** Döngüde kazanılan coin */
    public long getEarnedGold() {
        return earnedGold;
    }
}
