package util;

import javax.swing.ImageIcon;
import java.awt.Image;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

public final class PosterImageLoader {
    private PosterImageLoader() {}

    public static ImageIcon load(String posterPath, int maxWidth, int maxHeight) {
        if (posterPath == null || posterPath.isBlank()
                || maxWidth <= 0 || maxHeight <= 0) {
            return null;
        }

        try {
            Path path = Path.of(posterPath.trim());
            if (!path.isAbsolute()) {
                path = Path.of(".").toAbsolutePath().resolve(path).normalize();
            }
            if (!Files.isRegularFile(path)) {
                return null;
            }

            ImageIcon original = new ImageIcon(path.toString());
            int originalWidth = original.getIconWidth();
            int originalHeight = original.getIconHeight();
            if (originalWidth <= 0 || originalHeight <= 0) {
                return null;
            }

            double scale = Math.min(
                    (double) maxWidth / originalWidth,
                    (double) maxHeight / originalHeight
            );
            int width = Math.max(1, (int) Math.round(originalWidth * scale));
            int height = Math.max(1, (int) Math.round(originalHeight * scale));

            Image scaled = original.getImage().getScaledInstance(
                    width, height, Image.SCALE_SMOOTH
            );
            return new ImageIcon(scaled);
        } catch (InvalidPathException ex) {
            return null;
        }
    }
}