package service.payment;

import model.Booking;
import model.Payment;
import model.Seat;
import model.Ticket;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PaymentFileStore {
    private static final Path BOOKINGS_FILE = Paths.get("data", "bookings.txt");
    private static final Path PAYMENTS_FILE = Paths.get("data", "payments.txt");
    private static final Path TICKETS_FILE = Paths.get("data", "tickets.txt");
    private static final Path SEATS_FILE = Paths.get("data", "seats.txt");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String nextBookingId() {
        return generateNextId(BOOKINGS_FILE, "BK-");
    }

    public String nextPaymentId() {
        return generateNextId(PAYMENTS_FILE, "PAY-");
    }

    public String nextTicketId() {
        return generateNextId(TICKETS_FILE, "TKT-");
    }

    public void saveBooking(Booking booking, String seatLabels) {
        appendLine(BOOKINGS_FILE, String.join("|",
                safe(booking.getBookingId()),
                safe(booking.getCustomerId()),
                safe(booking.getScreeningId()),
                safe(seatLabels),
                formatDate(booking.getBookingDate()),
                safe(booking.getStatus())
        ));
    }

    public void savePayment(Payment payment) {
        appendLine(PAYMENTS_FILE, String.join("|",
                safe(payment.getPaymentId()),
                safe(payment.getBookingId()),
                String.format(Locale.US, "%.2f", payment.getAmount()),
                safe(payment.getMethod()),
                safe(payment.getStatus())
        ));
    }

    public void saveTicket(Ticket ticket) {
        appendLine(TICKETS_FILE, String.join("|",
                safe(ticket.getTicketId()),
                safe(ticket.getBookingId()),
                safe(ticket.getQrCode()),
                safe(ticket.getCinemaHall()),
                formatDate(ticket.getIssuedAt())
        ));
    }

    public void saveReservedSeats(List<Seat> seats) {
        List<String> lines = new ArrayList<>(readLines(SEATS_FILE));
        for (Seat seat : seats) {
            String updated = String.join("|",
                    safe(seat.getSeatId()),
                    safe(seat.getScreeningId()),
                    String.valueOf(seat.getRowLetter()),
                    String.valueOf(seat.getSeatNumber()),
                    String.valueOf(seat.isReserved())
            );
            boolean replaced = false;
            for (int i = 0; i < lines.size(); i++) {
                String[] parts = lines.get(i).split("\\|", -1);
                if (parts.length >= 2
                        && parts[0].equals(seat.getSeatId())
                        && parts[1].equals(seat.getScreeningId())) {
                    lines.set(i, updated);
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                lines.add(updated);
            }
        }
        writeLines(SEATS_FILE, lines);
    }

    private String generateNextId(Path file, String prefix) {
        int max = 0;
        for (String line : readLines(file)) {
            String[] parts = line.split("\\|", -1);
            if (parts.length > 0 && parts[0].startsWith(prefix)) {
                try {
                    int num = Integer.parseInt(parts[0].substring(prefix.length()));
                    if (num > max) {
                        max = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("%s%03d", prefix, max + 1);
    }

    private String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).format(DATE_FMT);
    }

    static List<String> readLines(Path file) {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            List<String> nonBlank = new ArrayList<>();
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) {
                    nonBlank.add(line);
                }
            }
            return nonBlank;
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file: " + file, e);
        }
    }

    static void writeLines(Path file, List<String> lines) {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write file: " + file, e);
        }
    }

    static void appendLine(Path file, String line) {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(
                    file,
                    line + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to write file: " + file, e);
        }
    }

    static String safe(String value) {
        return value == null ? "" : value.replace("|", "");
    }
}
