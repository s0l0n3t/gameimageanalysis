package business;

import model.InventoryObject;

import java.awt.image.BufferedImage;

/**
 * Slotu üç adımda sınıflandırır; her adım ayrı bir sınıfın işidir:
 * <ol>
 *     <li>Boş mu? ({@link emptySlotClassifier}) — ucuz parlaklık kontrolü, boşsa diğer adımlar atlanır</li>
 *     <li>Hangi eşya? ({@link itemIconRecognizer}) — ikon şablonlarıyla karşılaştırma</li>
 *     <li>Kaç adet? ({@link slotCountReader}) — sol alttaki rakamları okuma</li>
 * </ol>
 * Bu sınıf yalnızca adımları sırayla çalıştırıp sonucu {@link InventoryObject} olarak birleştirir.
 */
public class itemSlotClassifier implements slotClassifier {

    private final slotClassifier emptyCheck;
    private final itemIconRecognizer iconRecognizer;
    private final slotCountReader countReader;

    public itemSlotClassifier() {
        this(new emptySlotClassifier(), new itemIconRecognizer(), new slotCountReader());
    }

    public itemSlotClassifier(slotClassifier emptyCheck, itemIconRecognizer iconRecognizer,
                              slotCountReader countReader) {
        this.emptyCheck = emptyCheck;
        this.iconRecognizer = iconRecognizer;
        this.countReader = countReader;
    }

    @Override
    public InventoryObject classify(BufferedImage slotImage) {
        InventoryObject empty = emptyCheck.classify(slotImage);
        if (empty.getStatus() == InventoryObject.STATUS.BLANK) {
            return empty;
        }

        InventoryObject.STATUS type = iconRecognizer.recognize(slotImage);
        String name = type == InventoryObject.STATUS.ITEM ? "" : type.name();
        return new InventoryObject(name, countReader.read(slotImage), type);
    }
}
