package service.payment;

import model.Booking;
import model.Payment;
import model.Seat;
import model.Ticket;

import java.util.Date;

public class CheckoutFacade {
    private final PaymentFileStore fileStore;

    public CheckoutFacade() {
        this(new PaymentFileStore());
    }

    public CheckoutFacade(PaymentFileStore fileStore) {
        this.fileStore = fileStore;
    }

    public CheckoutResult completeCheckout(CheckoutRequest request, PaymentStrategy strategy) {
        if (request == null || request.customer() == null || request.movie() == null || request.screening() == null) {
            throw new IllegalArgumentException("Incomplete booking details.");
        }
        if (request.selectedSeats().isEmpty()) {
            throw new IllegalArgumentException("At least one seat must be selected.");
        }
        if (strategy == null) {
            throw new IllegalArgumentException("Please select a payment method.");
        }

        for (Seat seat : request.selectedSeats()) {
            if (seat.isReserved()) {
                throw new IllegalArgumentException("Seat " + seat.getSeatLabel() + " is already reserved.");
            }
        }

        double totalAmount = request.getTotalAmount();
        if (!strategy.pay(totalAmount)) {
            throw new IllegalStateException("Payment could not be completed.");
        }

        for (Seat seat : request.selectedSeats()) {
            seat.reserveSeat();
        }

        Date now = new Date();
        String bookingId = fileStore.nextBookingId();
        Booking booking = new Booking(
                bookingId,
                request.customer().getUserId(),
                request.screening().getScreeningId(),
                now,
                "Pending"
        );
        booking.confirmBooking();

        String paymentId = fileStore.nextPaymentId();
        Payment payment = new Payment(
                paymentId,
                bookingId,
                totalAmount,
                strategy.getMethodName(),
                "Pending"
        );
        payment.processPay();

        String ticketId = fileStore.nextTicketId();
        Ticket ticket = new Ticket(
                ticketId,
                bookingId,
                null,
                request.screening().getCinemaHall(),
                now
        );
        ticket.generateQRCode();

        fileStore.saveReservedSeats(request.selectedSeats());
        fileStore.saveBooking(booking, request.getSeatLabelsText());
        fileStore.savePayment(payment);
        fileStore.saveTicket(ticket);

        return new CheckoutResult(request, booking, payment, ticket);
    }
}
