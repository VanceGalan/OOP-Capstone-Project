package util;

import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import java.awt.AlphaComposite;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PosterImageLoader {
    private static final String RATINGS_DIR = "data/ratings";
    private static final String[] IMAGE_EXTENSIONS = {".png", ".jpg", ".jpeg"};
    private static final Map<String, CachedImage> SOURCE_CACHE = new ConcurrentHashMap<>();

    private record CachedImage(long lastModifiedMillis, BufferedImage image) {}

    private PosterImageLoader() {}

    public static ImageIcon load(String posterPath, int maxWidth, int maxHeight) {
        if (maxWidth <= 0 || maxHeight <= 0) {
            return null;
        }
        BufferedImage original = readCachedImage(posterPath);
        if (original == null) {
            return null;
        }

        double scale = Math.min(
                (double) maxWidth / original.getWidth(),
                (double) maxHeight / original.getHeight()
        );
        int width = Math.max(1, (int) Math.round(original.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(original.getHeight() * scale));
        return new ImageIcon(scaleHighQuality(original, width, height));
    }

    public static Icon loadCoverIcon(
            String posterPath,
            int width,
            int height,
            int cornerRadius
    ) {
        if (width <= 0 || height <= 0) {
            return null;
        }
        BufferedImage original = readCachedImage(posterPath);
        if (original == null) {
            return null;
        }
        return new HiDpiRoundedIcon(original, width, height, cornerRadius, true);
    }

    public static Icon loadRatingBadgeIcon(String rating, int targetHeight) {
        if (rating == null || rating.isBlank() || targetHeight <= 0) {
            return null;
        }
        Path badgePath = resolveRatingBadgePath(rating.trim());
        if (badgePath == null) {
            return null;
        }
        BufferedImage original = readCachedImage(badgePath.toString());
        if (original == null) {
            return null;
        }
        double ratio = (double) original.getWidth() / original.getHeight();
        int width = Math.max(targetHeight, (int) Math.round(targetHeight * ratio));
        return new HiDpiRoundedIcon(original, width, targetHeight, 4, false);
    }

    private static Path resolveRatingBadgePath(String rating) {
        String upper = rating.toUpperCase(Locale.ENGLISH);
        String lower = rating.toLowerCase(Locale.ENGLISH);
        String compact = lower.replaceAll("[^a-z0-9]", "");
        String[] stems = {upper, lower, compact};

        for (String stem : stems) {
            if (stem.isEmpty()) {
                continue;
            }
            for (String ext : IMAGE_EXTENSIONS) {
                Path candidate = resolvePath(RATINGS_DIR + "/" + stem + ext);
                if (candidate != null && Files.isRegularFile(candidate)) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private static BufferedImage readCachedImage(String rawPath) {
        Path path = resolvePath(rawPath);
        if (path == null || !Files.isRegularFile(path)) {
            return null;
        }
        try {
            long modified = Files.getLastModifiedTime(path).toMillis();
            String key = path.toString();
            CachedImage cached = SOURCE_CACHE.get(key);
            if (cached != null && cached.lastModifiedMillis() == modified) {
                return cached.image();
            }
            BufferedImage image = ImageIO.read(path.toFile());
            if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0) {
                return null;
            }
            SOURCE_CACHE.put(key, new CachedImage(modified, image));
            return image;
        } catch (IOException ex) {
            return null;
        }
    }

    private static Path resolvePath(String rawPath) {
        if (rawPath == null || rawPath.isBlank()) {
            return null;
        }
        try {
            Path path = Path.of(rawPath.trim());
            if (!path.isAbsolute()) {
                path = Path.of(".").toAbsolutePath().resolve(path).normalize();
            }
            return path;
        } catch (InvalidPathException ex) {
            return null;
        }
    }

    private static BufferedImage cropToAspect(BufferedImage source, int targetW, int targetH) {
        int srcW = source.getWidth();
        int srcH = source.getHeight();
        double srcRatio = (double) srcW / srcH;
        double dstRatio = (double) targetW / targetH;

        if (Math.abs(srcRatio - dstRatio) < 0.005) {
            return source;
        }

        int cropX = 0;
        int cropY = 0;
        int cropW = srcW;
        int cropH = srcH;

        if (srcRatio > dstRatio) {
            cropW = Math.max(1, Math.min(srcW, (int) Math.round(srcH * dstRatio)));
            cropX = (srcW - cropW) / 2;
        } else {
            cropH = Math.max(1, Math.min(srcH, (int) Math.round(srcW / dstRatio)));
            cropY = (srcH - cropH) / 2;
        }
        return source.getSubimage(cropX, cropY, cropW, cropH);
    }

    private static BufferedImage scaleHighQuality(
            BufferedImage source,
            int targetW,
            int targetH
    ) {
        BufferedImage current = source;
        int w = source.getWidth();
        int h = source.getHeight();

        while (w > targetW * 2 && h > targetH * 2) {
            w = Math.max(targetW, w / 2);
            h = Math.max(targetH, h / 2);
            current = drawScaledStep(current, w, h, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        }

        if (w != targetW || h != targetH) {
            current = drawScaledStep(
                    current,
                    targetW,
                    targetH,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );
        }
        return current;
    }

    private static BufferedImage drawScaledStep(
            BufferedImage source,
            int width,
            int height,
            Object interpolation
    ) {
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = output.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolation);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(source, 0, 0, width, height, null);
        g2.dispose();
        return output;
    }

    private static BufferedImage applyRoundedCorners(BufferedImage source, double arc) {
        if (arc <= 0.0) {
            return source;
        }
        int w = source.getWidth();
        int h = source.getHeight();
        BufferedImage masked = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = masked.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.CARD);
        g2.fill(new RoundRectangle2D.Double(0, 0, w, h, arc, arc));
        g2.setComposite(AlphaComposite.SrcIn);
        g2.drawImage(source, 0, 0, null);
        g2.dispose();
        return masked;
    }

    private static final class HiDpiRoundedIcon implements Icon {
        private final BufferedImage source;
        private final int logicalWidth;
        private final int logicalHeight;
        private final int cornerRadius;
        private final boolean coverCrop;
        private BufferedImage cachedRendered;
        private int cachedPhysW = -1;
        private int cachedPhysH = -1;

        private HiDpiRoundedIcon(
                BufferedImage source,
                int logicalWidth,
                int logicalHeight,
                int cornerRadius,
                boolean coverCrop
        ) {
            this.source = source;
            this.logicalWidth = logicalWidth;
            this.logicalHeight = logicalHeight;
            this.cornerRadius = cornerRadius;
            this.coverCrop = coverCrop;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            AffineTransform tx = g2.getTransform();
            double scaleX = Math.max(1.0, Math.abs(tx.getScaleX()));
            double scaleY = Math.max(1.0, Math.abs(tx.getScaleY()));
            int physW = Math.max(1, (int) Math.round(logicalWidth * scaleX));
            int physH = Math.max(1, (int) Math.round(logicalHeight * scaleY));

            if (cachedRendered == null || cachedPhysW != physW || cachedPhysH != physH) {
                BufferedImage base = coverCrop
                        ? cropToAspect(source, physW, physH)
                        : source;
                BufferedImage scaled = scaleHighQuality(base, physW, physH);
                double physArc = cornerRadius * Math.min(scaleX, scaleY);
                cachedRendered = applyRoundedCorners(scaled, physArc);
                cachedPhysW = physW;
                cachedPhysH = physH;
            }

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );
            g2.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY
            );
            g2.drawImage(cachedRendered, x, y, logicalWidth, logicalHeight, null);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return logicalWidth;
        }

        @Override
        public int getIconHeight() {
            return logicalHeight;
        }
    }
}
