package service.payment;

import model.Booking;
import model.Payment;
import model.Seat;
import model.Ticket;
import service.SeatService;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CheckoutFacade {
    private final PaymentFileStore fileStore;
    private final SeatService seatService;

    public CheckoutFacade() {
        this(new SeatService());
    }

    private CheckoutFacade(SeatService sharedSeatService) {
        this(new PaymentFileStore(sharedSeatService), sharedSeatService);
    }

    public CheckoutFacade(PaymentFileStore fileStore) {
        this(fileStore, new SeatService());
    }

    public CheckoutFacade(PaymentFileStore fileStore, SeatService seatService) {
        this.seatService = seatService == null ? new SeatService() : seatService;
        this.fileStore = fileStore == null ? new PaymentFileStore(this.seatService) : fileStore;
    }

    public CheckoutResult completeCheckout(CheckoutRequest request, PaymentStrategy strategy) {
        validateRequest(request, strategy);
        validateSeatsAvailable(request);

        double totalAmount = request.getTotalAmount();
        if (!strategy.pay(totalAmount)) {
            throw new IllegalStateException("Payment could not be completed.");
        }

        return finalizeCheckout(request, strategy, totalAmount);
    }

    private void validateRequest(CheckoutRequest request, PaymentStrategy strategy) {
        if (request == null
                || request.customer() == null
                || request.movie() == null
                || request.screening() == null) {
            throw new IllegalArgumentException("Incomplete booking details.");
        }
        if (request.selectedSeats().isEmpty()) {
            throw new IllegalArgumentException("At least one seat must be selected.");
        }
        if (strategy == null) {
            throw new IllegalArgumentException("Please select a payment method.");
        }
    }

    private void validateSeatsAvailable(CheckoutRequest request) {
        String screeningId = request.screening().getScreeningId();
        Set<String> seenLabels = new HashSet<>();

        for (Seat seat : request.selectedSeats()) {
            if (seat == null) {
                throw new IllegalArgumentException("Selected seat cannot be empty.");
            }

            String label = SeatService.normalizeLabel(seat.getSeatLabel());
            if (seat.getScreeningId() != null
                    && !seat.getScreeningId().isBlank()
                    && !seat.getScreeningId().equals(screeningId)) {
                throw new IllegalArgumentException(
                        "Seat " + label + " does not belong to this screening."
                );
            }
            if (!seenLabels.add(label)) {
                throw new IllegalArgumentException("Duplicate seat selected: " + label);
            }
            if (seat.isReserved()) {
                throw new IllegalArgumentException("Seat " + label + " is already reserved.");
            }
        }

        // Re-check data/seats.txt right before payment so two bookings can't take the same seat.
        List<String> takenSeats = seatService.findAlreadyReservedLabels(
                screeningId,
                request.selectedSeats()
        );
        if (!takenSeats.isEmpty()) {
            throw new IllegalStateException(
                    "Seat(s) already reserved: " + String.join(", ", takenSeats)
                            + ". Please choose different seats."
            );
        }
    }

    private CheckoutResult finalizeCheckout(
            CheckoutRequest request,
            PaymentStrategy strategy,
            double totalAmount
    ) {
        Date now = new Date();
        Booking booking = createConfirmedBooking(request, now);
        Payment payment = createProcessedPayment(booking, strategy, totalAmount);
        Ticket ticket = createIssuedTicket(request, booking, now);

        seatService.reserveSeats(request.selectedSeats());
        fileStore.saveBooking(booking, request.getSeatLabelsText());
        fileStore.savePayment(payment);
        fileStore.saveTicket(ticket);

        return new CheckoutResult(request, booking, payment, ticket);
    }

    private Booking createConfirmedBooking(CheckoutRequest request, Date now) {
        String bookingId = fileStore.nextBookingId();
        Booking booking = new Booking(
                bookingId,
                request.customer().getUserId(),
                request.screening().getScreeningId(),
                now,
                "Pending"
        );
        booking.confirmBooking();
        return booking;
    }

    private Payment createProcessedPayment(
            Booking booking,
            PaymentStrategy strategy,
            double totalAmount
    ) {
        String paymentId = fileStore.nextPaymentId();
        Payment payment = new Payment(
                paymentId,
                booking.getBookingId(),
                totalAmount,
                strategy.getMethodName(),
                "Pending"
        );
        payment.processPay();
        return payment;
    }

    private Ticket createIssuedTicket(CheckoutRequest request, Booking booking, Date now) {
        String ticketId = fileStore.nextTicketId();
        Ticket ticket = new Ticket(
                ticketId,
                booking.getBookingId(),
                null,
                request.screening().getCinemaHall(),
                now
        );
        ticket.generateQRCode();
        return ticket;
    }
}
