package ui.customer;

import model.Customer;
import model.Movie;
import model.Screening;
import model.Seat;
import model.User;
import service.AuthService;
import service.SeatService;
import service.payment.CheckoutRequest;
import service.payment.CheckoutResult;
import ui.payment.PaymentScreen;
import ui.payment.TicketScreen;
import util.Theme;
import service.payment.CheckoutFacade;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;

public class BookingSummary {
    //private static final Pattern DURATION_PATTERN = Pattern.compile("(\\d+)\\s*min");

    private final JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
    private final CustomerContext context;
    private final SeatService seatService;

    public BookingSummary(CustomerContext context) {
        this(context, new SeatService());
    }

    public BookingSummary(CustomerContext context, SeatService seatService) {
        this.context = context;
        this.seatService = seatService == null ? new SeatService() : seatService;
        Theme.applyTheme();
        buildUi();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void buildUi() {
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        CustomerContext.MovieItem movie = context != null ? context.getSelectedMovie() : null;
        CustomerContext.ScreeningItem screening =
                context != null ? context.getSelectedScreening() : null;
        List<String> seats = context != null ? context.getSelectedSeats() : List.of();

        String title = movie != null ? movie.title() : "No movie selected";
        String accent = movie != null ? movie.accentHex() : "#1E3A8A";
        String screeningText = formatScreeningText(screening);
        double pricePerSeat = screening != null ? screening.price() : 0.0;
        double subtotal = seats.size() * pricePerSeat;

        JPanel card = buildSummaryCard(title, accent, screeningText, seats, subtotal);
        JPanel actions = buildActionBar(movie, screening, seats, screeningText);

        mainPanel.add(card, BorderLayout.CENTER);
        mainPanel.add(actions, BorderLayout.SOUTH);
    }

    private JPanel buildSummaryCard(
            String title,
            String accent,
            String screeningText,
            List<String> seats,
            double subtotal
    ) {
        JPanel card = new JPanel(new BorderLayout(14, 0));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5, 0xE7, 0xEB), 1, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JPanel thumb = new JPanel(new GridBagLayout());
        thumb.setPreferredSize(new Dimension(95, 130));
        thumb.setBackground(Color.decode(accent));
        JLabel thumbLbl = new JLabel(title);
        thumbLbl.setForeground(Color.WHITE);
        thumbLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        thumb.add(thumbLbl);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBackground(Theme.CARD);

        JLabel movieLbl = new JLabel(title);
        movieLbl.setFont(new Font("SansSerif", Font.BOLD, 17));

        JLabel screeningLbl = new JLabel(screeningText);
        screeningLbl.setFont(new Font("SansSerif", Font.BOLD, 12));

        String seatsText = seats.isEmpty() ? "None" : String.join(", ", seats);
        JLabel seatsLbl = new JLabel("Seats: " + seatsText);
        seatsLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        seatsLbl.setForeground(new Color(0x43, 0x38, 0xCA));

        JLabel totalLbl = new JLabel(String.format("Subtotal: ₱%.2f", subtotal));
        totalLbl.setFont(new Font("SansSerif", Font.BOLD, 20));

        details.add(movieLbl);
        details.add(Box.createVerticalStrut(6));
        details.add(screeningLbl);
        details.add(Box.createVerticalStrut(6));
        details.add(seatsLbl);
        details.add(Box.createVerticalStrut(12));
        details.add(totalLbl);

        card.add(thumb, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildActionBar(
            CustomerContext.MovieItem movieItem,
            CustomerContext.ScreeningItem screeningItem,
            List<String> seats,
            String screeningText
    ) {
        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setBackground(Theme.BACKGROUND);

        JButton backBtn = new JButton("Back");
        Theme.styleSecondaryButton(backBtn);
        backBtn.addActionListener(e -> navigate(
                new SeatSelection(context).getMainPanel(),
                "Movie Ticket Booking System - Seat Selection",
                720,
                580
        ));

        JButton proceedBtn = new JButton("Proceed to Payment →");
        Theme.stylePrimaryButton(proceedBtn);
        proceedBtn.setEnabled(screeningItem != null && !seats.isEmpty());
        proceedBtn.addActionListener(e ->
                openPaymentScreen(movieItem, screeningItem, seats, screeningText)
        );

        actions.add(backBtn);
        actions.add(proceedBtn);
        return actions;
    }

    private void openPaymentScreen(
            CustomerContext.MovieItem movieItem,
            CustomerContext.ScreeningItem screeningItem,
            List<String> seatLabels,
            String screeningText
    ) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
        if (frame == null || screeningItem == null || seatLabels.isEmpty()) {
            return;
        }

        CheckoutRequest request;
        try {
            request = buildCheckoutRequest(movieItem, screeningItem, seatLabels);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    ex.getMessage(),
                    "Booking unavailable",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Runnable onBackToSummary = () -> showFixedScreen(
                frame,
                new BookingSummary(context, seatService).getMainPanel(),
                "Movie Ticket Booking System - Booking Summary",
                560,
                440
        );


        PaymentScreen paymentScreen = new PaymentScreen(
                request,
                onBackToSummary,
                result -> handleCheckoutSuccess(frame, result, screeningText),
                new CheckoutFacade(
                        context.getMovieService(),
                        context.getScreeningService(),
                        seatService
                )
        );

        showPackedScreen(
                frame,
                paymentScreen.getMainPanel(),
                "Movie Ticket Booking System - Payment"
        );
    }

    private void handleCheckoutSuccess(
            JFrame frame,
            CheckoutResult result,
            String screeningText
    ) {
        if (context != null) {
            List<String> bookedSeats = result.request().selectedSeats().stream()
                    .map(Seat::getSeatLabel)
                    .toList();
            context.addBooking(new CustomerContext.BookingItem(
                    result.booking().getBookingId(),
                    result.booking().getScreeningId(),
                    result.request().movie().getTitle(),
                    screeningText,
                    bookedSeats,
                    result.payment().getAmount(),
                    result.booking().getStatus()
            ));
            context.setSelectedSeats(List.of());
        }

        Runnable onBackToDashboard = () -> showFixedScreen(
                frame,
                new CustomerDashboard(context).getMainPanel(),
                "Movie Ticket Booking System - Customer Dashboard",
                900,
                600
        );

        TicketScreen ticketScreen =
                new TicketScreen(result, onBackToDashboard, true, true);
        showPackedScreen(
                frame,
                ticketScreen.getMainPanel(),
                "Movie Ticket Booking System - Ticket"
        );
    }

    private CheckoutRequest buildCheckoutRequest(
            CustomerContext.MovieItem movieItem,
            CustomerContext.ScreeningItem screeningItem,
            List<String> seatLabels
    ) {
        User customer = resolveCustomer();
        Movie movie = resolveMovie(movieItem);
        Screening screening = resolveScreening(screeningItem, movie);
        List<Seat> seats = seatService.toSeatObjects(screening.getScreeningId(), seatLabels);
        return new CheckoutRequest(customer, movie, screening, seats);
    }

    private User resolveCustomer() {
        User loggedIn = AuthService.getCurrentUser();

        if (!(loggedIn instanceof Customer customer)
                || context == null
                || !java.util.Objects.equals(
                customer.getUserId(),
                context.getCustomerId()
        )) {
            throw new IllegalStateException(
                    "Your customer session is unavailable. Please log in again."
            );
        }

        return customer;
    }

    private Movie resolveMovie(CustomerContext.MovieItem item) {
        if (item == null || context == null || context.getMovieService() == null) {
            throw new IllegalStateException(
                    "Movie selection is missing. Return to Browse Movies."
            );
        }

        Movie movie = context.getMovieService().getMovieById(item.id());
        if (movie == null) {
            throw new IllegalStateException(
                    "This movie is no longer available. Return to Browse Movies."
            );
        }
        return movie;
    }

    private Screening resolveScreening(
            CustomerContext.ScreeningItem item,
            Movie movie
    ) {
        if (item == null || movie == null
                || context == null || context.getScreeningService() == null) {
            throw new IllegalStateException(
                    "Screening selection is missing. Return to Movie Detail."
            );
        }

        Screening screening =
                context.getScreeningService().getScreeningById(item.screeningId());

        if (screening == null
                || !java.util.Objects.equals(screening.getMovieId(), movie.getMovieId())) {
            throw new IllegalStateException(
                    "This screening is no longer available. Choose another showtime."
            );
        }

        if (!service.ScreeningService.STATUS_APPROVED.equalsIgnoreCase(screening.getStatus())
                || screening.getShowDateTime() == null
                || !screening.getShowDateTime().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "This screening is no longer available. Choose another showtime."
            );
        }

        return screening;
    }

    /*private static int parseDurationMins(String meta) {
        if (meta == null) {
            return 120;
        }
        Matcher matcher = DURATION_PATTERN.matcher(meta);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException ignored) {
            }
        }
        return 120;
    }*/

    private static String formatScreeningText(CustomerContext.ScreeningItem screening) {
        if (screening == null) {
            return "No screening selected";
        }
        return screening.displayDateTime()
                + " | " + screening.cinemaHall()
                + " (" + screening.screeningId() + ")";
    }

    private void navigate(JPanel panel, String title, int width, int height) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
        showFixedScreen(frame, panel, title, width, height);
    }

    private static void showFixedScreen(
            JFrame frame,
            JPanel panel,
            String title,
            int width,
            int height
    ) {
        if (frame == null) {
            return;
        }
        frame.setTitle(title);
        frame.setContentPane(panel);
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }

    private static void showPackedScreen(JFrame frame, JPanel panel, String title) {
        if (frame == null) {
            return;
        }
        frame.setTitle(title);
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }
}
