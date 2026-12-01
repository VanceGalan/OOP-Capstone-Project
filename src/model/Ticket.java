package model;

import java.util.Date;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Ticket {
    private String ticketId;
    private String bookingId;
    private String qrCode;
    private String cinemaHall;
    private Date issuedAt;

    public Ticket(String ticketId, String bookingId, String qrCode, String cinemaHall, Date issuedAt) {
        this.ticketId = ticketId;
        this.bookingId = bookingId;
        this.qrCode = qrCode;
        this.cinemaHall = cinemaHall;
        this.issuedAt = issuedAt;
    }

    public String generateQRCode() {
        if (qrCode == null || qrCode.isBlank()) {
            qrCode = "QR-" + ticketId + "-" + bookingId;
        }
        return qrCode;
    }

    public boolean validateTicket() {
        return ticketId != null && !ticketId.isBlank()
                && bookingId != null && !bookingId.isBlank()
                && qrCode != null && !qrCode.isBlank();
    }

    public void saveTicketToFile() {
        String safeId = (ticketId == null || ticketId.isBlank()) ? "TICKET" : ticketId.replaceAll("[^a-zA-Z0-9_-]", "_");
        Path dir = Paths.get("data", "saved_tickets");
        Path file = dir.resolve(safeId + ".txt");
        String formattedDate = issuedAt == null ? "" : issuedAt.toInstant().atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String line = String.join("|", sanitizePipe(ticketId), sanitizePipe(bookingId),
                sanitizePipe(qrCode), sanitizePipe(cinemaHall), formattedDate);

        try {
            Files.createDirectories(dir);
            Files.writeString(file, line + System.lineSeparator(), StandardCharsets.UTF_8);
        } catch (IOException e){
            throw new RuntimeException("Failed to save ticket: " + file, e);
        }
    }

    private String sanitizePipe(String value) {
        return value == null ? "" : value.replace("|", "");
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public String getCinemaHall() {
        return cinemaHall;
    }

    public void setCinemaHall(String cinemaHall) {
        this.cinemaHall = cinemaHall;
    }

    public Date getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(Date issuedAt) {
        this.issuedAt = issuedAt;
    }
}
