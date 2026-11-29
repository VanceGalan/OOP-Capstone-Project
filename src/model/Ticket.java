package model;

import java.util.Date;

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
