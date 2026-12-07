package cunoc.compi2.c3d_resistance.ui.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

public final class Icons {

    private static final Color FOLDER = new Color(0xE3B341);
    private static final Color FOLDER_DARK = new Color(0xC99525);
    private static final Color DOCUMENT = new Color(0x9AA4B2);
    private static final Color ACCENT = new Color(0x4C8DFF);
    private static final Color DANGER = new Color(0xE06C5A);
    private static final Color SUCCESS = new Color(0x3FB27F);
    private static final Color WARNING = new Color(0xE3A33B);
    private static final Color MUTED = new Color(0x8A94A6);

    private Icons() {
    }

    public static Icon app(int size) {
        return new ShapeIcon(Kind.APP, size, ACCENT);
    }

    public static Icon file(String extension) {
        return file(extension, 16);
    }

    public static Icon file(String extension, int size) {
        return new ShapeIcon(Kind.FILE, size, colorFor(extension));
    }

    public static Icon folder() {
        return folder(16);
    }

    public static Icon folder(int size) {
        return new ShapeIcon(Kind.FOLDER, size, FOLDER);
    }

    public static Icon newFile() {
        return new ShapeIcon(Kind.NEW_FILE, 18, SUCCESS);
    }

    public static Icon newFolder() {
        return new ShapeIcon(Kind.NEW_FOLDER, 18, FOLDER);
    }

    public static Icon save() {
        return new ShapeIcon(Kind.SAVE, 18, ACCENT);
    }

    public static Icon compile() {
        return new ShapeIcon(Kind.COMPILE, 18, SUCCESS);
    }

    public static Icon run() {
        return new ShapeIcon(Kind.RUN, 18, SUCCESS);
    }

    public static Icon sun() {
        return new ShapeIcon(Kind.SUN, 18, WARNING);
    }

    public static Icon moon() {
        return new ShapeIcon(Kind.MOON, 18, new Color(0x8FA6E8));
    }

    public static Icon gear() {
        return new ShapeIcon(Kind.GEAR, 18, MUTED);
    }

    public static Icon refresh() {
        return new ShapeIcon(Kind.REFRESH, 18, ACCENT);
    }

    public static Icon close() {
        return new ShapeIcon(Kind.CLOSE, 12, MUTED);
    }

    public static Icon search() {
        return new ShapeIcon(Kind.SEARCH, 16, MUTED);
    }

    public static Icon trash() {
        return new ShapeIcon(Kind.TRASH, 16, DANGER);
    }

    public static Icon copy() {
        return new ShapeIcon(Kind.COPY, 16, ACCENT);
    }

    public static Icon download() {
        return new ShapeIcon(Kind.DOWNLOAD, 16, ACCENT);
    }

    public static Icon info() {
        return new ShapeIcon(Kind.INFO, 18, ACCENT);
    }

    public static Icon warning() {
        return new ShapeIcon(Kind.WARNING, 16, WARNING);
    }

    public static Icon error() {
        return new ShapeIcon(Kind.ERROR, 16, DANGER);
    }

    public static Icon success() {
        return new ShapeIcon(Kind.SUCCESS, 16, SUCCESS);
    }

    public static Icon chevronDown() {
        return new ShapeIcon(Kind.CHEVRON_DOWN, 12, MUTED);
    }

    public static Icon chevronRight() {
        return new ShapeIcon(Kind.CHEVRON_RIGHT, 12, MUTED);
    }

    public static Icon code() {
        return new ShapeIcon(Kind.CODE, 18, ACCENT);
    }

    public static Icon table() {
        return new ShapeIcon(Kind.TABLE, 16, ACCENT);
    }

    public static Icon terminal() {
        return new ShapeIcon(Kind.TERMINAL, 16, SUCCESS);
    }

    public static Icon list() {
        return new ShapeIcon(Kind.LIST, 16, ACCENT);
    }

    private static Color colorFor(String extension) {
        if (extension == null) {
            return DOCUMENT;
        }
        return switch (extension.toLowerCase()) {
            case "y" -> new Color(0xE06C5A);
            case "z" -> new Color(0x4C8DFF);
            case "pig" -> new Color(0x3FB27F);
            case "c" -> new Color(0x6C8CD5);
            case "s" -> new Color(0xE3A33B);
            default -> DOCUMENT;
        };
    }

    private enum Kind {
        APP, FILE, FOLDER, NEW_FILE, NEW_FOLDER, SAVE, COMPILE, RUN, SUN, MOON, GEAR,
        REFRESH, CLOSE, SEARCH, TRASH, COPY, DOWNLOAD, INFO, WARNING, ERROR, SUCCESS,
        CHEVRON_DOWN, CHEVRON_RIGHT, CODE, TABLE, TERMINAL, LIST
    }

    private static final class ShapeIcon implements Icon {

        private final Kind kind;
        private final int size;
        private final Color color;

        private ShapeIcon(Kind kind, int size, Color color) {
            this.kind = kind;
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            float stroke = Math.max(1.4f, (float) (size * 0.09));
            g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            double w = size;
            double h = size;
            switch (kind) {
                case APP -> paintApp(g2, w, h);
                case FILE -> paintDocument(g2, w, h, color);
                case FOLDER -> paintFolder(g2, w, h);
                case NEW_FILE -> paintNewFile(g2, w, h);
                case NEW_FOLDER -> paintNewFolder(g2, w, h);
                case SAVE -> paintSave(g2, w, h);
                case COMPILE -> paintPlayCircle(g2, w, h, color);
                case RUN -> paintPlayCircle(g2, w, h, color);
                case SUN -> paintSun(g2, w, h);
                case MOON -> paintMoon(g2, w, h);
                case GEAR -> paintGear(g2, w, h);
                case REFRESH -> paintRefresh(g2, w, h);
                case CLOSE -> paintClose(g2, w, h);
                case SEARCH -> paintSearch(g2, w, h);
                case TRASH -> paintTrash(g2, w, h);
                case COPY -> paintCopy(g2, w, h);
                case DOWNLOAD -> paintDownload(g2, w, h);
                case INFO -> paintInfo(g2, w, h);
                case WARNING -> paintWarning(g2, w, h);
                case ERROR -> paintError(g2, w, h);
                case SUCCESS -> paintSuccess(g2, w, h);
                case CHEVRON_DOWN -> paintChevron(g2, w, h, false);
                case CHEVRON_RIGHT -> paintChevron(g2, w, h, true);
                case CODE -> paintCode(g2, w, h);
                case TABLE -> paintTable(g2, w, h);
                case TERMINAL -> paintTerminal(g2, w, h);
                case LIST -> paintList(g2, w, h);
            }
            g2.dispose();
        }
    }

    private static void paintApp(Graphics2D g2, double w, double h) {
        g2.setColor(ACCENT);
        g2.fill(new RoundRectangle2D.Double(w * 0.08, h * 0.08, w * 0.84, h * 0.84, w * 0.26, h * 0.26));
        g2.setColor(Color.WHITE);
        g2.drawLine((int) (w * 0.38), (int) (h * 0.38), (int) (w * 0.27), (int) (h * 0.50));
        g2.drawLine((int) (w * 0.27), (int) (h * 0.50), (int) (w * 0.38), (int) (h * 0.62));
        g2.drawLine((int) (w * 0.62), (int) (h * 0.38), (int) (w * 0.73), (int) (h * 0.50));
        g2.drawLine((int) (w * 0.73), (int) (h * 0.50), (int) (w * 0.62), (int) (h * 0.62));
        g2.drawLine((int) (w * 0.56), (int) (h * 0.30), (int) (w * 0.44), (int) (h * 0.70));
    }

    private static void paintDocument(Graphics2D g2, double w, double h, Color color) {
        double left = w * 0.24;
        double right = w * 0.76;
        double top = h * 0.12;
        double bottom = h * 0.88;
        double fold = w * 0.20;
        Path2D page = new Path2D.Double();
        page.moveTo(left, top);
        page.lineTo(right - fold, top);
        page.lineTo(right, top + fold);
        page.lineTo(right, bottom);
        page.lineTo(left, bottom);
        page.closePath();
        g2.setColor(color);
        g2.fill(page);
        Path2D corner = new Path2D.Double();
        corner.moveTo(right - fold, top);
        corner.lineTo(right - fold, top + fold);
        corner.lineTo(right, top + fold);
        corner.closePath();
        g2.setColor(darker(color));
        g2.fill(corner);
    }

    private static void paintFolder(Graphics2D g2, double w, double h) {
        double left = w * 0.12;
        double right = w * 0.88;
        double top = h * 0.30;
        double bottom = h * 0.82;
        Path2D folder = new Path2D.Double();
        folder.moveTo(left, top);
        folder.lineTo(w * 0.42, top);
        folder.lineTo(w * 0.50, top + h * 0.10);
        folder.lineTo(right, top + h * 0.10);
        folder.lineTo(right, bottom);
        folder.lineTo(left, bottom);
        folder.closePath();
        g2.setColor(FOLDER);
        g2.fill(folder);
        g2.setColor(FOLDER_DARK);
        g2.drawLine((int) left, (int) (top + h * 0.10), (int) right, (int) (top + h * 0.10));
    }

    private static void paintNewFile(Graphics2D g2, double w, double h) {
        paintDocument(g2, w, h, DOCUMENT);
        double cx = w * 0.76;
        double cy = h * 0.76;
        double r = w * 0.22;
        g2.setColor(SUCCESS);
        g2.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g2.setColor(Color.WHITE);
        g2.drawLine((int) (cx - r * 0.55), (int) cy, (int) (cx + r * 0.55), (int) cy);
        g2.drawLine((int) cx, (int) (cy - r * 0.55), (int) cx, (int) (cy + r * 0.55));
    }

    private static void paintNewFolder(Graphics2D g2, double w, double h) {
        paintFolder(g2, w, h);
        double cx = w * 0.76;
        double cy = h * 0.76;
        double r = w * 0.22;
        g2.setColor(SUCCESS);
        g2.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g2.setColor(Color.WHITE);
        g2.drawLine((int) (cx - r * 0.55), (int) cy, (int) (cx + r * 0.55), (int) cy);
        g2.drawLine((int) cx, (int) (cy - r * 0.55), (int) cx, (int) (cy + r * 0.55));
    }

    private static void paintSave(Graphics2D g2, double w, double h) {
        g2.setColor(ACCENT);
        g2.fill(new RoundRectangle2D.Double(w * 0.14, h * 0.12, w * 0.72, h * 0.76, w * 0.10, h * 0.10));
        g2.setColor(Color.WHITE);
        g2.fill(new RoundRectangle2D.Double(w * 0.30, h * 0.12, w * 0.40, h * 0.34, w * 0.04, h * 0.04));
        g2.fill(new RoundRectangle2D.Double(w * 0.28, h * 0.56, w * 0.44, h * 0.32, w * 0.04, h * 0.04));
        g2.setColor(ACCENT);
        g2.fill(new RoundRectangle2D.Double(w * 0.36, h * 0.22, w * 0.28, h * 0.10, w * 0.02, h * 0.02));
    }

    private static void paintPlayCircle(Graphics2D g2, double w, double h, Color color) {
        g2.setColor(color);
        g2.fill(new Ellipse2D.Double(w * 0.10, h * 0.10, w * 0.80, h * 0.80));
        g2.setColor(Color.WHITE);
        Path2D triangle = new Path2D.Double();
        triangle.moveTo(w * 0.42, h * 0.32);
        triangle.lineTo(w * 0.42, h * 0.68);
        triangle.lineTo(w * 0.70, h * 0.50);
        triangle.closePath();
        g2.fill(triangle);
    }

    private static void paintSun(Graphics2D g2, double w, double h) {
        g2.setColor(WARNING);
        g2.fill(new Ellipse2D.Double(w * 0.30, h * 0.30, w * 0.40, h * 0.40));
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2 * i / 8;
            double x1 = w * 0.50 + Math.cos(angle) * w * 0.27;
            double y1 = h * 0.50 + Math.sin(angle) * h * 0.27;
            double x2 = w * 0.50 + Math.cos(angle) * w * 0.41;
            double y2 = h * 0.50 + Math.sin(angle) * h * 0.41;
            g2.drawLine((int) x1, (int) y1, (int) x2, (int) y2);
        }
    }

    private static void paintMoon(Graphics2D g2, double w, double h) {
        Area moon = new Area(new Ellipse2D.Double(w * 0.16, h * 0.10, w * 0.64, h * 0.80));
        moon.subtract(new Area(new Ellipse2D.Double(w * 0.40, h * 0.04, w * 0.66, h * 0.80)));
        g2.setColor(new Color(0x8FA6E8));
        g2.fill(moon);
    }

    private static void paintGear(Graphics2D g2, double w, double h) {
        g2.setColor(MUTED);
        g2.setStroke(new BasicStroke(Math.max(1.6f, (float) (w * 0.11)), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2 * i / 8;
            double x1 = w * 0.50 + Math.cos(angle) * w * 0.30;
            double y1 = h * 0.50 + Math.sin(angle) * h * 0.30;
            double x2 = w * 0.50 + Math.cos(angle) * w * 0.43;
            double y2 = h * 0.50 + Math.sin(angle) * h * 0.43;
            g2.drawLine((int) x1, (int) y1, (int) x2, (int) y2);
        }
        g2.draw(new Ellipse2D.Double(w * 0.22, h * 0.22, w * 0.56, h * 0.56));
        g2.fill(new Ellipse2D.Double(w * 0.42, h * 0.42, w * 0.16, h * 0.16));
    }

    private static void paintRefresh(Graphics2D g2, double w, double h) {
        g2.setColor(ACCENT);
        g2.setStroke(new BasicStroke(Math.max(1.8f, (float) (w * 0.11)), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(w * 0.16, h * 0.16, w * 0.68, h * 0.68, 45, 270, Arc2D.OPEN));
        Path2D arrow = new Path2D.Double();
        arrow.moveTo(w * 0.68, h * 0.16);
        arrow.lineTo(w * 0.82, h * 0.16);
        arrow.lineTo(w * 0.82, h * 0.30);
        g2.draw(arrow);
    }

    private static void paintClose(Graphics2D g2, double w, double h) {
        g2.setColor(MUTED);
        g2.drawLine((int) (w * 0.25), (int) (h * 0.25), (int) (w * 0.75), (int) (h * 0.75));
        g2.drawLine((int) (w * 0.75), (int) (h * 0.25), (int) (w * 0.25), (int) (h * 0.75));
    }

    private static void paintSearch(Graphics2D g2, double w, double h) {
        g2.setColor(MUTED);
        g2.setStroke(new BasicStroke(Math.max(1.6f, (float) (w * 0.10)), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Double(w * 0.16, h * 0.16, w * 0.48, h * 0.48));
        g2.drawLine((int) (w * 0.60), (int) (h * 0.60), (int) (w * 0.84), (int) (h * 0.84));
    }

    private static void paintTrash(Graphics2D g2, double w, double h) {
        g2.setColor(DANGER);
        g2.drawLine((int) (w * 0.20), (int) (h * 0.28), (int) (w * 0.80), (int) (h * 0.28));
        g2.drawLine((int) (w * 0.38), (int) (h * 0.18), (int) (w * 0.62), (int) (h * 0.18));
        Path2D body = new Path2D.Double();
        body.moveTo(w * 0.26, h * 0.28);
        body.lineTo(w * 0.32, h * 0.84);
        body.lineTo(w * 0.68, h * 0.84);
        body.lineTo(w * 0.74, h * 0.28);
        g2.draw(body);
        g2.drawLine((int) (w * 0.42), (int) (h * 0.40), (int) (w * 0.42), (int) (h * 0.74));
        g2.drawLine((int) (w * 0.58), (int) (h * 0.40), (int) (w * 0.58), (int) (h * 0.74));
    }

    private static void paintCopy(Graphics2D g2, double w, double h) {
        g2.setColor(ACCENT);
        g2.draw(new RoundRectangle2D.Double(w * 0.14, h * 0.14, w * 0.46, h * 0.56, w * 0.08, h * 0.08));
        g2.draw(new RoundRectangle2D.Double(w * 0.38, h * 0.30, w * 0.48, h * 0.56, w * 0.08, h * 0.08));
    }

    private static void paintDownload(Graphics2D g2, double w, double h) {
        g2.setColor(ACCENT);
        g2.drawLine((int) (w * 0.50), (int) (h * 0.16), (int) (w * 0.50), (int) (h * 0.58));
        g2.drawLine((int) (w * 0.30), (int) (h * 0.40), (int) (w * 0.50), (int) (h * 0.60));
        g2.drawLine((int) (w * 0.70), (int) (h * 0.40), (int) (w * 0.50), (int) (h * 0.60));
        g2.drawLine((int) (w * 0.22), (int) (h * 0.82), (int) (w * 0.78), (int) (h * 0.82));
    }

    private static void paintInfo(Graphics2D g2, double w, double h) {
        g2.setColor(ACCENT);
        g2.fill(new Ellipse2D.Double(w * 0.10, h * 0.10, w * 0.80, h * 0.80));
        g2.setColor(Color.WHITE);
        g2.drawLine((int) (w * 0.50), (int) (h * 0.44), (int) (w * 0.50), (int) (h * 0.70));
        g2.fill(new Ellipse2D.Double(w * 0.46, h * 0.27, w * 0.08, h * 0.08));
    }

    private static void paintWarning(Graphics2D g2, double w, double h) {
        g2.setColor(WARNING);
        Path2D triangle = new Path2D.Double();
        triangle.moveTo(w * 0.50, h * 0.12);
        triangle.lineTo(w * 0.90, h * 0.84);
        triangle.lineTo(w * 0.10, h * 0.84);
        triangle.closePath();
        g2.fill(triangle);
        g2.setColor(Color.WHITE);
        g2.drawLine((int) (w * 0.50), (int) (h * 0.38), (int) (w * 0.50), (int) (h * 0.60));
        g2.fill(new Ellipse2D.Double(w * 0.46, h * 0.66, w * 0.08, h * 0.08));
    }

    private static void paintError(Graphics2D g2, double w, double h) {
        g2.setColor(DANGER);
        g2.fill(new Ellipse2D.Double(w * 0.10, h * 0.10, w * 0.80, h * 0.80));
        g2.setColor(Color.WHITE);
        g2.drawLine((int) (w * 0.34), (int) (h * 0.34), (int) (w * 0.66), (int) (h * 0.66));
        g2.drawLine((int) (w * 0.66), (int) (h * 0.34), (int) (w * 0.34), (int) (h * 0.66));
    }

    private static void paintSuccess(Graphics2D g2, double w, double h) {
        g2.setColor(SUCCESS);
        g2.fill(new Ellipse2D.Double(w * 0.10, h * 0.10, w * 0.80, h * 0.80));
        g2.setColor(Color.WHITE);
        g2.drawLine((int) (w * 0.30), (int) (h * 0.52), (int) (w * 0.44), (int) (h * 0.66));
        g2.drawLine((int) (w * 0.44), (int) (h * 0.66), (int) (w * 0.70), (int) (h * 0.36));
    }

    private static void paintChevron(Graphics2D g2, double w, double h, boolean right) {
        g2.setColor(MUTED);
        if (right) {
            g2.drawLine((int) (w * 0.36), (int) (h * 0.24), (int) (w * 0.64), (int) (h * 0.50));
            g2.drawLine((int) (w * 0.64), (int) (h * 0.50), (int) (w * 0.36), (int) (h * 0.76));
        } else {
            g2.drawLine((int) (w * 0.24), (int) (h * 0.36), (int) (w * 0.50), (int) (h * 0.64));
            g2.drawLine((int) (w * 0.50), (int) (h * 0.64), (int) (w * 0.76), (int) (h * 0.36));
        }
    }

    private static void paintCode(Graphics2D g2, double w, double h) {
        g2.setColor(ACCENT);
        g2.drawLine((int) (w * 0.34), (int) (h * 0.34), (int) (w * 0.18), (int) (h * 0.50));
        g2.drawLine((int) (w * 0.18), (int) (h * 0.50), (int) (w * 0.34), (int) (h * 0.66));
        g2.drawLine((int) (w * 0.66), (int) (h * 0.34), (int) (w * 0.82), (int) (h * 0.50));
        g2.drawLine((int) (w * 0.82), (int) (h * 0.50), (int) (w * 0.66), (int) (h * 0.66));
        g2.drawLine((int) (w * 0.58), (int) (h * 0.26), (int) (w * 0.42), (int) (h * 0.74));
    }

    private static void paintTable(Graphics2D g2, double w, double h) {
        g2.setColor(ACCENT);
        g2.draw(new RoundRectangle2D.Double(w * 0.12, h * 0.16, w * 0.76, h * 0.68, w * 0.08, h * 0.08));
        g2.drawLine((int) (w * 0.12), (int) (h * 0.38), (int) (w * 0.88), (int) (h * 0.38));
        g2.drawLine((int) (w * 0.40), (int) (h * 0.16), (int) (w * 0.40), (int) (h * 0.84));
    }

    private static void paintTerminal(Graphics2D g2, double w, double h) {
        g2.setColor(SUCCESS);
        g2.draw(new RoundRectangle2D.Double(w * 0.10, h * 0.16, w * 0.80, h * 0.68, w * 0.10, h * 0.10));
        g2.drawLine((int) (w * 0.26), (int) (h * 0.40), (int) (w * 0.40), (int) (h * 0.50));
        g2.drawLine((int) (w * 0.40), (int) (h * 0.50), (int) (w * 0.26), (int) (h * 0.60));
        g2.drawLine((int) (w * 0.50), (int) (h * 0.60), (int) (w * 0.70), (int) (h * 0.60));
    }

    private static void paintList(Graphics2D g2, double w, double h) {
        g2.setColor(ACCENT);
        for (int i = 0; i < 3; i++) {
            double y = h * (0.28 + i * 0.22);
            g2.fill(new Ellipse2D.Double(w * 0.16, y - h * 0.04, w * 0.08, h * 0.08));
            g2.drawLine((int) (w * 0.34), (int) y, (int) (w * 0.84), (int) y);
        }
    }

    private static Color darker(Color color) {
        return new Color(
                Math.max(0, (int) (color.getRed() * 0.78)),
                Math.max(0, (int) (color.getGreen() * 0.78)),
                Math.max(0, (int) (color.getBlue() * 0.78)));
    }
}
