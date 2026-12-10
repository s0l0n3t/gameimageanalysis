package business;

import model.InventoryObject;

import java.awt.image.BufferedImage;

/**
 * Slotu üç adımda sınıflandırır; her adım ayrı bir sınıfın işidir:
 * <ol>
 *     <li>Boş mu? ({@link EmptyISlotClassifier}) — ucuz parlaklık kontrolü, boşsa diğer adımlar atlanır</li>
 *     <li>Hangi eşya? ({@link ItemIconRecognizer}) — ikon şablonlarıyla karşılaştırma</li>
 *     <li>Kaç adet? ({@link SlotCountReader}) — sol alttaki rakamları okuma</li>
 * </ol>
 * Bu sınıf yalnızca adımları sırayla çalıştırıp sonucu {@link InventoryObject} olarak birleştirir.
 */
public class ItemISlotClassifier implements ISlotClassifier {

    private final ISlotClassifier emptyCheck;
    private final ItemIconRecognizer iconRecognizer;
    private final SlotCountReader countReader;

    public ItemISlotClassifier() {
        this(new EmptyISlotClassifier(), new ItemIconRecognizer(), new SlotCountReader());
    }

    public ItemISlotClassifier(ISlotClassifier emptyCheck, ItemIconRecognizer iconRecognizer,
                               SlotCountReader countReader) {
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
        return new InventoryObject(type.getDisplayName(), countReader.read(slotImage), type);
    }
}
