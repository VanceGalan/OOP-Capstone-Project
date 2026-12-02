package ui.payment;

import model.Customer;
import model.Movie;
import model.Screening;
import model.Seat;
import model.User;
import service.AuthService;
import service.payment.CheckoutFacade;
import service.payment.CheckoutRequest;
import service.payment.CheckoutResult;
import service.payment.PaymentStrategy;
import ui.DashboardFactory;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

public class PaymentScreen {
    private JPanel mainPanel;
    private JScrollPane pageScroll;
    private JPanel scrollPanel;
    private JPanel movieOrderPanel;
    private JPanel customerDetailsPanel;
    private JCheckBox termsCheckBox;
    private JPanel paymentPanel;
    private JLabel customerDetailsLabel;
    private JLabel customerInfoLabel;
    private JPanel movieHeaderPanel;
    private JSeparator orderDivider;
    private JPanel orderTogglePanel;
    private JPanel orderDetailsPanel;
    private JPanel posterPanel;
    private JLabel posterLabel;
    private JPanel movieInfoPanel;
    private JPanel titlePanel;
    private JPanel metaGridPanel;
    private JLabel movieTitleLabel;
    private JLabel ratingBadgeLabel;
    private JLabel hallCaptionLabel;
    private JLabel showtimeCaptionLabel;
    private JLabel hallValueLabel;
    private JLabel showtimeValueLabel;
    private JLabel runtimeCaptionLabel;
    private JLabel seatsCaptionLabel;
    private JLabel runtimeValueLabel;
    private JLabel seatsValueLabel;
    private JLabel yourOrderLabel;
    private JLabel orderChevronLabel;
    private JLabel ticketItemLabel;
    private JLabel ticketItemAmountLabel;
    private JSeparator orderInnerDivider;
    private JLabel orderSubtotalCaptionLabel;
    private JLabel orderSubtotalAmountLabel;
    private JLabel orderFeeCaptionLabel;
    private JLabel orderFeeAmountLabel;
    private JLabel orderTotalCaptionLabel;
    private JLabel orderTotalAmountLabel;
    private JPanel totalsPanel;
    private JPanel paymentBodyPanel;
    private JLabel subtotalCaptionLabel;
    private JLabel subtotalValueLabel;
    private JLabel bookingFeeCaptionLabel;
    private JLabel bookingFeeValueLabel;
    private JLabel totalCaptionLabel;
    private JLabel totalValueLabel;
    private JLabel paymentMethodLabel;
    private JPanel methodRowPanel;
    private JToggleButton cardMethodToggle;
    private JToggleButton qrMethodToggle;
    private JLabel errorLabel;
    private JPanel actionRowPanel;
    private JButton backBtn;
    private JButton makePaymentBtn;
    private JPanel actionBalancePanel;

    private final CheckoutRequest request;
    private final CheckoutFacade checkoutFacade;
    private final Runnable onBack;
    private final Consumer<CheckoutResult> onCheckoutSuccess;
    private boolean orderExpanded;
    private Timer orderAnimTimer;
    private double orderAnimProgress;
    private int orderFullHeight;

    /*public PaymentScreen() {
        this(createDemoRequest(), null, null);
    }*/

    /*public PaymentScreen(CheckoutRequest request) {
        this(request, null, null);
    }*/

    /*public PaymentScreen(CheckoutRequest request, Runnable onBack, Consumer<CheckoutResult> onCheckoutSuccess) {
        this.request = request == null ? createDemoRequest() : request;
        this.checkoutFacade = new CheckoutFacade();
        this.onBack = onBack;
        this.onCheckoutSuccess = onCheckoutSuccess;

        applyStyles();
        populateData();
        wireActions();
    }
*/
    /*public PaymentScreen(
            CheckoutRequest request,
            Runnable onBack,
            Consumer<CheckoutResult> onCheckoutSuccess
    ) {
        this(request, onBack, onCheckoutSuccess, new CheckoutFacade());
    }*/

    public PaymentScreen(
            CheckoutRequest request,
            Runnable onBack,
            Consumer<CheckoutResult> onCheckoutSuccess,
            CheckoutFacade checkoutFacade
    ) {
        if (request == null) {
            throw new IllegalArgumentException("Checkout request is required.");
        }
        if (checkoutFacade == null) {
            throw new IllegalArgumentException("Checkout facade is required.");
        }

        this.request = request;
        this.checkoutFacade = checkoutFacade;
        this.onBack = onBack;
        this.onCheckoutSuccess = onCheckoutSuccess;

        applyStyles();
        populateData();
        wireActions();
    }

    private void applyStyles() {
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setPreferredSize(new Dimension(720, 680));

        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        pageScroll.getViewport().setBackground(Theme.BACKGROUND);
        pageScroll.getVerticalScrollBar().setUnitIncrement(16);
        scrollPanel.setBackground(Theme.BACKGROUND);

        PaymentThemeHelper.styleCardPanel(movieOrderPanel);
        PaymentThemeHelper.styleCardPanel(customerDetailsPanel);
        PaymentThemeHelper.styleCardPanel(paymentPanel);
        PaymentThemeHelper.styleCardTopHeader(totalsPanel);

        for (JPanel transparent : new JPanel[]{
                movieHeaderPanel, movieInfoPanel, titlePanel, metaGridPanel,
                orderTogglePanel, orderDetailsPanel, paymentBodyPanel, methodRowPanel, actionRowPanel, actionBalancePanel
        }) {
            transparent.setOpaque(false);
        }

        movieTitleLabel.setFont(Theme.TITLE);
        movieTitleLabel.setForeground(Theme.TEXT);

        for (JLabel caption : new JLabel[]{
                hallCaptionLabel, showtimeCaptionLabel, runtimeCaptionLabel, seatsCaptionLabel
        }) {
            caption.setFont(Theme.SMALL);
            caption.setForeground(Theme.MUTED);
        }
        runtimeCaptionLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        seatsCaptionLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        for (JLabel value : new JLabel[]{
                hallValueLabel, showtimeValueLabel, runtimeValueLabel, seatsValueLabel
        }) {
            value.setFont(Theme.BODY.deriveFont(Font.BOLD));
            value.setForeground(Theme.TEXT);
        }

        yourOrderLabel.setFont(Theme.HEADING);
        yourOrderLabel.setForeground(Theme.TEXT);
        orderChevronLabel.setText("");
        orderChevronLabel.setIcon(PaymentThemeHelper.createDropDownIcon(0, Theme.MUTED));
        orderTogglePanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        for (JLabel mutedRow : new JLabel[]{
                orderSubtotalCaptionLabel, orderFeeCaptionLabel, subtotalCaptionLabel, bookingFeeCaptionLabel
        }) {
            mutedRow.setFont(Theme.BODY);
            mutedRow.setForeground(Theme.MUTED);
        }

        for (JLabel bodyRow : new JLabel[]{
                ticketItemLabel, ticketItemAmountLabel, orderSubtotalAmountLabel, orderFeeAmountLabel,
                subtotalValueLabel, bookingFeeValueLabel
        }) {
            bodyRow.setFont(Theme.BODY);
            bodyRow.setForeground(Theme.TEXT);
        }

        orderTotalCaptionLabel.setFont(Theme.BODY.deriveFont(Font.BOLD));
        orderTotalCaptionLabel.setForeground(Theme.TEXT);
        orderTotalAmountLabel.setFont(Theme.BODY.deriveFont(Font.BOLD));
        orderTotalAmountLabel.setForeground(Theme.TEXT);

        customerDetailsLabel.setFont(Theme.BODY.deriveFont(Font.BOLD));
        customerDetailsLabel.setForeground(Theme.TEXT);
        customerInfoLabel.setFont(Theme.BODY);
        customerInfoLabel.setForeground(Theme.MUTED);

        termsCheckBox.setFont(Theme.SMALL);
        termsCheckBox.setText("By proceeding to payment, I agree to the Terms & Conditions and Privacy Policy");
        termsCheckBox.setForeground(Theme.TEXT);
        termsCheckBox.setOpaque(false);
        termsCheckBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        totalCaptionLabel.setFont(Theme.HEADING);
        totalCaptionLabel.setForeground(Theme.TEXT);
        totalValueLabel.setFont(Theme.TITLE);
        totalValueLabel.setForeground(Theme.TEXT);

        paymentMethodLabel.setFont(Theme.BODY.deriveFont(Font.BOLD));
        paymentMethodLabel.setForeground(Theme.TEXT);

        ButtonGroup methodGroup = new ButtonGroup();
        methodGroup.add(cardMethodToggle);
        methodGroup.add(qrMethodToggle);
        updateMethodToggleStyles();

        errorLabel.setFont(Theme.SMALL);
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setText(" ");

        PaymentThemeHelper.styleSecondaryButton(backBtn);
        PaymentThemeHelper.stylePrimaryButtonState(makePaymentBtn, false);

        orderDetailsPanel.setVisible(false);
    }

    private void populateData() {
        Movie movie = request.movie();
        Screening screening = request.screening();
        User customer = request.customer();

        PaymentThemeHelper.renderPoster(posterPanel, posterLabel, movie.getTitle(), movie.getPoster(), 90, 126);

        movieTitleLabel.setText(movie.getTitle());
        PaymentThemeHelper.styleRatingBadge(ratingBadgeLabel, movie.getMtrcbRating());

        hallValueLabel.setText(screening.getCinemaHall() == null ? "TBA" : screening.getCinemaHall());
        showtimeValueLabel.setText(screening.getFormattedDateTime());
        runtimeValueLabel.setText(request.getFormattedRuntime());
        seatsValueLabel.setText(request.getSeatLabelsText());

        int count = request.getTicketCount();
        String subtotalStr = PaymentThemeHelper.formatPeso(request.getSubtotal());
        String feeStr = PaymentThemeHelper.formatPeso(request.getBookingFee());
        String totalStr = PaymentThemeHelper.formatPeso(request.getTotalAmount());

        ticketItemLabel.setText(count + "x Regular Ticket (" + PaymentThemeHelper.formatPeso(screening.getPrice()) + ")");
        ticketItemAmountLabel.setText(subtotalStr);
        orderSubtotalAmountLabel.setText(subtotalStr);
        orderFeeCaptionLabel.setText("Booking fee (₱25 × " + count + ")");
        orderFeeAmountLabel.setText(feeStr);
        orderTotalAmountLabel.setText(totalStr);

        customerInfoLabel.setText(customer.getFullName() + " • " + customer.getEmail());

        subtotalValueLabel.setText(subtotalStr);
        bookingFeeValueLabel.setText(feeStr);
        totalValueLabel.setText(totalStr);
    }

    private void wireActions() {
        orderTogglePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleOrderDetails();
            }
        });

        cardMethodToggle.addActionListener(e -> {
            updateMethodToggleStyles();
            updateMakePaymentState();
        });

        qrMethodToggle.addActionListener(e -> {
            updateMethodToggleStyles();
            updateMakePaymentState();
        });

        termsCheckBox.addActionListener(e -> updateMakePaymentState());

        backBtn.addActionListener(e -> handleBack());
        makePaymentBtn.addActionListener(e -> handleMakePayment());
    }

    private void toggleOrderDetails() {
        orderExpanded = !orderExpanded;

        if (orderAnimTimer != null && orderAnimTimer.isRunning()) {
            orderAnimTimer.stop();
        }

        if (orderExpanded && !orderDetailsPanel.isVisible()) {
            resetOrderDetailsSize();
            orderDetailsPanel.setVisible(true);
            orderDetailsPanel.doLayout();
            orderFullHeight = orderDetailsPanel.getPreferredSize().height;
            setOrderDetailsHeight(0);
        } else if (orderFullHeight <= 0) {
            resetOrderDetailsSize();
            orderFullHeight = orderDetailsPanel.getPreferredSize().height;
        }

        orderAnimTimer = new Timer(12, e -> {
            double step = 0.08;
            orderAnimProgress = orderExpanded
                    ? Math.min(1.0, orderAnimProgress + step)
                    : Math.max(0.0, orderAnimProgress - step);

            double eased = orderAnimProgress * orderAnimProgress * (3.0 - 2.0 * orderAnimProgress);
            int currentHeight = (int) Math.round(orderFullHeight * eased);

            setOrderDetailsHeight(currentHeight);
            orderChevronLabel.setIcon(PaymentThemeHelper.createDropDownIcon(180.0 * eased, Theme.MUTED));

            movieOrderPanel.revalidate();
            movieOrderPanel.repaint();
            scrollPanel.revalidate();
            scrollPanel.repaint();

            if ((orderExpanded && orderAnimProgress >= 1.0) || (!orderExpanded && orderAnimProgress <= 0.0)) {
                orderAnimTimer.stop();
                if (!orderExpanded) {
                    orderDetailsPanel.setVisible(false);
                }
                resetOrderDetailsSize();
                movieOrderPanel.revalidate();
                movieOrderPanel.repaint();
                scrollPanel.revalidate();
                scrollPanel.repaint();
            }
        });
        orderAnimTimer.start();
    }

    private void setOrderDetailsHeight(int height) {
        Dimension dim = new Dimension(0, height);
        orderDetailsPanel.setPreferredSize(dim);
        orderDetailsPanel.setMinimumSize(dim);
        orderDetailsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    }

    private void resetOrderDetailsSize() {
        orderDetailsPanel.setPreferredSize(null);
        orderDetailsPanel.setMinimumSize(null);
        orderDetailsPanel.setMaximumSize(null);
    }

    private void updateMethodToggleStyles() {
        PaymentThemeHelper.styleMethodToggle(cardMethodToggle, cardMethodToggle.isSelected());
        PaymentThemeHelper.styleMethodToggle(qrMethodToggle, qrMethodToggle.isSelected());
    }

    private void updateMakePaymentState() {
        boolean methodSelected = cardMethodToggle.isSelected() || qrMethodToggle.isSelected();
        boolean ready = methodSelected && termsCheckBox.isSelected();
        PaymentThemeHelper.stylePrimaryButtonState(makePaymentBtn, ready);
        if (ready) {
            errorLabel.setText(" ");
        }
    }

    private void handleBack() {
        if (onBack != null) {
            onBack.run();
            return;
        }
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
        if (frame != null && request.customer() != null) {
            frame.setTitle(DashboardFactory.getDashboardTitle(request.customer()));
            frame.setContentPane(DashboardFactory.createDashboard(request.customer()));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.revalidate();
            frame.repaint();
        }
    }

    private void handleMakePayment() {
        errorLabel.setText(" ");
        Window owner = SwingUtilities.getWindowAncestor(mainPanel);
        PaymentStrategy strategy = null;

        if (cardMethodToggle.isSelected()) {
            CardPaymentDialog dialog = new CardPaymentDialog(owner, request.customer(), request.getTotalAmount());
            dialog.setVisible(true);
            strategy = dialog.getConfirmedStrategy();
        } else if (qrMethodToggle.isSelected()) {
            QrPaymentDialog dialog = new QrPaymentDialog(owner, request.getTotalAmount());
            dialog.setVisible(true);
            strategy = dialog.getConfirmedStrategy();
        }

        if (strategy == null) {
            return;
        }

        try {
            CheckoutResult result = checkoutFacade.completeCheckout(request, strategy);
            if (onCheckoutSuccess != null) {
                onCheckoutSuccess.accept(result);
            } else {
                openTicketScreen(result);
            }
        } catch (RuntimeException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    private void openTicketScreen(CheckoutResult result){
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
        if (frame != null){
            frame.setTitle("Movie Ticket Booking System - Ticket");
            frame.setContentPane(new TicketScreen(result).getMainPanel());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.revalidate();
            frame.repaint();
        }
    }

    /*private static CheckoutRequest createDemoRequest() {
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
                new Seat("SEAT-E5", screening.getScreeningId(), 'E', 5, false),
                new Seat("SEAT-E6", screening.getScreeningId(), 'E', 6, false)
        );
        return new CheckoutRequest(current, movie, screening, seats);
    }*/

    public JPanel getMainPanel() {
        return mainPanel;
    }

    /*public static void main(String[] args) {
        Theme.applyTheme();
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Movie Ticket Booking System - Payment");
            frame.setContentPane(new PaymentScreen().getMainPanel());
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }*/


}
