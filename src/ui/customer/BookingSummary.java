package ui.customer;

import model.Customer;
import model.Movie;
import model.Screening;
import model.Seat;
import model.User;
import service.AuthService;
import service.SeatService;
import service.payment.CheckoutFacade;
import service.payment.CheckoutRequest;
import service.payment.CheckoutResult;
import ui.payment.PaymentScreen;
import ui.payment.PaymentThemeHelper;
import ui.payment.TicketScreen;
import util.Theme;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class BookingSummary {
    private static final int WINDOW_WIDTH = 640;
    private static final int WINDOW_HEIGHT = 520;
    private static final int MIN_SIDE_MARGIN = 20;
    private static final int MAX_CONTENT_WIDTH = 680;
    private static final int POSTER_WIDTH = 104;
    private static final int POSTER_HEIGHT = 156;
    private static final int POSTER_RADIUS = 10;
    private static final int RATING_BADGE_HEIGHT = 18;
    private static final int CAPTION_WIDTH = 78;

    private JPanel mainPanel;
    private JScrollPane pageScroll;
    private JPanel scrollContentPanel;
    private JPanel headerPanel;
    private JLabel screenTitleLbl;
    private JLabel screenSubtitleLbl;
    private JPanel summaryCardPanel;
    private JPanel movieSectionPanel;
    private JPanel posterHolderPanel;
    private JPanel movieDetailsPanel;
    private JPanel titleBlockPanel;
    private JTextArea movieTitleArea;
    private JPanel metaRowPanel;
    private JPanel infoRowsPanel;
    private JPanel perforationPanel;
    private JPanel pricingSectionPanel;
    private JPanel feeRowsPanel;
    private JSeparator totalDivider;
    private JPanel totalRowPanel;
    private JLabel totalCaptionLbl;
    private JLabel totalValueLbl;
    private JPanel actionsBarPanel;
    private JButton backBtn;
    private JButton proceedBtn;

    private final CustomerContext context;
    private final SeatService seatService;
    private CustomerUiHelper.ViewportContentPanel viewportContentPanel;
    private int lastLeftMargin = -1;
    private int lastRightMargin = -1;

    public BookingSummary(CustomerContext context) {
        this(context, new SeatService());
    }

    public BookingSummary(CustomerContext context, SeatService seatService) {
        this.context = context;
        this.seatService = seatService == null ? new SeatService() : seatService;
        buildUi();
        populateSummary();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void buildUi() {
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));

        scrollContentPanel.setBackground(Theme.BACKGROUND);
        headerPanel.setOpaque(false);

        screenTitleLbl.setText("Booking Summary");
        screenTitleLbl.setFont(Theme.TITLE);
        screenTitleLbl.setForeground(Theme.TEXT);

        screenSubtitleLbl.setText("Review your tickets before proceeding to payment.");
        screenSubtitleLbl.setFont(Theme.BODY);
        screenSubtitleLbl.setForeground(Theme.MUTED);

        CustomerUiHelper.stylePaddedCard(summaryCardPanel, 18, 20);

        movieSectionPanel.setOpaque(false);
        posterHolderPanel.setOpaque(false);
        movieDetailsPanel.setOpaque(false);
        titleBlockPanel.setOpaque(false);
        metaRowPanel.setOpaque(false);

        CustomerUiHelper.styleReadOnlyTextArea(
                movieTitleArea, Theme.HEADING.deriveFont(Font.BOLD, 18f), Theme.TEXT, 8
        );

        infoRowsPanel.setOpaque(false);
        infoRowsPanel.setLayout(new BoxLayout(infoRowsPanel, BoxLayout.Y_AXIS));

        perforationPanel.setPreferredSize(new Dimension(-1, 28));
        PaymentThemeHelper.stylePerforationDivider(perforationPanel);

        pricingSectionPanel.setOpaque(false);
        feeRowsPanel.setOpaque(false);
        feeRowsPanel.setLayout(new BoxLayout(feeRowsPanel, BoxLayout.Y_AXIS));

        totalDivider.setForeground(PaymentThemeHelper.borderColor());

        totalRowPanel.setOpaque(false);
        totalCaptionLbl.setText("Total");
        totalCaptionLbl.setFont(Theme.HEADING);
        totalCaptionLbl.setForeground(Theme.TEXT);

        totalValueLbl.setFont(Theme.TITLE);
        totalValueLbl.setForeground(Theme.TEXT);
        totalValueLbl.setHorizontalAlignment(SwingConstants.RIGHT);
        totalValueLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));

        actionsBarPanel.setBackground(Theme.BACKGROUND);
        PaymentThemeHelper.styleSecondaryButton(backBtn);
        backBtn.setText("← Back");
        backBtn.setPreferredSize(new Dimension(-1, 40));

        proceedBtn.setText("Proceed to Payment →");
        proceedBtn.setPreferredSize(new Dimension(-1, 40));

        viewportContentPanel = new CustomerUiHelper.ViewportContentPanel();
        viewportContentPanel.setBackground(Theme.BACKGROUND);
        viewportContentPanel.add(scrollContentPanel, BorderLayout.NORTH);

        pageScroll.setViewportView(viewportContentPanel);
        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        pageScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pageScroll.getViewport().setBackground(Theme.BACKGROUND);
        pageScroll.getVerticalScrollBar().setUnitIncrement(18);
        pageScroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateHorizontalMargins();
            }
        });

        applyMargins(MIN_SIDE_MARGIN, MIN_SIDE_MARGIN);
    }

    private void populateSummary() {
        CustomerContext.MovieItem movie = context != null ? context.getSelectedMovie() : null;
        CustomerContext.ScreeningItem screening =
                context != null ? context.getSelectedScreening() : null;
        List<String> seats = context != null && context.getSelectedSeats() != null
                ? context.getSelectedSeats()
                : List.of();

        String title = movie != null ? movie.title() : "No movie selected";
        String posterPath = movie != null ? movie.posterPath() : "";
        String rating = movie != null ? movie.rating() : "NR";
        String meta = movie != null ? movie.meta() : "";

        posterHolderPanel.removeAll();
        CustomerUiHelper.PosterView posterBox = CustomerUiHelper.createPosterView(
                posterPath,
                title,
                CustomerUiHelper.selectFallbackColor(title),
                POSTER_WIDTH,
                POSTER_HEIGHT,
                POSTER_RADIUS
        );
        posterHolderPanel.add(posterBox, BorderLayout.NORTH);

        movieTitleArea.setText(title);

        metaRowPanel.removeAll();
        metaRowPanel.setLayout(new BoxLayout(metaRowPanel, BoxLayout.X_AXIS));
        if (movie != null) {
            metaRowPanel.add(CustomerUiHelper.createRatingBadge(
                    rating, RATING_BADGE_HEIGHT, 10.5f, 2, 6
            ));
            if (meta != null && !meta.isBlank()) {
                JLabel metaLbl = new JLabel(meta);
                metaLbl.setFont(Theme.BODY);
                metaLbl.setForeground(Theme.MUTED);
                metaLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
                metaRowPanel.add(Box.createHorizontalStrut(8));
                metaRowPanel.add(metaLbl);
            }
        }
        metaRowPanel.add(Box.createHorizontalGlue());

        populateInfoRows(screening, seats);
        populatePricingRows(screening, seats);

        String screeningSummary = formatScreeningSummary(screening);
        boolean canProceed = movie != null && screening != null && !seats.isEmpty();
        PaymentThemeHelper.stylePrimaryButtonState(proceedBtn, canProceed);

        backBtn.addActionListener(e -> CustomerUiHelper.navigateTo(
                mainPanel,
                new SeatSelection(context).getMainPanel(),
                "Movie Ticket Booking System - Seat Selection",
                720,
                580
        ));
        proceedBtn.addActionListener(e ->
                openPaymentScreen(movie, screening, seats, screeningSummary)
        );
    }

    private void populateInfoRows(
            CustomerContext.ScreeningItem screening,
            List<String> seats
    ) {
        infoRowsPanel.removeAll();

        String showtimeText = screening != null && screening.displayDateTime() != null
                ? screening.displayDateTime()
                : "No screening selected";
        String hallText = screening != null && screening.cinemaHall() != null
                ? screening.cinemaHall()
                : "TBA";

        infoRowsPanel.add(createTextInfoRow("SHOWTIME", showtimeText));
        infoRowsPanel.add(Box.createVerticalStrut(8));
        infoRowsPanel.add(createTextInfoRow("HALL", hallText));
        infoRowsPanel.add(Box.createVerticalStrut(8));
        infoRowsPanel.add(createSeatsInfoRow(seats));
    }

    private JPanel createTextInfoRow(String caption, String value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel captionLbl = createCaptionLabel(caption);
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(Theme.BODY.deriveFont(Font.BOLD));
        valueLbl.setForeground(Theme.TEXT);

        row.add(captionLbl, BorderLayout.WEST);
        row.add(valueLbl, BorderLayout.CENTER);
        return row;
    }

    private JPanel createSeatsInfoRow(List<String> seats) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        String caption = seats.isEmpty() ? "SEATS" : "SEATS (" + seats.size() + ")";
        JLabel captionLbl = createCaptionLabel(caption);
        captionLbl.setVerticalAlignment(SwingConstants.TOP);
        captionLbl.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0));

        JPanel pillsPanel = new JPanel(new CustomerUiHelper.FlushWrapLayout(6, 6, 340));
        pillsPanel.setOpaque(false);
        if (seats.isEmpty()) {
            JLabel noneLbl = new JLabel("None selected");
            noneLbl.setFont(Theme.BODY);
            noneLbl.setForeground(Theme.MUTED);
            pillsPanel.add(noneLbl);
        } else {
            for (String seat : seats) {
                pillsPanel.add(createSeatPill(seat));
            }
        }

        row.add(captionLbl, BorderLayout.WEST);
        row.add(pillsPanel, BorderLayout.CENTER);
        return row;
    }

    private JLabel createCaptionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.SMALL.deriveFont(Font.BOLD, 10.5f));
        lbl.setForeground(Theme.MUTED);
        lbl.setPreferredSize(new Dimension(CAPTION_WIDTH, 18));
        return lbl;
    }

    private JLabel createSeatPill(String seatLabel) {
        JLabel pill = new JLabel(seatLabel);
        pill.setOpaque(true);
        pill.setFont(Theme.SMALL.deriveFont(Font.BOLD, 11.5f));
        pill.setForeground(Theme.PRIMARY);
        pill.setBackground(PaymentThemeHelper.tint(Theme.PRIMARY, 0.90));
        String borderHex = PaymentThemeHelper.toHex(
                PaymentThemeHelper.tint(Theme.PRIMARY, 0.58)
        );
        pill.putClientProperty(
                "FlatLaf.style",
                "arc: 8; border: 1,1,1,1," + borderHex + ",1,8"
        );
        Border outer = pill.getBorder();
        Border inner = BorderFactory.createEmptyBorder(2, 8, 2, 8);
        pill.setBorder(outer != null ? BorderFactory.createCompoundBorder(outer, inner) : inner);
        return pill;
    }

    private void populatePricingRows(
            CustomerContext.ScreeningItem screening,
            List<String> seats
    ) {
        feeRowsPanel.removeAll();

        int count = seats.size();
        double unitPrice = screening != null ? screening.price() : 0.0;
        double subtotal = count * unitPrice;
        double feePerTicket = CheckoutRequest.BOOKING_FEE_PER_TICKET;
        double bookingFee = count * feePerTicket;
        double total = subtotal + bookingFee;

        String ticketLabel = count + "× Regular Ticket ("
                + PaymentThemeHelper.formatPeso(unitPrice) + ")";
        String feeLabel = "Booking Fee ("
                + PaymentThemeHelper.formatPeso(feePerTicket) + " × " + count + ")";

        feeRowsPanel.add(createPriceRow(ticketLabel, PaymentThemeHelper.formatPeso(subtotal)));
        feeRowsPanel.add(Box.createVerticalStrut(6));
        feeRowsPanel.add(createPriceRow(feeLabel, PaymentThemeHelper.formatPeso(bookingFee)));

        totalValueLbl.setText(PaymentThemeHelper.formatPeso(total));
    }

    private JPanel createPriceRow(String caption, String amount) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel captionLbl = new JLabel(caption);
        captionLbl.setFont(Theme.BODY);
        captionLbl.setForeground(Theme.MUTED);

        JLabel amountLbl = new JLabel(amount);
        amountLbl.setFont(Theme.BODY.deriveFont(Font.BOLD));
        amountLbl.setForeground(Theme.TEXT);
        amountLbl.setHorizontalAlignment(SwingConstants.RIGHT);
        Dimension pref = amountLbl.getPreferredSize();
        amountLbl.setPreferredSize(new Dimension(pref.width + 12, pref.height));

        row.add(captionLbl, BorderLayout.CENTER);
        row.add(amountLbl, BorderLayout.EAST);
        return row;
    }

    private void updateHorizontalMargins() {
        int viewportWidth = pageScroll.getViewport().getWidth();
        int totalWidth = mainPanel.getWidth();
        if (viewportWidth <= 0) {
            return;
        }
        if (totalWidth <= 0) {
            totalWidth = viewportWidth;
        }

        int contentWidth = Math.min(totalWidth - MIN_SIDE_MARGIN * 2, MAX_CONTENT_WIDTH);
        contentWidth = Math.max(320, contentWidth);
        int sideMargin = Math.max(MIN_SIDE_MARGIN, (totalWidth - contentWidth) / 2);

        JScrollBar vBar = pageScroll.getVerticalScrollBar();
        int scrollbarWidth = (vBar != null && vBar.isVisible()) ? vBar.getWidth() : 0;
        int leftMargin = sideMargin;
        int rightMargin = Math.max(4, sideMargin - scrollbarWidth);

        if (leftMargin != lastLeftMargin || rightMargin != lastRightMargin) {
            applyMargins(leftMargin, rightMargin);
        }
    }

    private void applyMargins(int leftMargin, int rightMargin) {
        lastLeftMargin = leftMargin;
        lastRightMargin = rightMargin;
        viewportContentPanel.setBorder(BorderFactory.createEmptyBorder(
                18, leftMargin, 14, rightMargin
        ));
        actionsBarPanel.setBorder(BorderFactory.createEmptyBorder(
                10, leftMargin, 18, leftMargin
        ));
        viewportContentPanel.revalidate();
        viewportContentPanel.repaint();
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

        Runnable onBackToSummary = () -> CustomerUiHelper.showFixedScreen(
                frame,
                new BookingSummary(context, seatService).getMainPanel(),
                "Movie Ticket Booking System - Booking Summary",
                WINDOW_WIDTH,
                WINDOW_HEIGHT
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

        CustomerUiHelper.showPackedScreen(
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

        Runnable onBackToDashboard = () -> CustomerUiHelper.showFixedScreen(
                frame,
                new CustomerDashboard(context).getMainPanel(),
                "Movie Ticket Booking System - Customer Dashboard",
                900,
                600
        );

        TicketScreen ticketScreen =
                new TicketScreen(result, onBackToDashboard, true, true);
        CustomerUiHelper.showPackedScreen(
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
                || !Objects.equals(customer.getUserId(), context.getCustomerId())) {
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
        if (screening == null || !Objects.equals(screening.getMovieId(), movie.getMovieId())) {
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

    private static String formatScreeningSummary(CustomerContext.ScreeningItem screening) {
        if (screening == null) {
            return "No screening selected";
        }
        return screening.displayDateTime() + " | " + screening.cinemaHall();
    }
}
