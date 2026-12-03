package ui.customer;

import com.formdev.flatlaf.FlatClientProperties;
import model.Movie;
import model.Screening;
import service.RefundRequestService;
import service.payment.PaymentFileStore;
import ui.payment.PaymentThemeHelper;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class MyBookings {
    private static final int MIN_SIDE_MARGIN = 20;
    private static final int MAX_CONTENT_WIDTH = 780;
    private static final int POSTER_WIDTH = 76;
    private static final int POSTER_HEIGHT = 114;
    private static final int POSTER_RADIUS = 8;
    private static final int RATING_BADGE_HEIGHT = 18;
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private JPanel mainPanel;
    private JScrollPane scrollPane;
    private JPanel listPanel;

    private final CustomerContext context;
    private final Runnable onBookingsChanged;
    private final RefundRequestService refundRequestService = new RefundRequestService();
    private final PaymentFileStore paymentFileStore = new PaymentFileStore();

    private CustomerUiHelper.ViewportContentPanel viewportContentPanel;
    private int lastLeftMargin = -1;
    private int lastRightMargin = -1;

    public MyBookings(CustomerContext context) {
        this(context, null);
    }

    public MyBookings(CustomerContext context, Runnable onBookingsChanged) {
        this.context = context;
        this.onBookingsChanged = onBookingsChanged;
        buildUi();
        renderBookings();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    public int getTicketCount() {
        if (context == null || context.getBookings() == null) {
            return 0;
        }
        int totalTickets = 0;
        for (CustomerContext.BookingItem booking : context.getBookings()) {
            if (booking != null
                    && booking.seats() != null
                    && "Confirmed".equalsIgnoreCase(booking.status())) {
                totalTickets += booking.seats().size();
            }
        }
        return totalTickets;
    }

    private void buildUi() {
        mainPanel.setBackground(Theme.BACKGROUND);

        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Theme.BACKGROUND);

        viewportContentPanel = new CustomerUiHelper.ViewportContentPanel();
        viewportContentPanel.setBackground(Theme.BACKGROUND);
        viewportContentPanel.add(listPanel, BorderLayout.NORTH);

        scrollPane.setViewportView(viewportContentPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(Theme.BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateHorizontalMargins();
            }
        });

        applyMargins(MIN_SIDE_MARGIN, MIN_SIDE_MARGIN);
    }

    private void updateHorizontalMargins() {
        int viewportWidth = scrollPane.getViewport().getWidth();
        if (viewportWidth <= 0) {
            return;
        }
        int totalWidth = mainPanel.getWidth() > 0 ? mainPanel.getWidth() : viewportWidth;
        int contentWidth = Math.max(
                320,
                Math.min(totalWidth - MIN_SIDE_MARGIN * 2, MAX_CONTENT_WIDTH)
        );
        int sideMargin = Math.max(MIN_SIDE_MARGIN, (totalWidth - contentWidth) / 2);

        JScrollBar vBar = scrollPane.getVerticalScrollBar();
        int barWidth = (vBar != null && vBar.isVisible()) ? vBar.getWidth() : 0;
        int rightMargin = Math.max(4, sideMargin - barWidth);

        if (sideMargin != lastLeftMargin || rightMargin != lastRightMargin) {
            applyMargins(sideMargin, rightMargin);
        }
    }

    private void applyMargins(int leftMargin, int rightMargin) {
        lastLeftMargin = leftMargin;
        lastRightMargin = rightMargin;
        viewportContentPanel.setBorder(BorderFactory.createEmptyBorder(
                16, leftMargin, 24, rightMargin
        ));
        viewportContentPanel.revalidate();
        viewportContentPanel.repaint();
    }

    private void renderBookings() {
        viewportContentPanel.removeAll();
        listPanel.removeAll();

        List<CustomerContext.BookingItem> items =
                context == null || context.getBookings() == null
                        ? List.of()
                        : context.getBookings();

        if (items.isEmpty()) {
            viewportContentPanel.add(createEmptyStatePanel(), BorderLayout.CENTER);
        } else {
            for (int i = 0; i < items.size(); i++) {
                if (i > 0) {
                    listPanel.add(Box.createVerticalStrut(12));
                }
                listPanel.add(createBookingCard(items.get(i)));
            }
            viewportContentPanel.add(listPanel, BorderLayout.NORTH);
        }

        viewportContentPanel.revalidate();
        viewportContentPanel.repaint();
    }

    private JPanel createEmptyStatePanel() {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);

        JLabel iconLbl = new JLabel(createTicketIcon(Theme.MUTED));
        iconLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLbl = new JLabel("You currently have no bookings.");
        titleLbl.setFont(Theme.HEADING);
        titleLbl.setForeground(Theme.TEXT);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel ctaLbl = new JLabel("Go to Browse Movies to book a ticket.");
        ctaLbl.setFont(Theme.BODY);
        ctaLbl.setForeground(Theme.MUTED);
        ctaLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(iconLbl);
        box.add(Box.createVerticalStrut(12));
        box.add(titleLbl);
        box.add(Box.createVerticalStrut(4));
        box.add(ctaLbl);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.add(box);
        return wrapper;
    }

    private JPanel createBookingCard(CustomerContext.BookingItem booking) {
        JPanel card = new JPanel(new BorderLayout(18, 0));
        CustomerUiHelper.stylePaddedCard(card, 16, 18);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        Movie movie = resolveMovie(booking);
        String title = booking.movieTitle() == null ? "Movie unavailable" : booking.movieTitle();
        String posterPath = movie != null ? movie.getPoster() : "";
        String rating = movie != null ? movie.getMtrcbRating() : "";

        JPanel posterWrap = new JPanel(new BorderLayout());
        posterWrap.setOpaque(false);
        CustomerUiHelper.PosterView posterView = CustomerUiHelper.createPosterView(
                posterPath,
                title,
                CustomerUiHelper.selectFallbackColor(title),
                POSTER_WIDTH,
                POSTER_HEIGHT,
                POSTER_RADIUS
        );
        posterWrap.add(posterView, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(buildCardTopRow(booking, title, rating), BorderLayout.NORTH);
        content.add(buildCardBottomRow(booking), BorderLayout.SOUTH);

        card.add(posterWrap, BorderLayout.WEST);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildCardTopRow(
            CustomerContext.BookingItem booking,
            String title,
            String rating
    ) {
        JPanel topRow = new JPanel(new BorderLayout(16, 0));
        topRow.setOpaque(false);

        JPanel detailsCol = new JPanel();
        detailsCol.setLayout(new BoxLayout(detailsCol, BoxLayout.Y_AXIS));
        detailsCol.setOpaque(false);

        JPanel titleRow = new JPanel();
        titleRow.setLayout(new BoxLayout(titleRow, BoxLayout.X_AXIS));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.HEADING);
        titleLbl.setForeground(Theme.TEXT);
        titleLbl.setAlignmentY(Component.CENTER_ALIGNMENT);
        titleRow.add(titleLbl);

        if (rating != null && !rating.isBlank()) {
            titleRow.add(Box.createHorizontalStrut(8));
            JLabel badge = CustomerUiHelper.createRatingBadge(
                    rating, RATING_BADGE_HEIGHT, 10f, 2, 6
            );
            badge.setAlignmentY(Component.CENTER_ALIGNMENT);
            titleRow.add(badge);
        }
        titleRow.add(Box.createHorizontalGlue());

        JLabel scheduleLbl = new JLabel(resolveScheduleText(booking));
        scheduleLbl.setFont(Theme.BODY);
        scheduleLbl.setForeground(Theme.TEXT);
        scheduleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel metaRow = new JPanel();
        metaRow.setLayout(new BoxLayout(metaRow, BoxLayout.X_AXIS));
        metaRow.setOpaque(false);
        metaRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        String seatsText = (booking.seats() == null || booking.seats().isEmpty())
                ? "N/A"
                : String.join(", ", booking.seats());
        JLabel seatsLbl = new JLabel("Seats: " + seatsText);
        seatsLbl.setFont(Theme.SMALL.deriveFont(Font.BOLD, 12f));
        seatsLbl.setForeground(Theme.TEXT);

        JLabel dotLbl = new JLabel("·");
        dotLbl.setFont(Theme.SMALL);
        dotLbl.setForeground(Theme.MUTED);

        JLabel bookingIdLbl = new JLabel(booking.bookingId());
        bookingIdLbl.setFont(Theme.SMALL);
        bookingIdLbl.setForeground(Theme.MUTED);

        metaRow.add(seatsLbl);
        metaRow.add(Box.createHorizontalStrut(6));
        metaRow.add(dotLbl);
        metaRow.add(Box.createHorizontalStrut(6));
        metaRow.add(bookingIdLbl);
        metaRow.add(Box.createHorizontalGlue());

        detailsCol.add(titleRow);
        detailsCol.add(Box.createVerticalStrut(6));
        detailsCol.add(scheduleLbl);
        detailsCol.add(Box.createVerticalStrut(4));
        detailsCol.add(metaRow);

        JPanel statusCol = new JPanel();
        statusCol.setLayout(new BoxLayout(statusCol, BoxLayout.Y_AXIS));
        statusCol.setOpaque(false);

        JLabel statusPill = createStatusPill(booking.status());
        statusPill.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel priceLbl = new JLabel(PaymentThemeHelper.formatPeso(booking.totalAmount()));
        priceLbl.setFont(Theme.HEADING);
        priceLbl.setForeground(Theme.TEXT);
        priceLbl.setAlignmentX(Component.RIGHT_ALIGNMENT);

        statusCol.add(statusPill);
        statusCol.add(Box.createVerticalStrut(6));
        statusCol.add(priceLbl);

        JPanel statusWrap = new JPanel(new BorderLayout());
        statusWrap.setOpaque(false);
        statusWrap.add(statusCol, BorderLayout.NORTH);

        topRow.add(detailsCol, BorderLayout.CENTER);
        topRow.add(statusWrap, BorderLayout.EAST);
        return topRow;
    }

    private JPanel buildCardBottomRow(CustomerContext.BookingItem booking) {
        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.setOpaque(false);

        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.setOpaque(false);

        String status = booking.status();
        if ("Confirmed".equalsIgnoreCase(status)) {
            JButton cancelBtn = new JButton("Cancel Booking");
            styleDangerOutlineButton(cancelBtn);
            cancelBtn.addActionListener(e -> cancelBooking(booking));

            JButton viewBtn = new JButton("View Ticket");
            PaymentThemeHelper.stylePrimaryButton(viewBtn);
            viewBtn.setMargin(new Insets(6, 16, 6, 16));
            viewBtn.addActionListener(e -> showTicketDetails(booking));

            actions.add(cancelBtn);
            actions.add(Box.createHorizontalStrut(8));
            actions.add(viewBtn);
        } else if ("Pending Refund".equalsIgnoreCase(status)) {
            actions.add(createMutedNote("Refund request pending"));
        } else if ("Refunded".equalsIgnoreCase(status)) {
            actions.add(createMutedNote("Refund completed"));
        }

        bottomRow.add(actions, BorderLayout.EAST);
        return bottomRow;
    }

    private JLabel createStatusPill(String status) {
        Color accent;
        Color fill;
        Color border;
        Color text;
        String label = status == null ? "Unknown" : status;

        if ("Confirmed".equalsIgnoreCase(status)) {
            accent = Theme.SUCCESS;
            fill = PaymentThemeHelper.tint(accent, 0.88);
            border = PaymentThemeHelper.tint(accent, 0.55);
            text = PaymentThemeHelper.darken(accent, 0.78);
            label = "Confirmed";
        } else if ("Pending Refund".equalsIgnoreCase(status)) {
            accent = Theme.WARNING;
            fill = PaymentThemeHelper.tint(accent, 0.88);
            border = PaymentThemeHelper.tint(accent, 0.55);
            text = PaymentThemeHelper.darken(accent, 0.72);
            label = "Pending Refund";
        } else {
            fill = Theme.BACKGROUND;
            border = PaymentThemeHelper.borderColor();
            text = Theme.MUTED;
            if ("Refunded".equalsIgnoreCase(status)) {
                label = "Refunded";
            }
        }

        JLabel pill = new JLabel(label);
        pill.setOpaque(true);
        pill.setBackground(fill);
        pill.setForeground(text);
        pill.setFont(Theme.SMALL.deriveFont(Font.BOLD));
        pill.putClientProperty(
                FlatClientProperties.STYLE,
                "arc: 999; border: 3,10,3,10," + PaymentThemeHelper.toHex(border) + ",1,999"
        );
        return pill;
    }

    private void styleDangerOutlineButton(JButton btn) {
        Theme.styleSecondaryButton(btn);
        btn.setFont(Theme.BODY.deriveFont(Font.BOLD));
        btn.setForeground(Theme.DANGER);
        btn.setBorderPainted(true);
        btn.setMargin(new Insets(6, 14, 6, 14));
        String borderHex = PaymentThemeHelper.toHex(PaymentThemeHelper.tint(Theme.DANGER, 0.35));
        String hoverHex = PaymentThemeHelper.toHex(PaymentThemeHelper.tint(Theme.DANGER, 0.92));
        btn.putClientProperty(
                FlatClientProperties.STYLE,
                "arc: 10; borderColor: " + borderHex + "; hoverBackground: " + hoverHex
        );
    }

    private JLabel createMutedNote(String text) {
        JLabel note = new JLabel(text);
        note.setFont(Theme.SMALL);
        note.setForeground(Theme.MUTED);
        return note;
    }

    private Movie resolveMovie(CustomerContext.BookingItem booking) {
        if (context == null
                || booking == null
                || context.getScreeningService() == null
                || context.getMovieService() == null) {
            return null;
        }
        Screening screening = context.getScreeningService().getScreeningById(booking.screeningId());
        if (screening == null || screening.getMovieId() == null) {
            return null;
        }
        return context.getMovieService().getMovieById(screening.getMovieId());
    }

    private String resolveScheduleText(CustomerContext.BookingItem booking) {
        if (context != null && context.getScreeningService() != null && booking != null) {
            Screening screening =
                    context.getScreeningService().getScreeningById(booking.screeningId());
            if (screening != null && screening.getShowDateTime() != null) {
                String date = screening.getShowDateTime().format(DATE_FORMAT);
                String time = screening.getShowDateTime().format(TIME_FORMAT);
                String hall = screening.getCinemaHall();
                String schedule = date + "  ·  " + time;
                return (hall == null || hall.isBlank())
                        ? schedule
                        : schedule + "  ·  " + hall.trim();
            }
        }
        if (booking == null || booking.screeningSummary() == null) {
            return "Screening unavailable";
        }
        return booking.screeningSummary()
                .replace(" • ", "  ·  ")
                .replace(" | ", "  ·  ");
    }

    private void cancelBooking(CustomerContext.BookingItem booking) {
        int choice = JOptionPane.showConfirmDialog(
                mainPanel,
                "Cancel booking " + booking.bookingId()
                        + "? This will submit a refund request.",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );
        if (choice != JOptionPane.YES_OPTION || context == null) {
            return;
        }

        try {
            refundRequestService.requestRefund(
                    booking.bookingId(),
                    context.getCustomerId(),
                    booking.totalAmount(),
                    "Customer requested booking cancellation"
            );

            List<CustomerContext.BookingItem> bookings = context.getBookings();
            for (int i = 0; i < bookings.size(); i++) {
                CustomerContext.BookingItem current = bookings.get(i);
                if (current != null && Objects.equals(current.bookingId(), booking.bookingId())) {
                    bookings.set(i, new CustomerContext.BookingItem(
                            booking.bookingId(),
                            booking.screeningId(),
                            booking.movieTitle(),
                            booking.screeningSummary(),
                            booking.seats(),
                            booking.totalAmount(),
                            "Pending Refund"
                    ));
                    break;
                }
            }

            renderBookings();
            if (onBookingsChanged != null) {
                onBookingsChanged.run();
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    ex.getMessage(),
                    "Refund Request Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showTicketDetails(CustomerContext.BookingItem booking) {
        if (booking == null) {
            return;
        }

        PaymentFileStore.StoredTicket ticket =
                paymentFileStore.findTicketByBookingId(booking.bookingId());
        if (ticket == null) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "No saved ticket record was found for booking " + booking.bookingId() + ".",
                    "Ticket Unavailable",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String ticketId = ticket.ticketId();
        if (ticketId == null || ticketId.isBlank()) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "The saved ticket record has no ticket ID.",
                    "Ticket Unavailable",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String safeId = ticketId.replaceAll("[^a-zA-Z0-9_-]", "_");
        Path imagePath = Path.of("data", "saved_tickets", safeId + ".png");
        if (Files.isRegularFile(imagePath)) {
            JLabel imageLabel = new JLabel(new ImageIcon(imagePath.toString()));
            JScrollPane imageScroll = new JScrollPane(imageLabel);
            imageScroll.setBorder(BorderFactory.createEmptyBorder());
            imageScroll.getViewport().setBackground(Theme.BACKGROUND);
            imageScroll.getVerticalScrollBar().setUnitIncrement(16);
            imageScroll.setPreferredSize(new Dimension(610, 560));

            JOptionPane.showMessageDialog(
                    mainPanel,
                    imageScroll,
                    "Ticket " + ticketId,
                    JOptionPane.PLAIN_MESSAGE
            );
            return;
        }

        String seats = booking.seats() == null || booking.seats().isEmpty()
                ? "N/A"
                : String.join(", ", booking.seats());
        String details = "Ticket ID: " + ticketId
                + "\nBooking ID: " + ticket.bookingId()
                + "\nMovie: " + booking.movieTitle()
                + "\n" + resolveScheduleText(booking)
                + "\nSeats: " + seats
                + "\nHall: " + ticket.cinemaHall()
                + "\nIssued: " + ticket.issuedAt()
                + "\nQR value: " + ticket.qrCode()
                + "\nTotal: " + PaymentThemeHelper.formatPeso(booking.totalAmount())
                + "\n\nTicket image is unavailable; showing the saved ticket record.";

        JOptionPane.showMessageDialog(
                mainPanel,
                details,
                "Ticket " + ticketId,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private Icon createTicketIcon(Color color) {
        int size = 44;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(PaymentThemeHelper.tint(Theme.PRIMARY, 0.90));
        g2.fill(new RoundRectangle2D.Double(2, 2, size - 4, size - 4, 14, 14));

        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new RoundRectangle2D.Double(10, 14, 24, 16, 4, 4));
        g2.drawLine(17, 15, 17, 29);

        g2.dispose();
        return new ImageIcon(img);
    }
}
