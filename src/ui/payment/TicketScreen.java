package ui.payment;

import model.Booking;
import model.Customer;
import model.Movie;
import model.Payment;
import model.Screening;
import model.Seat;
import model.Ticket;
import model.User;
import service.AuthService;
import service.payment.CheckoutRequest;
import service.payment.CheckoutResult;
import ui.DashboardFactory;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TicketScreen {
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private JPanel mainPanel;
    private JScrollPane pageScroll;
    private JPanel scrollPanel;
    private JPanel bannerWrapPanel;
    private JPanel statusBannerPanel;
    private JLabel bannerTitleLabel;
    private JLabel bannerSubtitleLabel;
    private JPanel ticketCardPanel;
    private JPanel ticketHeaderPanel;
    private JPanel titleRowPanel;
    private JLabel movieTitleLabel;
    private JLabel ratingBadgeLabel;
    private JLabel ticketIdLabel;
    private JLabel ticketOwnerLabel;
    private JPanel detailsGridPanel;
    private JLabel hallCaptionLabel;
    private JLabel hallValueLabel;
    private JLabel dateCaptionLabel;
    private JLabel dateValueLabel;
    private JLabel timeCaptionLabel;
    private JLabel timeValueLabel;
    private JLabel seatsCaptionLabel;
    private JLabel seatsValueLabel;
    private JSeparator totalDivider;
    private JPanel totalRowPanel;
    private JLabel totalCaptionLabel;
    private JLabel totalValueLabel;
    private JPanel perforationPanel;
    private JPanel barcodeSectionPanel;
    private JPanel barcodeHeaderPanel;
    private JLabel doorHintLabel;
    private JLabel barcodeCodeLabel;
    private JPanel barcodePanel;
    private JPanel actionRowPanel;
    private JButton backToDashboardBtn;
    private JButton saveTicketBtn;

    private final CheckoutResult result;
    private final Runnable onBack;
    private Timer bannerAnimTimer;
    private Timer bannerHoldTimer;
    private double bannerAnimProgress;
    private int bannerFullHeight;

    public TicketScreen() {
        this(createDemoResult(), null, true, false);
    }

    public TicketScreen(CheckoutResult result) {
        this(result, null, true, false);
    }

    public TicketScreen(
            CheckoutResult result,
            Runnable onBack,
            boolean showInitialBanner
    ) {
        this(result, onBack, showInitialBanner, false);
    }

    public TicketScreen(
            CheckoutResult result,
            Runnable onBack,
            boolean showInitialBanner,
            boolean saveAutomatically
    ) {
        this.result = result == null ? createDemoResult() : result;
        this.onBack = onBack;

        applyStyles();
        populateData();
        wireActions();

        if (saveAutomatically || showInitialBanner) {
            SwingUtilities.invokeLater(() -> {
                if (saveAutomatically) {
                    try {
                        saveTicketFiles();
                    } catch (RuntimeException ex) {
                        showTemporaryBanner(
                                "Ticket Save Failed",
                                ex.getMessage(),
                                Theme.DANGER
                        );
                        return;
                    }
                }

                if (showInitialBanner) {
                    showTemporaryBanner(
                            "Payment Successful",
                            "Your ticket is ready",
                            Theme.SUCCESS
                    );
                }
            });
        }
    }

    private void applyStyles() {
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setPreferredSize(new Dimension(560, 520));

        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        pageScroll.getViewport().setBackground(Theme.BACKGROUND);
        pageScroll.getVerticalScrollBar().setUnitIncrement(16);
        scrollPanel.setBackground(Theme.BACKGROUND);

        PaymentThemeHelper.styleStatusBanner(
                statusBannerPanel,
                bannerTitleLabel,
                bannerSubtitleLabel,
                Theme.SUCCESS
        );
        bannerWrapPanel.setVisible(false);

        PaymentThemeHelper.styleCardPanel(ticketCardPanel);

        movieTitleLabel.setFont(Theme.TITLE);
        movieTitleLabel.setForeground(Theme.TEXT);

        ticketIdLabel.setFont(Theme.SMALL);
        ticketIdLabel.setForeground(Theme.MUTED);

        ticketOwnerLabel.setFont(Theme.SMALL.deriveFont(Font.BOLD));
        ticketOwnerLabel.setForeground(Theme.MUTED);

        for (JLabel caption : new JLabel[]{
                hallCaptionLabel, dateCaptionLabel, timeCaptionLabel, seatsCaptionLabel
        }) {
            caption.setFont(Theme.BODY);
            caption.setForeground(Theme.MUTED);
        }

        for (JLabel value : new JLabel[]{
                hallValueLabel, dateValueLabel, timeValueLabel, seatsValueLabel
        }) {
            value.setFont(Theme.BODY.deriveFont(Font.BOLD));
            value.setForeground(Theme.TEXT);
        }

        totalDivider.setForeground(PaymentThemeHelper.borderColor());

        totalCaptionLabel.setFont(Theme.BODY.deriveFont(Font.BOLD));
        totalCaptionLabel.setForeground(Theme.TEXT);

        totalValueLabel.setFont(Theme.TITLE);
        totalValueLabel.setForeground(Theme.PRIMARY);

        PaymentThemeHelper.stylePerforationDivider(perforationPanel);

        doorHintLabel.setFont(Theme.SMALL);
        doorHintLabel.setForeground(Theme.MUTED);

        barcodeCodeLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
        barcodeCodeLabel.setForeground(Theme.MUTED);

        PaymentThemeHelper.styleSecondaryButton(backToDashboardBtn);
        PaymentThemeHelper.stylePrimaryButton(saveTicketBtn);
    }

    private void populateData() {
        CheckoutRequest request = result.request();
        Movie movie = request.movie();
        Screening screening = request.screening();
        User customer = request.customer();
        Booking booking = result.booking();
        Payment payment = result.payment();
        Ticket ticket = result.ticket();

        movieTitleLabel.setText(movie.getTitle());
        PaymentThemeHelper.styleRatingBadge(ratingBadgeLabel, movie.getMtrcbRating());

        ticketIdLabel.setText("Ticket ID: " + ticket.getTicketId() + " • Booking ID: " + booking.getBookingId());
        ticketOwnerLabel.setText("Ticket Owner: " + customer.getFullName());

        String hall = (ticket.getCinemaHall() != null && !ticket.getCinemaHall().isBlank())
                ? ticket.getCinemaHall()
                : (screening.getCinemaHall() == null ? "TBA" : screening.getCinemaHall());
        hallValueLabel.setText(hall);

        LocalDateTime showDateTime = screening.getShowDateTime();
        dateValueLabel.setText(showDateTime == null ? "TBA" : showDateTime.format(DATE_FMT));
        timeValueLabel.setText(showDateTime == null ? "TBA" : showDateTime.format(TIME_FMT));
        seatsValueLabel.setText(request.getSeatLabelsText());

        String method = payment.getMethod();
        totalCaptionLabel.setText((method == null || method.isBlank())
                ? "Total Paid"
                : "Total Paid (" + method + ")");
        totalValueLabel.setText(PaymentThemeHelper.formatPeso(payment.getAmount()));

        String codePayload = (ticket.getQrCode() == null || ticket.getQrCode().isBlank())
                ? ticket.getTicketId()
                : ticket.getQrCode();
        barcodeCodeLabel.setText(codePayload);
        PaymentThemeHelper.styleBarcodePanel(barcodePanel, codePayload);
    }

    private void wireActions() {
        backToDashboardBtn.addActionListener(e -> handleBackToDashboard());
        saveTicketBtn.addActionListener(e -> handleSaveTicket());
    }

    private void handleSaveTicket() {
        try {
            saveTicketFiles();
            showTemporaryBanner("Ticket Saved", "", Theme.SUCCESS);
        } catch (RuntimeException ex) {
            showTemporaryBanner("Save Failed", ex.getMessage(), Theme.DANGER);
        }
    }

    private void saveTicketFiles() {
        Ticket ticket = result.ticket();
        String rawId = ticket.getTicketId();
        String safeId = (rawId == null || rawId.isBlank())
                ? "TICKET"
                : rawId.replaceAll("[^a-zA-Z0-9_-]", "_");

        File pngFile = Paths.get(
                "data",
                "saved_tickets",
                safeId + ".png"
        ).toFile();

        ticket.saveTicketToFile();
        PaymentThemeHelper.exportComponentAsPng(ticketCardPanel, pngFile);
    }

    private void handleBackToDashboard() {
        stopBannerTimers();
        if (onBack != null) {
            onBack.run();
            return;
        }
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
        User customer = result.request().customer();
        if (frame != null && customer != null) {
            frame.setTitle(DashboardFactory.getDashboardTitle(customer));
            frame.setContentPane(DashboardFactory.createDashboard(customer));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.revalidate();
            frame.repaint();
        }
    }

    private void showTemporaryBanner(String title, String subtitle, Color accent) {
        stopBannerTimers();

        bannerTitleLabel.setText(title);
        bannerSubtitleLabel.setText(subtitle);
        PaymentThemeHelper.styleStatusBanner(statusBannerPanel, bannerTitleLabel, bannerSubtitleLabel, accent);

        resetBannerSize();
        bannerWrapPanel.setVisible(true);
        bannerWrapPanel.doLayout();
        bannerFullHeight = Math.max(46, bannerWrapPanel.getPreferredSize().height);

        int startHeight = bannerAnimProgress > 0.0
                ? (int) Math.round(bannerFullHeight * bannerAnimProgress)
                : 0;
        setBannerHeight(startHeight);

        animateBanner(true, () -> {
            bannerHoldTimer = new Timer(2000, e -> animateBanner(false, null));
            bannerHoldTimer.setRepeats(false);
            bannerHoldTimer.start();
        });
    }

    private void animateBanner(boolean expanding, Runnable onComplete) {
        if (bannerAnimTimer != null && bannerAnimTimer.isRunning()) {
            bannerAnimTimer.stop();
        }
        bannerAnimTimer = new Timer(12, e -> {
            double step = 0.08;
            bannerAnimProgress = expanding
                    ? Math.min(1.0, bannerAnimProgress + step)
                    : Math.max(0.0, bannerAnimProgress - step);

            double eased = bannerAnimProgress * bannerAnimProgress * (3.0 - 2.0 * bannerAnimProgress);
            int currentHeight = (int) Math.round(bannerFullHeight * eased);
            setBannerHeight(currentHeight);

            scrollPanel.revalidate();
            scrollPanel.repaint();

            boolean finished = (expanding && bannerAnimProgress >= 1.0)
                    || (!expanding && bannerAnimProgress <= 0.0);
            if (finished) {
                bannerAnimTimer.stop();
                if (!expanding) {
                    bannerWrapPanel.setVisible(false);
                }
                resetBannerSize();
                scrollPanel.revalidate();
                scrollPanel.repaint();
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });
        bannerAnimTimer.start();
    }

    private void setBannerHeight(int height) {
        Dimension dim = new Dimension(0, height);
        bannerWrapPanel.setPreferredSize(dim);
        bannerWrapPanel.setMinimumSize(dim);
        bannerWrapPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    }

    private void resetBannerSize() {
        bannerWrapPanel.setPreferredSize(null);
        bannerWrapPanel.setMinimumSize(null);
        bannerWrapPanel.setMaximumSize(null);
    }

    private void stopBannerTimers() {
        if (bannerAnimTimer != null) {
            bannerAnimTimer.stop();
        }
        if (bannerHoldTimer != null) {
            bannerHoldTimer.stop();
        }
    }

    private static CheckoutResult createDemoResult() {
        User current = AuthService.getCurrentUser();
        if (current == null) {
            current = new Customer(
                    "U-999",
                    "Shima",
                    "Demo",
                    "shima@example.com",
                    "",
                    LocalDate.of(2002, 5, 14),
                    "Active"
            );
        }
        Movie movie = new Movie(
                "MOV-001",
                "Godzilla Minus Zero",
                "Action",
                135,
                "PG",
                "A gripping monster thriller.",
                ""
        );
        Screening screening = new Screening(
                "SCR-001",
                movie.getMovieId(),
                LocalDateTime.of(2026, 11, 29, 14, 15),
                "Hall 1",
                250.0,
                "Approved"
        );
        List<Seat> seats = List.of(
                new Seat("SEAT-E5", screening.getScreeningId(), 'E', 5, true),
                new Seat("SEAT-E6", screening.getScreeningId(), 'E', 6, true)
        );
        CheckoutRequest request = new CheckoutRequest(current, movie, screening, seats);
        Date now = new Date();
        Booking booking = new Booking("BK-001", current.getUserId(), screening.getScreeningId(), now, "Confirmed");
        Payment payment = new Payment("PAY-001", booking.getBookingId(), request.getTotalAmount(), "Card", "Paid");
        Ticket ticket = new Ticket("TKT-001", booking.getBookingId(), null, screening.getCinemaHall(), now);
        ticket.generateQRCode();
        return new CheckoutResult(request, booking, payment, ticket);
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    public static void main(String[] args) {
        Theme.applyTheme();
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Movie Ticket Booking System - Ticket");
            frame.setContentPane(new TicketScreen().getMainPanel());
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}