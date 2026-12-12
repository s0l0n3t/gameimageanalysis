package view.theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * İnce çizgili, uçları yuvarlak küçük simgeler (tablo başlıkları ve kategoriler için).
 * 16 birimlik ızgarada çizilir ve istenen boya ölçeklenir; yeni bir simge için {@link Shape}'e bir değer eklemek yeterlidir.
 */
public class LineIcon implements Icon {

    /** Simgenin çizimi */
    public enum Shape {
        /** Etiket (kategori) */
        TAG {
            @Override
            void draw(Graphics2D g) {
                g.draw(polygon(2, 2, 8.5f, 2, 14, 7.5f, 7.5f, 14, 2, 8.5f));
                g.fill(new Ellipse2D.Float(4.6f, 4.6f, 2, 2));
            }
        },
        /** Saat (zaman) */
        CLOCK {
            @Override
            void draw(Graphics2D g) {
                g.draw(new Ellipse2D.Float(1.5f, 1.5f, 13, 13));
                g.draw(polyline(8, 4.5f, 8, 8, 10.5f, 9.5f));
            }
        },
        /** Kişi (karakter) */
        USER {
            @Override
            void draw(Graphics2D g) {
                g.draw(new Ellipse2D.Float(5, 1.5f, 6, 6));
                g.draw(new Arc2D.Float(2, 9.5f, 12, 10, 0, 180, Arc2D.OPEN));
            }
        },
        /** Diyez (kod) */
        HASH {
            @Override
            void draw(Graphics2D g) {
                g.draw(new Line2D.Float(6, 2, 4.5f, 14));
                g.draw(new Line2D.Float(11.5f, 2, 10, 14));
                g.draw(new Line2D.Float(2.5f, 5.5f, 14, 5.5f));
                g.draw(new Line2D.Float(2, 10.5f, 13.5f, 10.5f));
            }
        },
        /** Metin satırları (açıklama) */
        TEXT {
            @Override
            void draw(Graphics2D g) {
                g.draw(new Line2D.Float(2, 4, 14, 4));
                g.draw(new Line2D.Float(2, 8, 14, 8));
                g.draw(new Line2D.Float(2, 12, 9, 12));
            }
        },
        /** Bulut (gönderim durumu) */
        CLOUD {
            @Override
            void draw(Graphics2D g) {
                Area cloud = new Area(new RoundRectangle2D.Float(1.5f, 7.5f, 13, 6, 6, 6));
                cloud.add(new Area(new Ellipse2D.Float(3.5f, 3, 7, 7)));
                cloud.add(new Area(new Ellipse2D.Float(7.5f, 5.5f, 5, 5)));
                g.draw(cloud);
            }
        },
        /** Bilgi (info kaydı) */
        INFO {
            @Override
            void draw(Graphics2D g) {
                g.draw(new Ellipse2D.Float(1.5f, 1.5f, 13, 13));
                g.fill(new Ellipse2D.Float(7.1f, 4.3f, 1.8f, 1.8f));
                g.draw(new Line2D.Float(8, 7.5f, 8, 11.5f));
            }
        },
        /** Üçgen ünlem (uyarı kaydı) */
        WARNING {
            @Override
            void draw(Graphics2D g) {
                g.draw(polygon(8, 1.8f, 14.5f, 13.8f, 1.5f, 13.8f));
                g.draw(new Line2D.Float(8, 6.5f, 8, 9.5f));
                g.fill(new Ellipse2D.Float(7.15f, 11, 1.7f, 1.7f));
            }
        },
        /** Çarpılı daire (hata kaydı) */
        ERROR {
            @Override
            void draw(Graphics2D g) {
                g.draw(new Ellipse2D.Float(1.5f, 1.5f, 13, 13));
                g.draw(new Line2D.Float(5.7f, 5.7f, 10.3f, 10.3f));
                g.draw(new Line2D.Float(10.3f, 5.7f, 5.7f, 10.3f));
            }
        },
        /** Çarpı (kapatma) */
        CLOSE {
            @Override
            void draw(Graphics2D g) {
                g.draw(new Line2D.Float(3, 3, 13, 13));
                g.draw(new Line2D.Float(13, 3, 3, 13));
            }
        },
        /** Wifi (bağlantı var) */
        WIFI {
            @Override
            void draw(Graphics2D g) {
                g.fill(waves());
                g.fill(wave(3.35f));
            }
        },
        /** Ortasında ünlem olan wifi (bağlantı yok) */
        WIFI_OFF {
            @Override
            void draw(Graphics2D g) {
                Area waves = waves();
                waves.subtract(new Area(new Rectangle2D.Float(6.4f, 0, 3.2f, 16))); // ünlemin iki yanındaki boşluk
                g.fill(waves);
                g.draw(new Line2D.Float(8, 2, 8, 9.7f));
                g.fill(new Ellipse2D.Float(6.9f, 11.5f, 2.2f, 2.2f));
            }
        },
        /** Kutu (drop kaydı) */
        BOX {
            @Override
            void draw(Graphics2D g) {
                g.draw(new RoundRectangle2D.Float(1.5f, 2.5f, 13, 4, 2, 2));
                g.draw(polyline(2.5f, 6.5f, 2.5f, 13.5f, 13.5f, 13.5f, 13.5f, 6.5f));
                g.draw(new Line2D.Float(6.5f, 9.5f, 9.5f, 9.5f));
            }
        },
        /** Yukarı ve aşağı oklar yan yana (sıralanabilir, sıralı değil) */
        SORT {
            @Override
            void draw(Graphics2D g) {
                g.draw(new Line2D.Float(5, 3, 5, 13));
                g.draw(polyline(2, 6, 5, 3, 8, 6));
                g.draw(new Line2D.Float(11, 3, 11, 13));
                g.draw(polyline(8, 10, 11, 13, 14, 10));
            }
        },
        /** Yukarı ok (artan sıralama) */
        SORT_UP {
            @Override
            void draw(Graphics2D g) {
                g.draw(new Line2D.Float(8, 3, 8, 13));
                g.draw(polyline(4, 7, 8, 3, 12, 7));
            }
        },
        /** Aşağı ok (azalan sıralama) */
        SORT_DOWN {
            @Override
            void draw(Graphics2D g) {
                g.draw(new Line2D.Float(8, 3, 8, 13));
                g.draw(polyline(4, 9, 8, 13, 12, 9));
            }
        },
        /** Takvim (günlük özet) */
        CALENDAR {
            @Override
            void draw(Graphics2D g) {
                g.draw(new RoundRectangle2D.Float(1.5f, 3, 13, 11.5f, 3, 3));
                g.draw(new Line2D.Float(1.5f, 6.8f, 14.5f, 6.8f));
                g.draw(new Line2D.Float(5, 1.5f, 5, 4.5f));
                g.draw(new Line2D.Float(11, 1.5f, 11, 4.5f));
            }
        };

        /** 16 birimlik ızgarada çizer */
        abstract void draw(Graphics2D g);

        /** Wifi işaretinin iki yayı */
        private static Area waves() {
            Area waves = wave(11);
            waves.subtract(wave(9));
            waves.add(wave(7.2f));
            waves.subtract(wave(5.2f));
            return waves;
        }

        /** Wifi işaretinin alt ucundan yukarı açılan dilim */
        private static Area wave(float radius) {
            return new Area(new Arc2D.Float(8 - radius, 13.5f - radius, 2 * radius, 2 * radius, 45, 90, Arc2D.PIE));
        }

        private static Path2D polyline(float... points) {
            Path2D.Float path = new Path2D.Float();
            path.moveTo(points[0], points[1]);
            for (int i = 2; i < points.length; i += 2) {
                path.lineTo(points[i], points[i + 1]);
            }
            return path;
        }

        private static Path2D polygon(float... points) {
            Path2D path = polyline(points);
            path.closePath();
            return path;
        }
    }

    /** Izgaranın birim sayısı */
    private static final float GRID = 16f;
    /** Çizgi kalınlığı (ızgara biriminde) */
    private static final float STROKE = 1.4f;

    private final Shape shape;
    private final Color color;
    private final int size;

    public LineIcon(Shape shape, Color color, int size) {
        this.shape = shape;
        this.color = color;
        this.size = size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.scale(size / GRID, size / GRID);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(STROKE, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        shape.draw(g2);
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
