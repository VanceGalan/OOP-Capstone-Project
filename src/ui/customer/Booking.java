package ui.customer;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * One ticket booking made by a customer.
 *
 * ENCAPSULATION: all fields are private and final (read-only after creation).
 * Other classes can only read them through getters.
 */
public class Booking {
    private static final String SEPARATOR = "|";

    private final String bookingId;
    private final String customerId;
    private final String movieTitle;
    private final String screeningInfo;
    private final int seats;
    private final double totalPrice;
    private final LocalDateTime bookedAt;

    public Booking(String bookingId, String customerId, String movieTitle,
                   String screeningInfo, int seats, double totalPrice,
                   LocalDateTime bookedAt) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.movieTitle = movieTitle;
        this.screeningInfo = screeningInfo;
        this.seats = seats;
        this.totalPrice = totalPrice;
        this.bookedAt = bookedAt;
    }

    /** Creates a brand-new booking with a generated id and the current time. */
    public static Booking createNew(String customerId, String movieTitle,
                                    String screeningInfo, int seats, double pricePerSeat) {
        String id = "BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new Booking(id, customerId, movieTitle, screeningInfo,
                seats, seats * pricePerSeat, LocalDateTime.now());
    }

    // ---------- File handling helpers ----------

    /** Converts this booking into ONE line of text for the file. */
    public String toFileLine() {
        return String.join(SEPARATOR,
                bookingId, customerId, clean(movieTitle), clean(screeningInfo),
                String.valueOf(seats), String.valueOf(totalPrice), bookedAt.toString());
    }

    /** Rebuilds a booking from ONE line of the file. */
    public static Booking fromFileLine(String line) throws BookingException {
        String[] p = line.split("\\|", -1);
        if (p.length != 7) {
            throw new BookingException("Corrupted booking line: " + line);
        }
        try {
            return new Booking(p[0], p[1], p[2], p[3],
                    Integer.parseInt(p[4]), Double.parseDouble(p[5]),
                    LocalDateTime.parse(p[6]));
        } catch (RuntimeException e) {   // NumberFormatException, DateTimeParseException
            throw new BookingException("Invalid data in booking line: " + line, e);
        }
    }

    // Remove the separator so user text can never break the file format.
    private String clean(String text) {
        return text == null ? "" : text.replace(SEPARATOR, "/");
    }

    // ------------------ Getters --------------------------------------
    public String getBookingId()      { return bookingId; }
    public String getCustomerId()     { return customerId; }
    public String getMovieTitle()     { return movieTitle; }
    public String getScreeningInfo()  { return screeningInfo; }
    public int getSeats()             { return seats; }
    public double getTotalPrice()     { return totalPrice; }
    public LocalDateTime getBookedAt(){ return bookedAt; }
}
