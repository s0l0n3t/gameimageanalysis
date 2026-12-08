package business;

import model.InventoryObject;
import model.SlotGrid;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Bir slot ızgarasını oyundan yakalar ve her slotu sınıflandırır.
 * Yakalama {@link captureGameWindow}, sınıflandırma {@link slotClassifier} ile yapılır;
 * ikisi de dışarıdan verildiği için farklı bir sınıflandırıcıyla kolayca değiştirilebilir.
 */
public class inventoryAnalyzer {

    private final captureGameWindow capture;
    private final slotClassifier classifier;

    public inventoryAnalyzer(captureGameWindow capture, slotClassifier classifier) {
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
}
