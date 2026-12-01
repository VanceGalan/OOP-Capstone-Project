package service;

import model.Seat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class SeatService {
    public static final char[] ROWS = {'A', 'B', 'C', 'D', 'E'};
    public static final int SEATS_PER_ROW = 10;
    public static final int TOTAL_SEATS = ROWS.length * SEATS_PER_ROW;

    private static final Path DEFAULT_SEATS_FILE = Paths.get("data", "seats.txt");

    private final Path seatsFile;

    public SeatService() {
        this(DEFAULT_SEATS_FILE);
    }

    public SeatService(Path seatsFile) {
        this.seatsFile = seatsFile == null ? DEFAULT_SEATS_FILE : seatsFile;
    }

    public List<Seat> getSeatsForScreening(String screeningId) {
        Set<String> reservedLabels = getReservedSeatLabels(screeningId);
        List<Seat> seats = new ArrayList<>(TOTAL_SEATS);

        for (char row : ROWS) {
            for (int number = 1; number <= SEATS_PER_ROW; number++) {
                String label = toSeatLabel(row, number);
                String seatId = buildSeatId(row, number);
                boolean isReserved = reservedLabels.contains(label);
                seats.add(new Seat(seatId, screeningId, row, number, isReserved));
            }
        }
        return seats;
    }

    public Set<String> getReservedSeatLabels(String screeningId) {
        Set<String> reserved = new HashSet<>();
        if (isBlank(screeningId)) {
            return reserved;
        }

        for (Seat seat : loadAllSeats()) {
            if (screeningId.equals(seat.getScreeningId()) && seat.isReserved()) {
                reserved.add(normalizeLabel(seat.getSeatLabel()));
            }
        }
        return reserved;
    }

    public int getAvailableSeatCount(String screeningId) {
        int reservedCount = getReservedSeatLabels(screeningId).size();
        return Math.max(0, TOTAL_SEATS - reservedCount);
    }

    public List<String> findAlreadyReservedLabels(String screeningId, List<Seat> requestedSeats) {
        if (isBlank(screeningId) || requestedSeats == null || requestedSeats.isEmpty()) {
            return List.of();
        }

        Set<String> reservedLabels = getReservedSeatLabels(screeningId);
        Set<String> conflicts = new LinkedHashSet<>();

        for (Seat seat : requestedSeats) {
            if (seat == null) {
                continue;
            }
            String label = normalizeLabel(seat.getSeatLabel());
            if (reservedLabels.contains(label)) {
                conflicts.add(label);
            }
        }
        return new ArrayList<>(conflicts);
    }

    public List<Seat> toSeatObjects(String screeningId, List<String> seatLabels) {
        if (isBlank(screeningId) || seatLabels == null || seatLabels.isEmpty()) {
            return List.of();
        }

        Set<String> reservedLabels = getReservedSeatLabels(screeningId);
        List<Seat> result = new ArrayList<>();

        for (String rawLabel : seatLabels) {
            String label = normalizeLabel(rawLabel);
            if (label.length() < 2) {
                continue;
            }
            char row = label.charAt(0);
            int number = parseSeatNumber(label.substring(1));
            if (!Character.isLetter(row) || number <= 0) {
                continue;
            }
            String seatId = buildSeatId(row, number);
            boolean isReserved = reservedLabels.contains(label);
            result.add(new Seat(seatId, screeningId, row, number, isReserved));
        }
        return result;
    }

    public void reserveSeats(List<Seat> seats) {
        if (seats == null || seats.isEmpty()) {
            return;
        }

        List<String> lines = new ArrayList<>(readLines());
        for (Seat seat : seats) {
            if (seat == null) {
                continue;
            }
            seat.reserveSeat();
            ensureSeatId(seat);
            upsertSeatLine(lines, seat);
        }
        writeLines(lines);
    }

    public void releaseSeats(String screeningId, List<String> seatLabels) {
        if (isBlank(screeningId) || seatLabels == null || seatLabels.isEmpty()) {
            return;
        }

        Set<String> targets = new HashSet<>();
        for (String label : seatLabels) {
            targets.add(normalizeLabel(label));
        }

        List<String> updatedLines = new ArrayList<>();
        for (String line : readLines()) {
            Seat seat = parseSeatLine(line);
            if (seat != null
                    && screeningId.equals(seat.getScreeningId())
                    && targets.contains(normalizeLabel(seat.getSeatLabel()))) {
                seat.releaseSeat();
                updatedLines.add(formatSeatLine(seat));
            } else {
                updatedLines.add(line);
            }
        }
        writeLines(updatedLines);
    }

    public static String buildSeatId(char rowLetter, int seatNumber) {
        return "SEAT-" + toSeatLabel(rowLetter, seatNumber);
    }

    public static String toSeatLabel(char rowLetter, int seatNumber) {
        return Character.toUpperCase(rowLetter) + String.valueOf(seatNumber);
    }

    public static String normalizeLabel(String label) {
        return label == null ? "" : label.trim().toUpperCase(Locale.ENGLISH);
    }

    public static int compareSeatLabels(String first, String second) {
        String left = normalizeLabel(first);
        String right = normalizeLabel(second);
        if (left.isEmpty() || right.isEmpty()) {
            return left.compareTo(right);
        }

        int rowCompare = Character.compare(left.charAt(0), right.charAt(0));
        if (rowCompare != 0) {
            return rowCompare;
        }

        int leftNum = parseSeatNumber(left.substring(1));
        int rightNum = parseSeatNumber(right.substring(1));
        return Integer.compare(leftNum, rightNum);
    }

    private List<Seat> loadAllSeats() {
        List<Seat> seats = new ArrayList<>();
        for (String line : readLines()) {
            Seat seat = parseSeatLine(line);
            if (seat != null) {
                seats.add(seat);
            }
        }
        return seats;
    }

    private void upsertSeatLine(List<String> lines, Seat seat) {
        String updated = formatSeatLine(seat);
        for (int i = 0; i < lines.size(); i++) {
            Seat existing = parseSeatLine(lines.get(i));
            if (samePhysicalSeat(existing, seat)) {
                lines.set(i, updated);
                return;
            }
        }
        lines.add(updated);
    }

    private boolean samePhysicalSeat(Seat existing, Seat target) {
        if (existing == null || target == null) {
            return false;
        }
        boolean sameScreening = safe(existing.getScreeningId()).equals(safe(target.getScreeningId()));
        boolean sameRow = Character.toUpperCase(existing.getRowLetter())
                == Character.toUpperCase(target.getRowLetter());
        boolean sameNumber = existing.getSeatNumber() == target.getSeatNumber();
        return sameScreening && sameRow && sameNumber;
    }

    private void ensureSeatId(Seat seat) {
        if (isBlank(seat.getSeatId())) {
            seat.setSeatId(buildSeatId(seat.getRowLetter(), seat.getSeatNumber()));
        }
    }

    private Seat parseSeatLine(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 5) {
            return null;
        }

        String seatId = parts[0].trim();
        String screeningId = parts[1].trim();
        String rowText = parts[2].trim();
        int seatNumber = parseSeatNumber(parts[3].trim());
        boolean isReserved = Boolean.parseBoolean(parts[4].trim());

        if (screeningId.isEmpty() || rowText.isEmpty() || seatNumber <= 0) {
            return null;
        }

        char rowLetter = Character.toUpperCase(rowText.charAt(0));
        return new Seat(seatId, screeningId, rowLetter, seatNumber, isReserved);
    }

    private String formatSeatLine(Seat seat) {
        return String.join("|",
                safe(seat.getSeatId()),
                safe(seat.getScreeningId()),
                String.valueOf(Character.toUpperCase(seat.getRowLetter())),
                String.valueOf(seat.getSeatNumber()),
                String.valueOf(seat.isReserved())
        );
    }

    private List<String> readLines() {
        if (!Files.exists(seatsFile)) {
            return List.of();
        }
        try {
            List<String> nonBlank = new ArrayList<>();
            for (String line : Files.readAllLines(seatsFile, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) {
                    nonBlank.add(line);
                }
            }
            return nonBlank;
        } catch (IOException e) {
            throw new RuntimeException("Failed to read seats file: " + seatsFile, e);
        }
    }

    private void writeLines(List<String> lines) {
        try {
            if (seatsFile.getParent() != null) {
                Files.createDirectories(seatsFile.getParent());
            }
            Files.write(seatsFile, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write seats file: " + seatsFile, e);
        }
    }

    private static int parseSeatNumber(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String safe(String value) {
        return value == null ? "" : value.replace("|", "");
    }
}
