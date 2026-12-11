package view;

import model.ApiCategory;
import model.ApiRecord;
import view.theme.LineIcon;
import view.theme.Theme;

import javax.swing.table.AbstractTableModel;
import java.awt.Color;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;

/**
 * Gönderim tablosunun içeriği: REST API'ye gönderilen kayıtların bir sayfası, her satır bir kayıt.
 * Sütunlar {@link Column}'da tanımlıdır; yeni bir sütun için oraya bir satır eklemek yeterlidir.
 */
public class ApiRecordTableModel extends AbstractTableModel {

    /** Zaman sütunundaki biçim */
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    /** Tablonun sütunları: başlığı, başlık simgesi, genişliği ve kayıttan okunan değeri; Detail kalan genişliği doldurur */
    public enum Column {
        CATEGORY("Category", LineIcon.Shape.TAG, 84, record -> record.getCategory().getDisplayName()),
        TIME("Time", LineIcon.Shape.CLOCK, 62, record -> record.getTime().format(ApiRecordTableModel.TIME)),
        CHARACTER("Character", LineIcon.Shape.USER, 90, record -> record.getCharacter() == null ? "-" : record.getCharacter()),
        CODE("Code", LineIcon.Shape.HASH, 56, record -> record.getCode() == null ? "-" : record.getCode()),
        DETAIL("Detail", LineIcon.Shape.TEXT, 100, ApiRecord::getDetail),
        STATUS("Status", LineIcon.Shape.CLOUD, 66, ApiRecord::getStatus),
        /** Satırın gönderilen verisini açan buton */
        LOGS("", null, 82, record -> "Logs");

        private final String title;
        private final LineIcon.Shape icon;
        private final int width;
        private final Function<ApiRecord, Object> value;

        Column(String title, LineIcon.Shape icon, int width, Function<ApiRecord, Object> value) {
            this.title = title;
            this.icon = icon;
            this.width = width;
            this.value = value;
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
