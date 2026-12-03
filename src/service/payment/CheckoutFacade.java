package service.payment;

import exception.InvalidPaymentException;
import exception.SeatUnavailableException;
import model.Booking;
import model.Movie;
import model.Payment;
import model.Screening;
import model.Seat;
import model.Ticket;
import service.MovieService;
import service.ScreeningService;
import service.SeatService;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class CheckoutFacade {
    private final PaymentFileStore fileStore;
    private final SeatService seatService;
    private final MovieService movieService;
    private final ScreeningService screeningService;

    public CheckoutFacade(
            MovieService movieService,
            ScreeningService screeningService,
            SeatService seatService
    ) {
        if (movieService == null || screeningService == null) {
            throw new IllegalArgumentException(
                    "MovieService and ScreeningService are required."
            );
        }

        this.movieService = movieService;
        this.screeningService = screeningService;
        this.seatService = seatService == null ? new SeatService() : seatService;
        this.fileStore = new PaymentFileStore(this.seatService);
    }

    public CheckoutResult completeCheckout(
            CheckoutRequest request,
            PaymentStrategy strategy
    ) throws SeatUnavailableException, InvalidPaymentException {
        validateRequest(request, strategy);
        validateCurrentCatalog(request);
        validateSeatsAvailable(request);

        double totalAmount = request.getTotalAmount();
        if (!strategy.pay(totalAmount)) {
            throw new InvalidPaymentException("Payment could not be completed.");
        }

        return finalizeCheckout(request, strategy, totalAmount);
    }

    private void validateRequest(
            CheckoutRequest request,
            PaymentStrategy strategy
    ) throws InvalidPaymentException {
        if (request == null
                || request.customer() == null
                || request.movie() == null
                || request.screening() == null) {
            throw new IllegalArgumentException("Incomplete booking details.");
        }
        if (request.selectedSeats().isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one seat must be selected."
            );
        }
        if (strategy == null) {
            throw new InvalidPaymentException(
                    "Please select a payment method."
            );
        }
    }

    private void validateSeatsAvailable(
            CheckoutRequest request
    ) throws SeatUnavailableException {
        String screeningId = request.screening().getScreeningId();
        Set<String> seenLabels = new HashSet<>();

        for (Seat seat : request.selectedSeats()) {
            if (seat == null) {
                throw new IllegalArgumentException(
                        "Selected seat cannot be empty."
                );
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
                throw new SeatUnavailableException(
                        "Duplicate seat selected: " + label
                );
            }
            if (seat.isReserved()) {
                throw new SeatUnavailableException(
                        "Seat " + label + " is already reserved."
                );
            }
        }

        List<String> takenSeats = seatService.findAlreadyReservedLabels(
                screeningId,
                request.selectedSeats()
        );
        if (!takenSeats.isEmpty()) {
            throw new SeatUnavailableException(
                    "Seat(s) already reserved: "
                            + String.join(", ", takenSeats)
                            + ". Please choose different seats."
            );
        }
    }

    private CheckoutResult finalizeCheckout(
            CheckoutRequest request,
            PaymentStrategy strategy,
            double totalAmount
    ) throws InvalidPaymentException {
        Date now = new Date();
        Booking booking = createConfirmedBooking(request, now);
        Payment payment = createProcessedPayment(
                booking,
                strategy,
                totalAmount
        );
        Ticket ticket = createIssuedTicket(request, booking, now);

        seatService.reserveSeats(request.selectedSeats());
        fileStore.saveBooking(booking, request.getSeatLabelsText());
        fileStore.savePayment(payment);
        fileStore.saveTicket(ticket);

        return new CheckoutResult(request, booking, payment, ticket);
    }

    private Booking createConfirmedBooking(
            CheckoutRequest request,
            Date now
    ) {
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
    ) throws InvalidPaymentException {
        String paymentId = fileStore.nextPaymentId();
        Payment payment = new Payment(
                paymentId,
                booking.getBookingId(),
                totalAmount,
                strategy.getMethodName(),
                "Pending"
        );
        if (!payment.processPay()) {
            throw new InvalidPaymentException("Payment could not be processed.");
        }
        return payment;
    }

    private Ticket createIssuedTicket(
            CheckoutRequest request,
            Booking booking,
            Date now
    ) {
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

    private void validateCurrentCatalog(CheckoutRequest request) {
        Movie currentMovie =
                movieService.getMovieById(request.movie().getMovieId());

        if (currentMovie == null) {
            throw new IllegalStateException(
                    "This movie is no longer available. Please start again."
            );
        }

        Screening currentScreening =
                screeningService.getScreeningById(
                        request.screening().getScreeningId()
                );

        if (currentScreening == null
                || !Objects.equals(
                currentScreening.getMovieId(),
                currentMovie.getMovieId()
        )) {
            throw new IllegalStateException(
                    "This screening is no longer available. Choose another showtime."
            );
        }

        if (!ScreeningService.STATUS_APPROVED.equalsIgnoreCase(
                currentScreening.getStatus())
                || currentScreening.getShowDateTime() == null
                || !currentScreening.getShowDateTime()
                .isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "This screening is no longer available. Choose another showtime."
            );
        }

        if (Double.compare(
                currentScreening.getPrice(),
                request.screening().getPrice()
        ) != 0) {
            throw new IllegalStateException(
                    "The ticket price changed. Please review your booking again."
            );
        }
    }
}