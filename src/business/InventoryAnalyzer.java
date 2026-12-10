package business;

import model.InventoryObject;
import model.SlotGrid;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Bir slot ızgarasını oyundan yakalar ve her slotu sınıflandırır.
 * Yakalama {@link CaptureGameWindow}, sınıflandırma {@link ISlotClassifier} ile yapılır;
 * ikisi de dışarıdan verildiği için farklı bir sınıflandırıcıyla kolayca değiştirilebilir.
 */
public class InventoryAnalyzer {

    private final CaptureGameWindow capture;
    private final ISlotClassifier classifier;

    public InventoryAnalyzer(CaptureGameWindow capture, ISlotClassifier classifier) {
        this.capture = capture;
        this.classifier = classifier;
    }

    /**
     * Izgarayı oyundan yakalayıp analiz eder.
     * Bekleme içerdiği için arayüz thread'inde değil, arka planda çağrılmalıdır.
     *
     * @return slotlar soldan sağa, yukarıdan aşağıya sırayla
     */
    public List<InventoryObject> analyze(SlotGrid grid) throws Exception {
        return analyze(grid, capture.capture(grid.getRegion()));
    }

    /** Daha önce yakalanmış bir bölge görüntüsünü analiz eder */
    public List<InventoryObject> analyze(SlotGrid grid, BufferedImage regionImage) {
        List<InventoryObject> slots = new ArrayList<>(grid.size());
        for (int i = 0; i < grid.size(); i++) {
            Rectangle r = grid.slotBounds(i);
            slots.add(classifier.classify(regionImage.getSubimage(r.x, r.y, r.width, r.height)));
        }
        return slots;
    }

    /**
     * Tanınan her eşyanın envanterdeki toplam adedini döndürür.
     * Üst üste konan eşyalarda yığınların adetleri toplanır; üst üste konmayan eşyalarda (ör. MS)
     * slotta adet yazmaz ve her slot 1 sayılır, böylece toplam eşyanın bulunduğu slot sayısı olur.
     * Eşyanın slotlarından birinin adedi okunamadıysa toplamı {@link SlotCountReader#UNREADABLE} olur.
     *
     * @return eşya tipine göre toplam adet; boş ve tanınmayan slotlar dahil edilmez
     */
    public static Map<InventoryObject.STATUS, Integer> totals(List<InventoryObject> slots) {
        Map<InventoryObject.STATUS, Integer> totals = new EnumMap<>(InventoryObject.STATUS.class);
        for (InventoryObject slot : slots) {
            InventoryObject.STATUS type = slot.getStatus();
            if (type == InventoryObject.STATUS.BLANK || type == InventoryObject.STATUS.ITEM) {
                continue;
            }
            int total = totals.getOrDefault(type, 0);
            boolean unreadable = total == SlotCountReader.UNREADABLE || slot.getCount() == SlotCountReader.UNREADABLE;
            totals.put(type, unreadable ? SlotCountReader.UNREADABLE : total + slot.getCount());
        }
        return totals;
    }

    /**
     * Verilen eşya tipleri arasından toplamı en az olanı döndürür (ör. bitmeye en yakın malzeme).
     * Envanterde hiç bulunmayan tip 0 sayılır; adedi okunamayan tip atlanır.
     *
     * @param totals {@link #totals(List)} sonucu
     * @param among  karşılaştırılacak eşya tipleri
     * @return en az olan tip ve adedi; karşılaştırılacak tip yoksa null
     */
    public static Map.Entry<InventoryObject.STATUS, Integer> lowest(Map<InventoryObject.STATUS, Integer> totals,
                                                                   Set<InventoryObject.STATUS> among) {
        Map.Entry<InventoryObject.STATUS, Integer> lowest = null;
        for (InventoryObject.STATUS type : among) {
            int total = totals.getOrDefault(type, 0);
            if (total == SlotCountReader.UNREADABLE) {
                continue;
            }
            if (lowest == null || total < lowest.getValue()) {
                lowest = Map.entry(type, total);
            }
        }
        return lowest;
    }
}
