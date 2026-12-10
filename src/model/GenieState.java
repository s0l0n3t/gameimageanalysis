package model;

/**
 * Oyunun Genie'sinin (bot) durumu.
 * <p>
 * Her durum, "Knight Genie" panelindeki başlat/durdur düğmesinin o durumdaki görünüşüyle tanımlanır.
 * Görünüşün oyundan alınmış görüntüsü {@code resources/genie/<ENUM_ADI>.png} dosyasındadır
 * (ekranda aranır). Yeni bir durum için bu enum'a bir satır ve görüntüsünü eklemek yeterlidir.
 */
public enum GenieState {

    /** Genie çalışıyor: düğmede turuncu kare (durdur) */
    ACTIVE,

    /** Genie durmuş: düğmede turuncu üçgen (başlat) */
    INACTIVE,

    /** Düğme ekranda bulunamadı (panel kapalı ya da üstünde başka bir pencere var); durum bilinmiyor */
    UNKNOWN
}
