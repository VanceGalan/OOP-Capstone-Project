package ui.customer;

import service.MovieService;
import service.ScreeningService;

/**
 * Shared dependency and navigation context passed across Customer screens
 * so UI forms stay decoupled from global singletons and login/main entrypoints.
 *
 * ENCAPSULATION: private final fields + getters only (no setters).
 */
public class CustomerContext {

    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final BookingService bookingService;
    private final String customerId;
    private final String customerName;
    private final Runnable onLogout;

    public CustomerContext(MovieService movieService,
                           ScreeningService screeningService,
                           String customerId,
                           String customerName,
                           Runnable onLogout) {
        // EXCEPTION HANDLING: fail early if something required is missing.
        if (movieService == null || screeningService == null) {
            throw new IllegalArgumentException("MovieService and ScreeningService are required.");
        }
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer id is required.");
        }
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.bookingService = new BookingService(new FileBookingRepository());
        this.customerId = customerId;
        this.customerName = (customerName == null || customerName.isBlank()) ? "Customer" : customerName;
        this.onLogout = onLogout;
    }

    public MovieService getMovieService()         { return movieService; }
    public ScreeningService getScreeningService() { return screeningService; }
    public BookingService getBookingService()     { return bookingService; }
    public String getCustomerId()                 { return customerId; }
    public String getCustomerName()               { return customerName; }

    /** Runs the logout callback given by the Login screen (if any). */
    public void logout() {
        if (onLogout != null) {
            onLogout.run();
        }
    }
}
