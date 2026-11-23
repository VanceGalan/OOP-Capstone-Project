package ui.customer;

import java.util.List;

/**
 * Business rules for booking (validation happens HERE, not in the UI).
 * It depends on the BookingRepository interface, not on a specific file class.
 */
public class BookingService {

    public static final int MAX_SEATS_PER_BOOKING = 10;

    private final BookingRepository repository;

    public BookingService(BookingRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("BookingRepository is required.");
        }
        this.repository = repository;
    }

    /** Validates the request, creates the booking, saves it, and returns it. */
    public Booking book(String customerId, String movieTitle, String screeningInfo,
                        double pricePerSeat, int seats) throws BookingException {
        if (screeningInfo == null || screeningInfo.isBlank()) {
            throw new BookingException("Please choose a screening.");
        }
        if (seats < 1 || seats > MAX_SEATS_PER_BOOKING) {
            throw new BookingException("Seats must be between 1 and " + MAX_SEATS_PER_BOOKING + ".");
        }
        Booking booking = Booking.createNew(customerId, movieTitle, screeningInfo, seats, pricePerSeat);
        repository.save(booking);
        return booking;
    }

    public List<Booking> getBookingsOf(String customerId) throws BookingException {
        return repository.findByCustomer(customerId);
    }
}
