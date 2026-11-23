package ui.customer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * FILE HANDLING: saves bookings to  data/bookings.txt  (one booking per line).
 * Every IOException is caught here and converted to our own BookingException
 * so the UI only has to know about ONE exception type.
 */
public class FileBookingRepository implements BookingRepository {

    private final Path file;

    public FileBookingRepository() {
        this(Paths.get("data", "bookings.txt"));
    }

    public FileBookingRepository(Path file) {
        this.file = file;
    }

    @Override
    public void save(Booking booking) throws BookingException {
        try {
            Files.createDirectories(file.getParent());          // make the folder if missing
            Files.write(file,
                    List.of(booking.toFileLine()),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new BookingException("Could not save the booking to file.", e);
        }
    }

    @Override
    public List<Booking> findByCustomer(String customerId) throws BookingException {
        List<Booking> result = new ArrayList<>();
        if (!Files.exists(file)) {
            return result;                                      // no bookings yet = empty list
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                try {
                    Booking b = Booking.fromFileLine(line);
                    if (b.getCustomerId().equals(customerId)) {
                        result.add(b);
                    }
                } catch (BookingException badLine) {
                    // skip ONE bad line, keep reading the rest
                }
            }
        } catch (IOException e) {
            throw new BookingException("Could not read the bookings file.", e);
        }
        return result;
    }
}
