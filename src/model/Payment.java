package model;

public class Payment implements Payable {
    private String paymentId;
    private String bookingId;
    private double amount;
    private String method;
    private String status;

    public Payment(String paymentId, String bookingId, double amount, String method, String status) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.method = method;
        this.status = status;
    }

    @Override
    public boolean processPay() {
        if (amount <= 0 || method == null || method.isBlank()) {
            this.status = "Failed";
            return false;
        }

        this.status = "Paid";
        return true;
    }

    @Override
    public boolean refundPay() {
        if (amount <= 0 || !"Paid".equalsIgnoreCase(status)) {
            return false;
        }

        this.status = "Refunded";
        return true;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
