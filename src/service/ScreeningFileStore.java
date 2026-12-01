package service;

import model.Screening;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ScreeningFileStore {
    private static final Path DEFAULT_SCREENINGS_FILE = Paths.get("data", "screenings.txt");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private final Path screeningsFile;

    public ScreeningFileStore() {
        this(DEFAULT_SCREENINGS_FILE);
    }

    public ScreeningFileStore(Path screeningsFile) {
        this.screeningsFile = screeningsFile;
    }

    public List<Screening> loadScreenings() {
        List<Screening> screenings = new ArrayList<>();
        if (!Files.exists(screeningsFile)) {
            return screenings;
        }

        try {
            List<String> lines = Files.readAllLines(screeningsFile, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 8) {
                    continue;
                }

                LocalDateTime showDateTime;
                double price;
                try {
                    showDateTime = parts[2].trim().isEmpty()
                            ? null
                            : LocalDateTime.parse(parts[2].trim(), DATE_TIME_FORMAT);
                    price = Double.parseDouble(parts[4].trim());
                } catch (DateTimeParseException | NumberFormatException e) {
                    continue;
                }

                String organizerId = parts[6].trim().isEmpty() ? null : parts[6].trim();
                String rejectionReason = parts[7].trim().isEmpty() ? null : parts[7].trim();

                screenings.add(new Screening(
                        parts[0].trim(),
                        parts[1].trim(),
                        showDateTime,
                        parts[3].trim(),
                        price,
                        parts[5].trim(),
                        organizerId,
                        rejectionReason
                ));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read screenings file: " + screeningsFile, e);
        }

        return screenings;
    }

    public void saveScreenings(List<Screening> screenings) {
        try {
            if (screeningsFile.getParent() != null) {
                Files.createDirectories(screeningsFile.getParent());
            }

            List<String> lines = new ArrayList<>();
            for (Screening screening : screenings) {
                String dateTimeStr = screening.getShowDateTime() == null
                        ? ""
                        : screening.getShowDateTime().format(DATE_TIME_FORMAT);

                lines.add(String.join("|",
                        safe(screening.getScreeningId()),
                        safe(screening.getMovieId()),
                        dateTimeStr,
                        safe(screening.getCinemaHall()),
                        String.format(Locale.US, "%.2f", screening.getPrice()),
                        safe(screening.getStatus()),
                        safe(screening.getOrganizerId()),
                        safe(screening.getRejectionReason())
                ));
            }

            Files.write(screeningsFile, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write screenings file: " + screeningsFile, e);
        }
    }

    private String safe(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("|", "")
                .replace("\r\n", " ")
                .replace("\n", " ")
                .replace("\r", " ")
                .trim();
    }
}
