package ui.payment;

import util.Theme;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.plaf.basic.BasicPanelUI;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Random;

public final class PaymentThemeHelper {
    private PaymentThemeHelper() {
    }

    public static Color tint(Color accent, double cardWeight) {
        double accentWeight = 1.0 - cardWeight;
        int r = (int) Math.round(Theme.CARD.getRed() * cardWeight + accent.getRed() * accentWeight);
        int g = (int) Math.round(Theme.CARD.getGreen() * cardWeight + accent.getGreen() * accentWeight);
        int b = (int) Math.round(Theme.CARD.getBlue() * cardWeight + accent.getBlue() * accentWeight);
        return new Color(clamp(r), clamp(g), clamp(b));
    }

    public static Color darken(Color color, double factor) {
        int r = (int) Math.round(color.getRed() * factor);
        int g = (int) Math.round(color.getGreen() * factor);
        int b = (int) Math.round(color.getBlue() * factor);
        return new Color(clamp(r), clamp(g), clamp(b));
    }

    public static String toHex(Color color) {
        return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }

    public static Color borderColor() {
        return tint(Theme.MUTED, 0.78);
    }

    public static void styleCardPanel(JPanel panel) {
        panel.setBackground(Theme.CARD);
        panel.putClientProperty("FlatLaf.style",
                "arc: 16; border: 1,1,1,1," + toHex(borderColor()) + ",1,16");
    }

    public static void styleSubtlePanel(JPanel panel) {
        panel.setBackground(Theme.BACKGROUND);
        panel.putClientProperty("FlatLaf.style",
                "arc: 12; border: 1,1,1,1," + toHex(borderColor()) + ",1,12");
    }

    public static void styleCardTopHeader(JPanel panel) {
        panel.setOpaque(false);
        panel.setUI(new BasicPanelUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                int w = c.getWidth();
                int h = c.getHeight();
                if (w <= 0 || h <= 0) {
                    return;
                }
                double r = 7.0;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Path2D shape = new Path2D.Double();
                shape.moveTo(0, h);
                shape.lineTo(0, r);
                shape.append(new Arc2D.Double(0, 0, r * 2, r * 2, 180, -90, Arc2D.OPEN), true);
                shape.lineTo(w - r, 0);
                shape.append(new Arc2D.Double(w - r * 2, 0, r * 2, r * 2, 90, -90, Arc2D.OPEN), true);
                shape.lineTo(w, h);
                shape.closePath();

                g2.setColor(Theme.BACKGROUND);
                g2.fill(shape);

                g2.setColor(borderColor());
                g2.drawLine(0, h - 1, w, h - 1);
                g2.dispose();
            }
        });
    }

    public static void stylePrimaryButton(JButton btn) {
        Theme.stylePrimaryButton(btn);
        btn.setFont(Theme.BODY.deriveFont(Font.BOLD));
        btn.putClientProperty("FlatLaf.style", "arc: 10");
    }

    public static void stylePrimaryButtonState(JButton btn, boolean enabled) {
        Theme.stylePrimaryButton(btn);
        btn.setFont(Theme.BODY.deriveFont(Font.BOLD));
        Color disabledBg = tint(Theme.PRIMARY, 0.58);
        btn.setEnabled(enabled);
        btn.setBackground(enabled ? Theme.PRIMARY : disabledBg);
        btn.setForeground(Theme.CARD);
        btn.setCursor(enabled ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        btn.putClientProperty("FlatLaf.style",
                "arc: 10; disabledBackground: " + toHex(disabledBg) + "; disabledText: " + toHex(Theme.CARD));
    }

    public static void styleSecondaryButton(JButton btn) {
        Theme.styleSecondaryButton(btn);
        btn.setFont(Theme.BODY.deriveFont(Font.BOLD));
        btn.setBorderPainted(true);
        btn.putClientProperty("FlatLaf.style",
                "arc: 10; borderColor: " + toHex(borderColor()) + "; hoverBackground: " + toHex(Theme.BACKGROUND));
    }

    public static void styleMethodToggle(JToggleButton toggle, boolean selected) {
        toggle.setFont(Theme.BODY.deriveFont(Font.BOLD));
        toggle.setFocusPainted(false);
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (selected) {
            Color fill = tint(Theme.PRIMARY, 0.88);
            toggle.setBackground(fill);
            toggle.setForeground(Theme.PRIMARY);
            toggle.putClientProperty("FlatLaf.style",
                    "arc: 12; borderWidth: 2; borderColor: " + toHex(Theme.PRIMARY)
                            + "; selectedBackground: " + toHex(fill)
                            + "; selectedForeground: " + toHex(Theme.PRIMARY));
        } else {
            toggle.setBackground(Theme.CARD);
            toggle.setForeground(Theme.TEXT);
            toggle.putClientProperty("FlatLaf.style",
                    "arc: 12; borderWidth: 1; borderColor: " + toHex(borderColor())
                            + "; hoverBackground: " + toHex(Theme.BACKGROUND));
        }
    }

    public static void styleInput(JComponent component, String placeholder) {
        component.setFont(Theme.BODY);
        component.setForeground(Theme.TEXT);
        component.setBackground(Theme.CARD);
        component.setPreferredSize(new Dimension(-1, 34));
        component.putClientProperty("FlatLaf.style", "arc: 10");
        if (placeholder != null && component instanceof JTextField) {
            component.putClientProperty("JTextField.placeholderText", placeholder);
        }
    }

    public static void styleErrorBox(JLabel label) {
        label.setOpaque(true);
        label.setBackground(tint(Theme.DANGER, 0.90));
        label.setForeground(darken(Theme.DANGER, 0.82));
        label.setFont(Theme.SMALL.deriveFont(Font.BOLD));
        label.putClientProperty("FlatLaf.style",
                "arc: 10; border: 1,1,1,1," + toHex(tint(Theme.DANGER, 0.45)) + ",1,10");
        label.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
    }

    public static void styleRatingBadge(JLabel badge, String rating) {
        String safeRating = rating == null ? "" : rating.trim().toUpperCase(Locale.ENGLISH);
        Color accent;
        if ("R-18".equals(safeRating)) {
            accent = Theme.DANGER;
        } else if ("R-16".equals(safeRating) || "R-13".equals(safeRating)) {
            accent = Theme.WARNING;
        } else {
            accent = Theme.PRIMARY;
        }
        badge.setText(safeRating);
        badge.setOpaque(true);
        badge.setBackground(accent);
        badge.setForeground(Theme.CARD);
        badge.setFont(Theme.SMALL.deriveFont(Font.BOLD));
        badge.putClientProperty("FlatLaf.style", "arc: 6");
        badge.setBorder(BorderFactory.createEmptyBorder(2, 7, 2, 7));
    }

    public static void renderPoster(
            JPanel container,
            JLabel label,
            String movieTitle,
            String posterPath,
            int width,
            int height
    ) {
        container.setBackground(selectPosterColor(movieTitle));
        container.putClientProperty("FlatLaf.style", "arc: 10");
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setVerticalAlignment(SwingConstants.CENTER);

        if (posterPath != null && !posterPath.trim().isEmpty()) {
            File file = new File(posterPath.trim());
            if (file.isFile()) {
                try {
                    BufferedImage raw = ImageIO.read(file);
                    if (raw != null) {
                        Image scaled = raw.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                        label.setIcon(new ImageIcon(scaled));
                        label.setText("");
                        return;
                    }
                } catch (IOException ignored) {
                }
            }
        }

        label.setIcon(null);
        label.setForeground(Theme.CARD);
        label.setFont(Theme.BODY.deriveFont(Font.BOLD));
        String title = (movieTitle == null || movieTitle.trim().isEmpty()) ? "POSTER" : movieTitle.trim();
        label.setText("<html><div style='text-align:center;width:" + Math.max(50, width - 16) + "px;'>"
                + escapeHtml(title) + "</div></html>");
    }

    public static ImageIcon createQrIcon(String payload, int size) {
        int modules = 25;
        boolean[][] grid = new boolean[modules][modules];
        boolean[][] reserved = new boolean[modules][modules];

        drawFinder(grid, reserved, 0, 0);
        drawFinder(grid, reserved, modules - 7, 0);
        drawFinder(grid, reserved, 0, modules - 7);
        drawAlignment(grid, reserved, modules - 9, modules - 9);

        for (int i = 8; i < modules - 8; i++) {
            grid[6][i] = (i % 2 == 0);
            grid[i][6] = (i % 2 == 0);
            reserved[6][i] = true;
            reserved[i][6] = true;
        }

        long seed = payload == null ? 42L : payload.hashCode() * 31L + payload.length();
        Random rng = new Random(seed);
        for (int r = 0; r < modules; r++) {
            for (int c = 0; c < modules; c++) {
                if (!reserved[r][c]) {
                    grid[r][c] = rng.nextBoolean();
                }
            }
        }

        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Theme.CARD);
        g.fillRect(0, 0, size, size);

        int quiet = 1;
        int totalCells = modules + quiet * 2;
        double cellSize = (double) size / totalCells;
        g.setColor(Theme.TEXT);
        for (int r = 0; r < modules; r++) {
            for (int c = 0; c < modules; c++) {
                if (grid[r][c]) {
                    int x = (int) Math.round((c + quiet) * cellSize);
                    int y = (int) Math.round((r + quiet) * cellSize);
                    int w = (int) Math.ceil(cellSize);
                    int h = (int) Math.ceil(cellSize);
                    g.fillRect(x, y, w, h);
                }
            }
        }
        g.dispose();
        return new ImageIcon(img);
    }

    public static ImageIcon createDropDownIcon(double deg, Color color){
        int size = 16;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2d.rotate(Math.toRadians(deg), size / 2.0, size / 2.0);
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D arrow = new Path2D.Double();
        arrow.moveTo(3.5, 6.0);
        arrow.lineTo(8.0, 10.5);
        arrow.lineTo(12.5, 6.0);
        g2d.draw(arrow);
        g2d.dispose();
        return new ImageIcon(img);
    }

    public static void styleStatusBanner(JPanel banner, JLabel titleLabel, JLabel subtitleLabel, Color accent) {
        Color fill = tint(accent, 0.90);
        Color border = tint(accent, 0.55);
        Color ink = darken(accent, 0.75);
        boolean success = !Theme.DANGER.equals(accent);

        banner.setOpaque(true);
        banner.setBackground(fill);
        banner.putClientProperty("FlatLaf.style", "arc: 12; border: 1,1,1,1," + toHex(border) + ",1,12");
        titleLabel.setFont(Theme.BODY.deriveFont(Font.BOLD));
        titleLabel.setForeground(ink);
        titleLabel.setIcon(createBannerIcon(success, accent));
        titleLabel.setIconTextGap(8);
        subtitleLabel.setFont(Theme.SMALL);
        subtitleLabel.setForeground(ink);
    }

    public static ImageIcon createBannerIcon(boolean success, Color accent) {
        int size = 16;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        g2d.setColor(accent);
        g2d.fill(new Arc2D.Double(1.0, 1.0, 14.0, 14.0, 0.0, 360.0, Arc2D.PIE));

        g2d.setColor(Theme.CARD);
        g2d.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D symbol = new Path2D.Double();
        if (success) {
            symbol.moveTo(4.8, 8.2);
            symbol.lineTo(7.0, 10.5);
            symbol.lineTo(11.4, 5.6);
        } else {
            symbol.moveTo(5.5, 5.5);
            symbol.lineTo(10.5, 10.5);
            symbol.moveTo(10.5, 5.5);
            symbol.lineTo(5.5, 10.5);
        }
        g2d.draw(symbol);
        g2d.dispose();
        return new ImageIcon(img);
    }

    public static void stylePerforationDivider(JPanel panel) {
        panel.setOpaque(false);
        panel.setUI(new BasicPanelUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                int w = c.getWidth();
                int h = c.getHeight();
                if (w <= 0 || h <= 0) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(borderColor());
                Stroke dashed = new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0f,
                        new float[]{6f, 6f},
                        0f
                );
                g2.setStroke(dashed);
                int y = h / 2;
                g2.drawLine(0, y, w, y);
                g2.dispose();
            }
        });
    }

    public static void styleBarcodePanel(JPanel panel, String payload) {
        long seed = payload == null ? 97L : payload.hashCode() * 31L + payload.length();
        Random rng = new Random(seed);
        int barCount = 45;
        int[] units = new int[barCount * 2 - 1];
        units[0] = 2;
        units[1] = 1;
        units[2] = 1;
        units[3] = 2;
        units[units.length - 4] = 2;
        units[units.length - 3] = 1;
        units[units.length - 2] = 1;
        units[units.length - 1] = 2;
        for (int i = 4; i < units.length - 4; i++) {
            boolean isBar = (i % 2 == 0);
            units[i] = isBar ? (rng.nextInt(4) + 1) : (rng.nextInt(2) + 1);
        }
        int totalUnits = 0;
        for (int unit : units) {
            totalUnits += unit;
        }
        final int sumUnits = totalUnits;
        panel.setOpaque(false);
        panel.setUI(new BasicPanelUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                int w = c.getWidth();
                int h = c.getHeight();
                if (w <= 0 || h <= 0) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Theme.TEXT);
                int cursor = 0;
                for (int i = 0; i < units.length; i++) {
                    int xStart = (int) Math.round((double) cursor * w / sumUnits);
                    cursor += units[i];
                    int xEnd = (int) Math.round((double) cursor * w / sumUnits);
                    if (i % 2 == 0) {
                        g2.fillRect(xStart, 0, Math.max(1, xEnd - xStart), h);
                    }
                }
                g2.dispose();
            }
        });
        panel.repaint();
    }

    public static void exportComponentAsPng(JComponent component, File outputFile) {
        int w = component.getWidth();
        int h = component.getHeight();
        if (w <= 0 || h <= 0) {
            Dimension pref = component.getPreferredSize();
            w = Math.max(1, pref.width);
            h = Math.max(1, pref.height);
            component.setSize(w, h);
            component.doLayout();
        }
        int pad = 12;
        BufferedImage image = new BufferedImage(w + pad * 2, h + pad * 2, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.BACKGROUND);
        g2.fillRect(0, 0, image.getWidth(), image.getHeight());
        g2.translate(pad, pad);
        component.printAll(g2);
        g2.dispose();
        File parent = outputFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try {
            ImageIO.write(image, "png", outputFile);
        } catch (IOException e) {
            throw new RuntimeException("Failed to export ticket image: " + outputFile, e);
        }
    }

    public static String formatPeso(double amount) {
        return String.format(Locale.US, "₱%,.2f", amount);
    }

    public static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private static void drawFinder(boolean[][] grid, boolean[][] reserved, int startRow, int startCol) {
        for (int r = -1; r <= 7; r++) {
            for (int c = -1; c <= 7; c++) {
                int nr = startRow + r;
                int nc = startCol + c;
                if (nr < 0 || nc < 0 || nr >= grid.length || nc >= grid.length) {
                    continue;
                }
                reserved[nr][nc] = true;
                if (r < 0 || c < 0 || r > 6 || c > 6) {
                    grid[nr][nc] = false;
                } else {
                    boolean border = r == 0 || r == 6 || c == 0 || c == 6;
                    boolean center = r >= 2 && r <= 4 && c >= 2 && c <= 4;
                    grid[nr][nc] = border || center;
                }
            }
        }
    }

    private static void drawAlignment(boolean[][] grid, boolean[][] reserved, int startRow, int startCol) {
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                int nr = startRow + r;
                int nc = startCol + c;
                reserved[nr][nc] = true;
                boolean border = r == 0 || r == 4 || c == 0 || c == 4;
                boolean center = r == 2 && c == 2;
                grid[nr][nc] = border || center;
            }
        }
    }

    private static Color selectPosterColor(String seedText) {
        Color[] palette = {
                Theme.PRIMARY,
                darken(Theme.SUCCESS, 0.72),
                darken(Theme.WARNING, 0.75),
                darken(Theme.TEXT, 0.90)
        };
        if (seedText == null || seedText.isEmpty()) {
            return palette[0];
        }
        return palette[Math.abs(seedText.hashCode()) % palette.length];
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
