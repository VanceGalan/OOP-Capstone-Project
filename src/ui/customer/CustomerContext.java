package ui.customer;

import service.MovieService;
import service.ScreeningService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

import model.Movie;
import model.RefundRequest;
import model.Screening;
import service.RefundRequestService;
import service.payment.PaymentFileStore;

public class CustomerContext {
    public record MovieItem(
            String id,
            String title,
            String genre,
            String meta,
            String rating,
            String nextShowtime,
            int showtimeCount,
            String synopsis,
            String accentHex,
            String posterPath
    ) {}

    public record ScreeningItem(
            String screeningId,
            String movieId,
            String movieTitle,
            LocalDateTime showDateTime,
            String displayDateTime,
            String cinemaHall,
            double price,
            int seatsLeft,
            String status, // Approved, Pending, Rejected
            List<String> reservedSeats
    ) {}

    public record BookingItem(
            String bookingId,
            String screeningId,
            String movieTitle,
            String screeningSummary,
            List<String> seats,
            double totalAmount,
            String status // Confirmed, Pending Refund, Refunded
    ) {}

    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final String customerId;
    private String customerName;
    private String email;
    private LocalDate birthdate;
    private final String role = "Customer";
    private final Runnable onLogout;

    private MovieItem selectedMovie;
    private ScreeningItem selectedScreening;
    private List<String> selectedSeats = new ArrayList<>();
    private final List<BookingItem> bookings = new ArrayList<>();

    public CustomerContext(
            MovieService movieService,
            ScreeningService screeningService,
            String customerId,
            String customerName,
            Runnable onLogout
    ) {
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.customerId = customerId;
        this.customerName = customerName;
        this.onLogout = onLogout;
    }




    public MovieService getMovieService() {
        return movieService;
    }

    public ScreeningService getScreeningService() {
        return screeningService;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(LocalDate birthdate) {
        this.birthdate = birthdate;
    }

    public String getRole() {
        return role;
    }

    public int getAge() {
        if (birthdate == null) {
            return 0;
        }
        return Period.between(birthdate, LocalDate.now()).getYears();
    }

    public boolean isUnderEighteen() {
        return getAge() < 18;
    }

    public Runnable getOnLogout() {
        return onLogout;
    }

    public MovieItem getSelectedMovie() {
        return selectedMovie;
    }

    public void setSelectedMovie(MovieItem selectedMovie) {
        this.selectedMovie = selectedMovie;
        this.selectedScreening = null;
        this.selectedSeats = new ArrayList<>();
    }

    public ScreeningItem getSelectedScreening() {
        return selectedScreening;
    }

    public void setSelectedScreening(ScreeningItem selectedScreening) {
        this.selectedScreening = selectedScreening;
        this.selectedSeats = new ArrayList<>();
    }

    public List<String> getSelectedSeats() {
        return selectedSeats;
    }

    public void setSelectedSeats(List<String> selectedSeats) {
        this.selectedSeats = new ArrayList<>(selectedSeats);
    }

    public List<BookingItem> getBookings() {
        return bookings;
    }

    public void addBooking(BookingItem item) {
        bookings.add(0, item);
    }

    public void loadSavedBookings(
            PaymentFileStore paymentFileStore,
            RefundRequestService refundRequestService
    ) {
        bookings.clear();

        List<PaymentFileStore.StoredBooking> saved =
                paymentFileStore.loadBookingsForCustomer(customerId);

        // addBooking inserts at index 0, so iterate backwards to preserve file order.
        for (int i = saved.size() - 1; i >= 0; i--) {
            PaymentFileStore.StoredBooking row = saved.get(i);

            Screening screening = screeningService == null
                    ? null
                    : screeningService.getScreeningById(row.screeningId());

            Movie movie = screening == null || movieService == null
                    ? null
                    : movieService.getMovieById(screening.getMovieId());

            String movieTitle = movie == null
                    ? "Movie unavailable"
                    : movie.getTitle();

            String screeningSummary = screening == null
                    ? "Screening unavailable"
                    : screening.getFormattedDateTime()
                    + " | "
                    + (screening.getCinemaHall() == null
                    ? "Hall unavailable"
                    : screening.getCinemaHall());

            String status = row.status();
            RefundRequest request =
                    refundRequestService.findByBookingId(row.bookingId());

            if (request != null
                    && RefundRequest.PENDING.equalsIgnoreCase(request.getStatus())) {
                status = "Pending Refund";
            } else if (request != null
                    && RefundRequest.APPROVED.equalsIgnoreCase(request.getStatus())) {
                status = "Refunded";
            }

            addBooking(new BookingItem(
                    row.bookingId(),
                    row.screeningId(),
                    movieTitle,
                    screeningSummary,
                    row.seats(),
                    row.amount(),
                    status
            ));
        }
    }
}