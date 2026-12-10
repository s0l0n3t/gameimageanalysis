package business;

import model.InventoryObject;

import java.awt.image.BufferedImage;

/**
 * Tek bir slotun görüntüsünden o slotta ne olduğunu çıkarır.
 * Şu an yalnızca boş/dolu ayrımı yapılıyor; ileride eşyanın adını veya adedini
 * tanıyan sınıflar bu arayüzü uygulayarak analize takılabilir.
 */
public interface ISlotClassifier {

    InventoryObject classify(BufferedImage slotImage);
}
