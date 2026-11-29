package service.payment;

import model.Movie;
import model.Screening;
import model.Seat;
import model.User;

import java.util.List;
import java.util.stream.Collectors;

public record CheckoutRequest(User customer, Movie movie, Screening screening, List<Seat> selectedSeats) {
    public static final double BOOKING_FEE_PER_TICKET = 25.0;

    public CheckoutRequest {
        selectedSeats = selectedSeats == null ? List.of() : List.copyOf(selectedSeats);
    }

    public int getTicketCount() {
        return selectedSeats.size();
    }

    public double getSubtotal() {
        return getTicketCount() * screening.getPrice();
    }

    public double getBookingFee() {
        return getTicketCount() * BOOKING_FEE_PER_TICKET;
    }

    public double getTotalAmount() {
        return getSubtotal() + getBookingFee();
    }

    public String getSeatLabelsText() {
        return selectedSeats.stream()
                .map(Seat::getSeatLabel)
                .collect(Collectors.joining(", "));
    }

    public String getFormattedRuntime() {
        int mins = movie.getDurationMins();
        int hours = mins / 60;
        int remaining = mins % 60;
        return hours <= 0 ? remaining + "m" : hours + "h " + remaining + "m";
    }
}
