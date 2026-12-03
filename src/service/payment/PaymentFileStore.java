package service.payment;

import model.Booking;
import model.Payment;
import model.Seat;
import model.Ticket;
import service.SeatService;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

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
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SeatService seatService;

    public PaymentFileStore() {
        this(new SeatService());
    }

    public PaymentFileStore(SeatService seatService) {
        this.seatService = seatService == null ? new SeatService() : seatService;
    }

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

    public StoredTicket findTicketByBookingId(String bookingId) {
        if (bookingId == null || bookingId.isBlank()) {
            return null;
        }

        for (String line : readLines(TICKETS_FILE)) {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 5) {
                continue;
            }

            if (bookingId.trim().equals(parts[1].trim())) {
                return new StoredTicket(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim(),
                        parts[4].trim()
                );
            }
        }

        return null;
    }

    public void saveReservedSeats(List<Seat> seats) {
        seatService.reserveSeats(seats);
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

            String prefix = "";
            if (Files.exists(file) && Files.size(file) > 0) {
                String existing = Files.readString(file, StandardCharsets.UTF_8);
                if (!existing.endsWith("\n") && !existing.endsWith("\r")) {
                    prefix = System.lineSeparator();
                }
            }

            Files.writeString(
                    file,
                    prefix + line + System.lineSeparator(),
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

    public record StoredBooking(
            String bookingId,
            String customerId,
            String screeningId,
            List<String> seats,
            String status,
            double amount
    ) {}

    public record StoredTicket(
            String ticketId,
            String bookingId,
            String qrCode,
            String cinemaHall,
            String issuedAt
    ) {}

    public List<StoredBooking> loadBookingsForCustomer(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return List.of();
        }

        Map<String, Double> amountsByBookingId = new HashMap<>();
        for (String line : readLines(PAYMENTS_FILE)) {
            String[] parts = line.split("\\|", -1);
            if (parts.length >= 3) {
                try {
                    amountsByBookingId.put(parts[1], Double.parseDouble(parts[2]));
                } catch (NumberFormatException ignored) {
                    // Skip malformed payment rows.
                }
            }
        }

        List<StoredBooking> result = new ArrayList<>();
        for (String line : readLines(BOOKINGS_FILE)) {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 6 || !customerId.equals(parts[1])) {
                continue;
            }

            List<String> seats = parts[3].isBlank()
                    ? List.of()
                    : Arrays.stream(parts[3].split(","))
                    .map(String::trim)
                    .filter(seat -> !seat.isEmpty())
                    .toList();

            result.add(new StoredBooking(
                    parts[0],
                    parts[1],
                    parts[2],
                    seats,
                    parts[5],
                    amountsByBookingId.getOrDefault(parts[0], 0.0)
            ));
        }

        return result;
    }

    public synchronized void markBookingAndPaymentRefunded(String bookingId) {
        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID is required.");
        }

        List<String> bookingLines = readLines(BOOKINGS_FILE);
        List<String> paymentLines = readLines(PAYMENTS_FILE);

        updateStatus(
                bookingLines,
                bookingId,
                0,
                5,
                "Confirmed",
                "Refunded",
                "Booking"
        );

        refundPaymentRecord(paymentLines, bookingId);

        writeLines(BOOKINGS_FILE, bookingLines);
        writeLines(PAYMENTS_FILE, paymentLines);
    }

    private void refundPaymentRecord(List<String> paymentLines, String bookingId) {
        for (int i = 0; i < paymentLines.size(); i++) {
            String[] parts = paymentLines.get(i).split("\\|", -1);

            if (parts.length < 5 || !bookingId.equals(parts[1])) {
                continue;
            }

            if ("Refunded".equalsIgnoreCase(parts[4])) {
                return;
            }

            double amount = parsePaymentAmount(parts[2], bookingId);
            Payment payment = new Payment(
                    parts[0],
                    parts[1],
                    amount,
                    parts[3],
                    parts[4]
            );

            if (!payment.refundPay()) {
                throw new IllegalStateException(
                        "Payment is not in the expected status: " + payment.getStatus()
                );
            }

            parts[4] = payment.getStatus();
            paymentLines.set(i, String.join("|", parts));
            return;
        }

        throw new IllegalArgumentException(
                "Payment record not found for booking " + bookingId
        );
    }

    private double parsePaymentAmount(String rawAmount, String bookingId) {
        try {
            return Double.parseDouble(rawAmount.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalStateException(
                    "Invalid payment amount for booking " + bookingId,
                    ex
            );
        }
    }

    private void updateStatus(
            List<String> lines,
            String bookingId,
            int idColumn,
            int statusColumn,
            String expectedStatus,
            String newStatus,
            String recordType
    ) {
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split("\\|", -1);

            if (parts.length <= statusColumn
                    || !bookingId.equals(parts[idColumn])) {
                continue;
            }

            if (newStatus.equalsIgnoreCase(parts[statusColumn])) {
                return; // Already updated.
            }

            if (!expectedStatus.equalsIgnoreCase(parts[statusColumn])) {
                throw new IllegalStateException(
                        recordType + " is not in the expected status: "
                                + parts[statusColumn]
                );
            }

            parts[statusColumn] = newStatus;
            lines.set(i, String.join("|", parts));
            return;
        }

        throw new IllegalArgumentException(
                recordType + " record not found for booking " + bookingId
        );
    }
}
