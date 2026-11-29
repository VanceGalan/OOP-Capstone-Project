package model;

import java.util.Date;

public class Booking {
    private String bookingId;
    private String customerId;
    private String screeningId;
    private Date bookingDate;
    private String status;

    public Booking(String bookingId, String customerId, String screeningId, Date bookingDate, String status) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.screeningId = screeningId;
        this.bookingDate = bookingDate;
        this.status = status;
    }

    public double calculateTotal() {

        return 0;
    }

    public void confirmBooking() {
        this.status = "Confirmed";
    }

    public void cancelBooking() {
        this.status = "Pending Refund";
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getScreeningId() {
        return screeningId;
    }

    public void setScreeningId(String screeningId) {
        this.screeningId = screeningId;
    }

    public Date getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(Date bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
