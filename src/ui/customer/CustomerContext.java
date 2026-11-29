package ui.customer;

import service.MovieService;
import service.ScreeningService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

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
            String accentHex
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
    private String email = "juan@example.com";
    private LocalDate birthdate = LocalDate.of(2002, 3, 10);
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
//        seedSampleBookings();
    }

//    private void seedSampleBookings() {
//        bookings.add(new BookingItem(
//                "BK-1001",
//                "SCR-101",
//                "The Last Jeepney",
//                "Sat, Nov 14, 2026 • 7:00 PM | Cinema 1",
//                List.of("A1", "A2"),
//                500.00,
//                "Confirmed"
//        ));
//        bookings.add(new BookingItem(
//                "BK-1002",
//                "SCR-102",
//                "Dune: Part Two",
//                "Sat, Nov 14, 2026 • 7:00 PM | Cinema 1",
//                List.of("C3"),
//                250.00,
//                "Confirmed"
//        ));
//    }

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
}