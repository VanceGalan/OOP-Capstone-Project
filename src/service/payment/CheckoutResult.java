package service.payment;

import model.Booking;
import model.Payment;
import model.Ticket;

public record CheckoutResult(
        CheckoutRequest request,
        Booking booking,
        Payment payment,
        Ticket ticket
) {
}
