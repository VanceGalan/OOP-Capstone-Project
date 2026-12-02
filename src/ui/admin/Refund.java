package ui.admin;

import model.Movie;
import model.RefundRequest;
import model.Screening;
import model.User;
import service.AuthService;
import service.RefundRequestService;
import service.ScreeningService;
import service.MovieService;
import service.payment.PaymentFileStore;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Locale;

public class Refund {
    private JPanel mainPanel;
    private JLabel emptyLabel;
    private JScrollPane cardsScrollPane;
    private JPanel cardsPanel;

    private final RefundRequestService refundService;
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final Runnable onBack;
    private final Runnable onRequestsChanged;
    private final PaymentFileStore paymentFileStore = new PaymentFileStore();

    public Refund(
            RefundRequestService refundService,
            MovieService movieService,
            ScreeningService screeningService,
            Runnable onBack,
            Runnable onRequestsChanged
    ) {
        this.refundService = refundService;
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.onBack = onBack;
        this.onRequestsChanged = onRequestsChanged;

        buildUi();
        renderRequests();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void buildUi() {
        mainPanel.removeAll();
        mainPanel.setLayout(new BorderLayout(0, 14));
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        mainPanel.setPreferredSize(new Dimension(900, 600));

        JButton backButton = new JButton("← Dashboard");
        Theme.styleSecondaryButton(backButton);
        backButton.addActionListener(e -> {
            if (onBack != null) {
                onBack.run();
            }
        });

        JLabel title = new JLabel("Refund Requests");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.add(backButton, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);

        JLabel calloutText = new JLabel(
                "Review refund requests submitted by customers."
        );
        calloutText.setFont(Theme.BODY);
        calloutText.setForeground(Theme.WARNING.darker());

        JPanel callout = new JPanel(new BorderLayout());
        callout.setBackground(tintTowardWhite(Theme.WARNING));
        callout.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNING),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        callout.add(calloutText, BorderLayout.CENTER);

        emptyLabel.setFont(Theme.BODY);
        emptyLabel.setForeground(Theme.MUTED);

        cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));
        cardsPanel.setBackground(Theme.BACKGROUND);

        cardsScrollPane.setViewportView(cardsPanel);
        cardsScrollPane.setBorder(BorderFactory.createEmptyBorder());
        cardsScrollPane.getViewport().setBackground(Theme.BACKGROUND);
        cardsScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(callout, BorderLayout.NORTH);

        JPanel listArea = new JPanel(new BorderLayout(0, 10));
        listArea.setOpaque(false);
        listArea.add(emptyLabel, BorderLayout.NORTH);
        listArea.add(cardsScrollPane, BorderLayout.CENTER);
        content.add(listArea, BorderLayout.CENTER);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(content, BorderLayout.CENTER);
    }

    private void renderRequests() {
        cardsPanel.removeAll();

        List<RefundRequest> requests = refundService.getPendingRequests();
        emptyLabel.setText(requests.isEmpty()
                ? "No pending refund requests."
                : requests.size() + (requests.size() == 1
                ? " request awaiting review"
                : " requests awaiting review"));

        for (RefundRequest request : requests) {
            cardsPanel.add(createRequestCard(request));
            cardsPanel.add(Box.createVerticalStrut(14));
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createRequestCard(RefundRequest request) {
        JPanel card = new JPanel(new BorderLayout(16, 0));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BACKGROUND.darker()),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        card.setPreferredSize(new Dimension(840, 120));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        String name = findCustomerName(request.getCustomerId());
        JLabel avatar = new JLabel(initials(name), SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(Theme.PRIMARY);
        avatar.setForeground(Color.WHITE);
        avatar.setFont(Theme.HEADING);
        avatar.setPreferredSize(new Dimension(72, 72));

        JLabel customerName = new JLabel(name);
        customerName.setFont(Theme.HEADING);
        customerName.setForeground(Theme.TEXT);

        JLabel bookingDetails = new JLabel(
                "<html>" + escapeHtml(findBookingDescription(request)) + "</html>"
        );
        bookingDetails.setFont(Theme.BODY);
        bookingDetails.setForeground(Theme.MUTED);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.add(customerName);
        details.add(Box.createVerticalStrut(6));
        details.add(bookingDetails);

        JLabel amount = new JLabel(
                String.format(Locale.US, "₱%.2f", request.getAmount())
        );
        amount.setFont(Theme.HEADING);
        amount.setForeground(Theme.TEXT);
        amount.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel requested = new JLabel("Requested", SwingConstants.CENTER);
        requested.setFont(Theme.BODY.deriveFont(Font.BOLD));
        requested.setForeground(Theme.WARNING.darker());
        requested.setOpaque(true);
        requested.setBackground(tintTowardWhite(Theme.WARNING));
        requested.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        JPanel requestStatus = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        requestStatus.setOpaque(false);
        requestStatus.add(requested);

        JPanel amountAndStatus = new JPanel();
        amountAndStatus.setOpaque(false);
        amountAndStatus.setLayout(new BoxLayout(amountAndStatus, BoxLayout.Y_AXIS));
        amountAndStatus.add(amount);
        amountAndStatus.add(Box.createVerticalStrut(8));
        amountAndStatus.add(requestStatus);

        JButton processButton = new JButton("Process Refund");
        Theme.stylePrimaryButton(processButton);
        processButton.addActionListener(e -> processRequest(request));

        JPanel actions = new JPanel(new BorderLayout(14, 0));
        actions.setOpaque(false);
        actions.add(amountAndStatus, BorderLayout.CENTER);
        actions.add(processButton, BorderLayout.EAST);

        card.add(avatar, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private void processRequest(RefundRequest request) {
        int choice = JOptionPane.showConfirmDialog(
                mainPanel,
                "Process a refund of "
                        + String.format(Locale.US, "₱%.2f", request.getAmount())
                        + " for booking " + request.getBookingId() + "?",
                "Confirm Refund",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            refundService.approveRequest(request.getRequestId());
            renderRequests();

            if (onRequestsChanged != null) {
                onRequestsChanged.run();
            }

            JOptionPane.showMessageDialog(
                    mainPanel,
                    "The refund was processed.",
                    "Refund Processed",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    ex.getMessage(),
                    "Refund Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String findCustomerName(String customerId) {
        for (User user : AuthService.loadUsers()) {
            if (customerId.equals(user.getUserId())) {
                return user.getFullName();
            }
        }
        return "Customer " + customerId;
    }

    private String findBookingDescription(RefundRequest request) {
        for (PaymentFileStore.StoredBooking booking
                : paymentFileStore.loadBookingsForCustomer(request.getCustomerId())) {
            if (!request.getBookingId().equals(booking.bookingId())) {
                continue;
            }

            Screening screening =
                    screeningService.getScreeningById(booking.screeningId());

            if (screening == null) {
                return booking.bookingId() + " · Screening details unavailable";
            }

            Movie movie = movieService.getMovieById(screening.getMovieId());
            String movieTitle = movie == null
                    ? "Movie details unavailable"
                    : movie.getTitle();

            return booking.bookingId()
                    + " · " + movieTitle
                    + " · " + screening.getFormattedDateTime();
        }

        return request.getBookingId() + " · Booking details unavailable";
    }

    private String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase(Locale.ROOT);
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1))
                .toUpperCase(Locale.ROOT);
    }

    private String escapeHtml(String value) {
        return value == null ? "" : value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private Color tintTowardWhite(Color color) {
        double amount = 0.86;
        return new Color(
                (int) (color.getRed() * (1 - amount) + 255 * amount),
                (int) (color.getGreen() * (1 - amount) + 255 * amount),
                (int) (color.getBlue() * (1 - amount) + 255 * amount)
        );
    }
}