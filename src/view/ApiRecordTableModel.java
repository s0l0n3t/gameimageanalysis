package view;

import model.ApiCategory;
import model.ApiRecord;
import view.theme.LineIcon;
import view.theme.Theme;

import javax.swing.SortOrder;
import javax.swing.table.AbstractTableModel;
import java.awt.Color;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Gönderim tablosunun içeriği: REST API'ye gönderilen kayıtların bir sayfası, her satır bir kayıt.
 * Sütunlar {@link Column}'da tanımlıdır; yeni bir sütun için oraya bir satır eklemek yeterlidir.
 * Sıralama anahtarı olan sütunlar başlıklarına basılarak sıralanır: sırasız → artan → azalan → sırasız.
 */
public class ApiRecordTableModel extends AbstractTableModel {

    /** Zaman sütunundaki biçim */
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Tablonun sütunları: başlığı, başlık simgesi, genişliği, kayıttan okunan değeri ve sıralama anahtarı
     * (null: sıralanmaz); Detail kalan genişliği doldurur.
     */
    public enum Column {
        CATEGORY("Category", LineIcon.Shape.TAG, 90, record -> record.getCategory().getDisplayName(),
                record -> record.getCategory().getDisplayName()),
        TIME("Time", LineIcon.Shape.CLOCK, 70, record -> record.getTime().format(ApiRecordTableModel.TIME),
                ApiRecord::getTime),
        CHARACTER("Character", LineIcon.Shape.USER, 82, record -> record.getCharacter() == null ? "-" : record.getCharacter(),
                null),
        CODE("Code", LineIcon.Shape.HASH, 72, record -> record.getCode() == null ? "-" : record.getCode(),
                ApiRecord::getCode),
        DETAIL("Detail", LineIcon.Shape.TEXT, 76, ApiRecord::getDetail, null),
        STATUS("Status", LineIcon.Shape.CLOUD, 76, ApiRecord::getStatus, record -> record.getStatus().getDisplayName()),
        /** Satırın gönderilen verisini açan buton */
        LOGS("", null, 80, record -> "Logs", null);

        private final String title;
        private final LineIcon.Shape icon;
        private final int width;
        private final Function<ApiRecord, Object> value;
        private final Function<ApiRecord, Comparable<?>> sortKey;

        Column(String title, LineIcon.Shape icon, int width, Function<ApiRecord, Object> value,
               Function<ApiRecord, Comparable<?>> sortKey) {
            this.title = title;
            this.icon = icon;
            this.width = width;
            this.value = value;
            this.sortKey = sortKey;
        }

        /** Başlığına basılarak sıralanabilir mi */
        public boolean isSortable() {
            return sortKey != null;
        }

        /** Sütunun anahtarına göre sıralayıcı; anahtarı olmayan (ör. Code'u boş) kayıtlar her iki yönde de sonda kalır */
        @SuppressWarnings({"unchecked", "rawtypes"})
        private Comparator<ApiRecord> comparator(SortOrder order) {
            Comparator<Comparable> keys = order == SortOrder.DESCENDING ? Comparator.reverseOrder() : Comparator.naturalOrder();
            return Comparator.comparing((Function) sortKey, Comparator.nullsLast(keys));
        }

        /** Sütunun formdaki başlangıç genişliği */
        public int getWidth() {
            return width;
        }

        /** Başlıktaki simge; yoksa null */
        public LineIcon.Shape getIcon() {
            return icon;
        }
    }

    /** Category hücresindeki yazının ve simgenin rengi (temadaki durum renkleri) */
    public static Color categoryColor(ApiCategory category) {
        return switch (category) {
            case DROP -> Theme.SUCCESS_FG;
            case ERROR -> Theme.FAILED_FG;
            case WARNING -> Theme.WARNING_FG;
            case INFO -> Theme.LINK;
            case DAILY -> Theme.TEXT_SECONDARY;
        };
    }

    /** Category hücresinde yazının solundaki simge */
    public static LineIcon.Shape categoryIcon(ApiCategory category) {
        return switch (category) {
            case DROP -> LineIcon.Shape.BOX;
            case ERROR -> LineIcon.Shape.ERROR;
            case WARNING -> LineIcon.Shape.WARNING;
            case INFO -> LineIcon.Shape.INFO;
            case DAILY -> LineIcon.Shape.CALENDAR;
        };
    }

    private List<ApiRecord> rows = List.of();
    /** Sıralanan sütun; sıralama yoksa null */
    private Column sortColumn;
    private SortOrder sortOrder = SortOrder.UNSORTED;

    /**
     * Sütunun başlığına basılınca: başka sütunsa o sütuna göre artan, aynı sütunsa sırasıyla azalan ve sırasız olur.
     * Sıralanmayan sütunlarda bir şey yapmaz.
     */
    public void toggleSort(int column) {
        Column clicked = Column.values()[column];
        if (!clicked.isSortable()) {
            return;
        }
        if (clicked != sortColumn) {
            sortColumn = clicked;
            sortOrder = SortOrder.ASCENDING;
        } else {
            sortOrder = switch (sortOrder) {
                case ASCENDING -> SortOrder.DESCENDING;
                case DESCENDING -> SortOrder.UNSORTED;
                case UNSORTED -> SortOrder.ASCENDING;
            };
        }
    }

    /** Sütunun sıralama durumu (başlıktaki ok bunu gösterir) */
    public SortOrder sortOrder(int column) {
        return Column.values()[column] == sortColumn ? sortOrder : SortOrder.UNSORTED;
    }

    /**
     * Kayıtları seçili sütuna göre sıralar (sayfalara bölünmeden önce, tüm kayıtlar üzerinde).
     * Sırasızken kayıtlar geldiği sırada (en yeni üstte) kalır; eşit anahtarlı kayıtlar da bu sırayı korur.
     */
    public List<ApiRecord> sort(List<ApiRecord> records) {
        if (sortColumn == null || sortOrder == SortOrder.UNSORTED) {
            return records;
        }
        return records.stream().sorted(sortColumn.comparator(sortOrder)).toList();
    }

    /** Tabloda gösterilecek kayıtlar (bir sayfa) */
    public void setRows(List<ApiRecord> rows) {
        this.rows = rows;
        fireTableDataChanged();
    }

    /** Satırdaki kayıt */
    public ApiRecord recordAt(int row) {
        return rows.get(row);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return Column.values().length;
    }

    @Override
    public String getColumnName(int column) {
        return Column.values()[column].title;
    }

    @Override
    public Object getValueAt(int row, int column) {
        return Column.values()[column].value.apply(rows.get(row));
    }
}
