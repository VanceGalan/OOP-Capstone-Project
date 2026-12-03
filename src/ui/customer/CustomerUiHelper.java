package ui.customer;

import ui.payment.PaymentThemeHelper;
import util.PosterImageLoader;
import util.Theme;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public final class CustomerUiHelper {
    private CustomerUiHelper() {}

    public static void stylePaddedCard(JPanel panel, int padV, int padH) {
        PaymentThemeHelper.styleCardPanel(panel);
        Border outer = panel.getBorder();
        Border inner = BorderFactory.createEmptyBorder(padV, padH, padV, padH);
        panel.setBorder(outer != null ? BorderFactory.createCompoundBorder(outer, inner) : inner);
    }

    public static void styleReadOnlyTextArea(
            JTextArea area,
            Font font,
            Color color,
            int rightPad
    ) {
        area.setFont(font);
        area.setForeground(color);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, rightPad));
        area.setRows(1);
        area.setColumns(1);
    }

    public static JLabel createRatingBadge(
            String rating,
            int iconHeight,
            float fontSize,
            int padV,
            int padH
    ) {
        JLabel badge = new JLabel();
        Icon imageIcon = PosterImageLoader.loadRatingBadgeIcon(rating, iconHeight);
        if (imageIcon != null) {
            badge.setIcon(imageIcon);
            badge.setOpaque(false);
            return badge;
        }
        PaymentThemeHelper.styleRatingBadge(badge, rating);
        badge.setFont(Theme.SMALL.deriveFont(Font.BOLD, fontSize));
        badge.setBorder(BorderFactory.createEmptyBorder(padV, padH, padV, padH));
        return badge;
    }

    public static Color selectFallbackColor(int index) {
        Color[] palette = fallbackPalette();
        return palette[Math.abs(index) % palette.length];
    }

    public static Color selectFallbackColor(String seed) {
        Color[] palette = fallbackPalette();
        if (seed == null || seed.isBlank()) {
            return palette[0];
        }
        return palette[Math.abs(seed.hashCode()) % palette.length];
    }

    public static PosterView createPosterView(
            String posterPath,
            String fallbackTitle,
            Color fallbackColor,
            int width,
            int height,
            int cornerRadius
    ) {
        Icon icon = PosterImageLoader.loadCoverIcon(posterPath, width, height, cornerRadius);
        return new PosterView(icon, fallbackTitle, fallbackColor, width, height, cornerRadius);
    }

    public static void navigateTo(
            Component source,
            JPanel target,
            String title,
            int width,
            int height
    ) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(source);
        showFixedScreen(frame, target, title, width, height);
    }

    public static void showFixedScreen(
            JFrame frame,
            JPanel panel,
            String title,
            int width,
            int height
    ) {
        if (frame == null) {
            return;
        }
        frame.setTitle(title);
        frame.setContentPane(panel);
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }

    public static void showPackedScreen(JFrame frame, JPanel panel, String title) {
        if (frame == null) {
            return;
        }
        frame.setTitle(title);
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }

    private static Color[] fallbackPalette() {
        return new Color[]{
                Theme.PRIMARY,
                PaymentThemeHelper.darken(Theme.SUCCESS, 0.72),
                PaymentThemeHelper.darken(Theme.WARNING, 0.75),
                PaymentThemeHelper.darken(Theme.TEXT, 0.90)
        };
    }

    public static final class ViewportContentPanel extends JPanel implements Scrollable {
        public ViewportContentPanel() {
            super(new BorderLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(36, visibleRect.height - 36);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            Container parent = getParent();
            return parent != null && getPreferredSize().height < parent.getHeight();
        }
    }

    public static final class PosterView extends JPanel {
        private final Icon posterIcon;
        private final String fallbackTitle;
        private final Color fallbackColor;
        private final int posterWidth;
        private final int posterHeight;
        private final int cornerRadius;
        private boolean hovered;

        public PosterView(
                Icon posterIcon,
                String fallbackTitle,
                Color fallbackColor,
                int posterWidth,
                int posterHeight,
                int cornerRadius
        ) {
            this.posterIcon = posterIcon;
            this.fallbackTitle = fallbackTitle;
            this.fallbackColor = fallbackColor;
            this.posterWidth = posterWidth;
            this.posterHeight = posterHeight;
            this.cornerRadius = cornerRadius;
            setOpaque(false);
            setPreferredSize(new Dimension(posterWidth, posterHeight));
        }

        public void setHovered(boolean hovered) {
            if (this.hovered != hovered) {
                this.hovered = hovered;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            int drawW = Math.min(posterWidth, getWidth());
            int drawH = Math.min(posterHeight, getHeight());
            int x = Math.max(0, (getWidth() - drawW) / 2);
            int y = 0;

            if (posterIcon != null) {
                posterIcon.paintIcon(this, g2, x, y);
            } else {
                g2.setColor(fallbackColor);
                g2.fill(new RoundRectangle2D.Double(
                        x, y, drawW, drawH, cornerRadius, cornerRadius
                ));
                paintFallbackTitle(g2, x, y, drawW, drawH);
            }

            if (hovered) {
                g2.setColor(Theme.PRIMARY);
                g2.setStroke(new BasicStroke(2.0f));
                g2.draw(new RoundRectangle2D.Double(
                        x + 1.0,
                        y + 1.0,
                        drawW - 2.0,
                        drawH - 2.0,
                        cornerRadius,
                        cornerRadius
                ));
            } else {
                g2.setColor(PaymentThemeHelper.borderColor());
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(new RoundRectangle2D.Double(
                        x + 0.5,
                        y + 0.5,
                        drawW - 1.0,
                        drawH - 1.0,
                        cornerRadius,
                        cornerRadius
                ));
            }
            g2.dispose();
        }

        private void paintFallbackTitle(Graphics2D g2, int x, int y, int width, int height) {
            g2.setColor(Theme.CARD);
            g2.setFont(Theme.BODY.deriveFont(Font.BOLD, 11.5f));
            FontMetrics fm = g2.getFontMetrics();
            String text = fallbackTitle == null ? "" : fallbackTitle.trim();
            int maxW = Math.max(20, width - 16);
            if (fm.stringWidth(text) > maxW) {
                while (text.length() > 1 && fm.stringWidth(text + "...") > maxW) {
                    text = text.substring(0, text.length() - 1).trim();
                }
                text = text + "...";
            }
            int tx = x + (width - fm.stringWidth(text)) / 2;
            int ty = y + (height - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, tx, ty);
        }
    }

    public static final class FlushWrapLayout implements LayoutManager {
        private final int hgap;
        private final int vgap;
        private final int fallbackWidth;

        public FlushWrapLayout(int hgap, int vgap) {
            this(hgap, vgap, 500);
        }

        public FlushWrapLayout(int hgap, int vgap, int fallbackWidth) {
            this.hgap = hgap;
            this.vgap = vgap;
            this.fallbackWidth = fallbackWidth;
        }

        @Override
        public void addLayoutComponent(String name, Component comp) {}

        @Override
        public void removeLayoutComponent(Component comp) {}

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return computeSize(target);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            return computeSize(target);
        }

        @Override
        public void layoutContainer(Container target) {
            synchronized (target.getTreeLock()) {
                Insets insets = target.getInsets();
                int maxWidth = Math.max(1, target.getWidth() - insets.left - insets.right);
                int x = insets.left;
                int y = insets.top;
                int rowHeight = 0;

                for (int i = 0; i < target.getComponentCount(); i++) {
                    Component comp = target.getComponent(i);
                    if (!comp.isVisible()) {
                        continue;
                    }
                    Dimension d = comp.getPreferredSize();
                    if (x > insets.left && (x - insets.left) + d.width > maxWidth) {
                        x = insets.left;
                        y += rowHeight + vgap;
                        rowHeight = 0;
                    }
                    comp.setBounds(x, y, d.width, d.height);
                    x += d.width + hgap;
                    rowHeight = Math.max(rowHeight, d.height);
                }
            }
        }

        private Dimension computeSize(Container target) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getWidth();
                Container parent = target.getParent();
                while (targetWidth <= 0 && parent != null) {
                    targetWidth = parent.getWidth();
                    parent = parent.getParent();
                }
                if (targetWidth <= 0) {
                    targetWidth = fallbackWidth;
                }

                Insets insets = target.getInsets();
                int maxWidth = Math.max(1, targetWidth - insets.left - insets.right);
                int x = 0;
                int totalHeight = 0;
                int rowHeight = 0;
                int maxRowWidth = 0;

                for (int i = 0; i < target.getComponentCount(); i++) {
                    Component comp = target.getComponent(i);
                    if (!comp.isVisible()) {
                        continue;
                    }
                    Dimension d = comp.getPreferredSize();
                    if (x > 0 && x + d.width > maxWidth) {
                        maxRowWidth = Math.max(maxRowWidth, x - hgap);
                        totalHeight += rowHeight + vgap;
                        x = 0;
                        rowHeight = 0;
                    }
                    x += d.width + hgap;
                    rowHeight = Math.max(rowHeight, d.height);
                }

                if (x > 0) {
                    maxRowWidth = Math.max(maxRowWidth, x - hgap);
                }
                totalHeight += rowHeight;
                return new Dimension(
                        maxRowWidth + insets.left + insets.right,
                        totalHeight + insets.top + insets.bottom
                );
            }
        }
    }
}
