package ui.customer;

import java.util.List;

/**
 * ABSTRACTION: this interface says WHAT a booking storage must do,
 * not HOW. Today we store in a text file; tomorrow it could be a database
 * and BookingService would not need to change.
 */
public interface BookingRepository {

    void save(Booking booking) throws BookingException;

    List<Booking> findByCustomer(String customerId) throws BookingException;
}
