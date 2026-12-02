package ui.customer;

import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import service.RefundRequestService; //added by Jup
import service.payment.PaymentFileStore;
import java.nio.file.Files;
import java.nio.file.Path;

public class MyBookings {
    private JPanel mainPanel;// = new JPanel(new BorderLayout(0, 10));
    private JPanel topPanel;// = new JPanel(new BorderLayout(10,0));
    private JScrollPane scrollPane;
    private JPanel listPanel;// = new JPanel();
    private JButton backBtn;
    private JLabel titleLbl;
    private final CustomerContext context;

    private final RefundRequestService refundRequestService = new RefundRequestService(); //added by Jup
    private final PaymentFileStore paymentFileStore = new PaymentFileStore();

    public MyBookings(CustomerContext context) {
        this.context = context;
        Theme.applyTheme();
        buildUi();
        renderBookings();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void buildUi() {

        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Theme.BACKGROUND);

        scrollPane.setViewportView(listPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

//        JButton backBtn = new JButton();
        Theme.styleSecondaryButton(backBtn);
        backBtn.setText(" ← Dashboard ");
        backBtn.addActionListener(e -> navigate(new CustomerDashboard(context).getMainPanel(),
                "Movie Ticket Booking System - Customer Dashboard", 900, 600));

//        JLabel titleLbl = new JLabel("My Bookings");
        titleLbl.setText("My Bookings");
        titleLbl.setFont(Theme.TITLE);//new Font("SansSerif", Font.BOLD, 18));

//        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setBackground(Theme.BACKGROUND);
        topPanel.add(backBtn, BorderLayout.WEST);
        topPanel.add(titleLbl, BorderLayout.CENTER);

        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Theme.BACKGROUND);

//        JScrollPane scrollPane = new JScrollPane(listPanel);
        //scrollPane.add(listPanel);
        scrollPane.setViewportView(listPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }

    /*private void renderBookings() {
        listPanel.removeAll();
        List<CustomerContext.BookingItem> items = (context != null && context.getBookings() != null)
            ? context.getBookings() : List.of();

        if (items.isEmpty()) {
            JLabel emptyLbl = new JLabel("No bookings yet. Book a movie from Browse Movies to see tickets here.");
            emptyLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
            emptyLbl.setForeground(new Color(0x6B, 0x72, 0x80));
            emptyLbl.setBorder(BorderFactory.createEmptyBorder(16, 4, 16, 4));
            listPanel.add(emptyLbl);
        } else {
            for (int i = 0; i < items.size(); i++) {
                final int index = i;
                CustomerContext.BookingItem booking = items.get(i);

                JPanel card = new JPanel(new BorderLayout(10, 0));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
                card.setBackground(Theme.CARD);
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(0xE5, 0xE7, 0xEB), 1, true),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14)
                ));

                JPanel info = new JPanel();
                info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
                info.setBackground(Theme.CARD);

                String seatsStr = booking.seats().isEmpty() ? "" : " · Seats: " + String.join(", ", booking.seats());
                JLabel cardTitleLbl = new JLabel(booking.movieTitle() + "  [" + booking.status() + "]");
                cardTitleLbl.setFont(new Font("SansSerif", Font.BOLD, 13));

                JLabel subLbl = new JLabel(booking.bookingId() + " · " + booking.screeningSummary() + seatsStr);
                subLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
                subLbl.setForeground(new Color(0x6B, 0x72, 0x80));

                info.add(cardTitleLbl);
                info.add(Box.createVerticalStrut(4));
                info.add(subLbl);

                JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
                btnGroup.setBackground(Theme.CARD);

                if ("Confirmed".equalsIgnoreCase(booking.status())) {
                    JButton cancelBtn = new JButton("Cancel Booking");
                    Theme.styleSecondaryButton(cancelBtn);
                    cancelBtn.setForeground(new Color(0xDC, 0x26, 0x26));
                    cancelBtn.addActionListener(e -> {
                        int choice = JOptionPane.showConfirmDialog(
                                mainPanel,
                                "Cancel booking " + booking.bookingId() + "? It will move to Pending Refund.",
                                "Confirm Cancellation",
                                JOptionPane.YES_NO_OPTION
                        );

                        //added by Jup
                        if (choice == JOptionPane.YES_OPTION && context != null) {
                            try {
                                refundRequestService.requestRefund(
                                        booking.bookingId(),
                                        context.getCustomerId(),
                                        booking.totalAmount(),
                                        "Customer requested booking cancellation"
                                );

                                List<CustomerContext.BookingItem> mutable =
                                        new ArrayList<>(context.getBookings());

                                mutable.set(index, new CustomerContext.BookingItem(
                                        booking.bookingId(),
                                        booking.screeningId(),
                                        booking.movieTitle(),
                                        booking.screeningSummary(),
                                        booking.seats(),
                                        booking.totalAmount(),
                                        "Pending Refund"
                                ));

                                context.getBookings().clear();
                                context.getBookings().addAll(mutable);
                                renderBookings();

                                JOptionPane.showMessageDialog(
                                        mainPanel,
                                        "Your refund request has been submitted.",
                                        "Refund Request",
                                        JOptionPane.INFORMATION_MESSAGE
                                );
                            } catch (RuntimeException ex) {
                                JOptionPane.showMessageDialog(
                                        mainPanel,
                                        ex.getMessage(),
                                        "Refund Request Failed",
                                        JOptionPane.ERROR_MESSAGE
                                );
                            }
                        }
                    });
                    btnGroup.add(cancelBtn);
                }

                card.add(info, BorderLayout.CENTER);
                card.add(btnGroup, BorderLayout.EAST);

                listPanel.add(card);
                listPanel.add(Box.createVerticalStrut(10));
            }
        }
        listPanel.revalidate();
        listPanel.repaint();
    }*/

    private void renderBookings() {
        listPanel.removeAll();

        List<CustomerContext.BookingItem> items =
                context == null ? List.of() : context.getBookings();

        if (items.isEmpty()) {
            JLabel emptyLabel = new JLabel(
                    "No bookings yet. Book a movie to see your tickets here."
            );
            emptyLabel.setFont(Theme.BODY);
            emptyLabel.setForeground(Theme.MUTED);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(20, 8, 20, 8));
            listPanel.add(emptyLabel);
        } else {
            for (int i = 0; i < items.size(); i++) {
                CustomerContext.BookingItem booking = items.get(i);
                listPanel.add(createBookingCard(booking, i));
                listPanel.add(Box.createVerticalStrut(14));
            }
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel createBookingCard(
            CustomerContext.BookingItem booking,
            int index
    ) {
        JPanel card = new JPanel(new BorderLayout(18, 0));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BACKGROUND.darker()),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        card.setPreferredSize(new Dimension(820, 150));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel poster = new JLabel(
                "<html><center><b>" + escapeHtml(booking.movieTitle())
                        + "</b></center></html>",
                SwingConstants.CENTER
        );
        poster.setOpaque(true);
        poster.setBackground(Theme.PRIMARY);
        poster.setForeground(Color.WHITE);
        poster.setFont(Theme.BODY);
        poster.setPreferredSize(new Dimension(112, 118));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel movieTitle = new JLabel(booking.movieTitle());
        movieTitle.setFont(Theme.HEADING);
        movieTitle.setForeground(Theme.TEXT);

        String details = booking.bookingId() + " · " + booking.screeningSummary();
        if (booking.seats() != null && !booking.seats().isEmpty()) {
            details += " · Seats: " + String.join(", ", booking.seats());
        }

        JLabel detailsLabel = new JLabel(
                "<html>" + escapeHtml(details) + "</html>"
        );
        detailsLabel.setFont(Theme.BODY);
        detailsLabel.setForeground(Theme.MUTED);

        info.add(movieTitle);
        info.add(Box.createVerticalStrut(8));
        info.add(detailsLabel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        actions.add(createStatusPill(booking.status()));

        if ("Confirmed".equalsIgnoreCase(booking.status())) {
            JButton viewButton = new JButton("View Ticket");
            Theme.stylePrimaryButton(viewButton);
            viewButton.addActionListener(e -> showTicketDetails(booking));
            actions.add(viewButton);

            JButton cancelButton = new JButton("Cancel Booking");
            Theme.styleSecondaryButton(cancelButton);
            cancelButton.setForeground(Theme.DANGER);
            cancelButton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.DANGER),
                    BorderFactory.createEmptyBorder(8, 14, 8, 14)
            ));
            cancelButton.addActionListener(e -> cancelBooking(booking, index));
            actions.add(cancelButton);
        } else if ("Refunded".equalsIgnoreCase(booking.status())) {
            JLabel note = new JLabel("Refund completed");
            note.setFont(Theme.BODY);
            note.setForeground(Theme.MUTED);
            actions.add(note);
        } else if ("Pending Refund".equalsIgnoreCase(booking.status())) {
            JLabel note = new JLabel("Refund request pending");
            note.setFont(Theme.BODY);
            note.setForeground(Theme.MUTED);
            actions.add(note);
        }

        card.add(poster, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JPanel createStatusPill(String status) {
        Color baseColor;
        String label;

        if ("Confirmed".equalsIgnoreCase(status)) {
            baseColor = Theme.SUCCESS;
            label = "Confirmed";
        } else if ("Pending Refund".equalsIgnoreCase(status)) {
            baseColor = Theme.WARNING;
            label = "Pending Refund";
        } else if ("Refunded".equalsIgnoreCase(status)) {
            baseColor = Theme.MUTED;
            label = "Refunded";
        } else {
            baseColor = Theme.MUTED;
            label = status;
        }

        JLabel text = new JLabel(label);
        text.setFont(Theme.BODY.deriveFont(Font.BOLD));
        text.setForeground(baseColor.darker());

        JPanel pill = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        pill.setOpaque(true);
        pill.setBackground(tintTowardWhite(baseColor));
        pill.add(text);
        pill.setAlignmentX(Component.RIGHT_ALIGNMENT);
        return pill;
    }

    private Color tintTowardWhite(Color color) {
        double amount = 0.84;
        return new Color(
                (int) (color.getRed() * (1 - amount) + 255 * amount),
                (int) (color.getGreen() * (1 - amount) + 255 * amount),
                (int) (color.getBlue() * (1 - amount) + 255 * amount)
        );
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private void cancelBooking(
            CustomerContext.BookingItem booking,
            int index
    ) {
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

            context.getBookings().set(index, new CustomerContext.BookingItem(
                    booking.bookingId(),
                    booking.screeningId(),
                    booking.movieTitle(),
                    booking.screeningSummary(),
                    booking.seats(),
                    booking.totalAmount(),
                    "Pending Refund"
            ));

            renderBookings();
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
                    "No saved ticket record was found for booking "
                            + booking.bookingId() + ".",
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
                + "\n" + booking.screeningSummary()
                + "\nSeats: " + seats
                + "\nHall: " + ticket.cinemaHall()
                + "\nIssued: " + ticket.issuedAt()
                + "\nQR value: " + ticket.qrCode()
                + "\nTotal: ₱" + String.format("%.2f", booking.totalAmount())
                + "\n\nTicket image is unavailable; showing the saved ticket record.";

        JOptionPane.showMessageDialog(
                mainPanel,
                details,
                "Ticket " + ticketId,
                JOptionPane.INFORMATION_MESSAGE
        );
    }



    public int getTicketCount() {
        if (context == null || context.getBookings() == null) {
            return 0;
        }

        int totalTickets = 0;
        for (CustomerContext.BookingItem booking : context.getBookings()) {
            if (booking != null && booking.seats() != null
                    && "Confirmed".equalsIgnoreCase(booking.status())) {
                totalTickets += booking.seats().size();
            }
        }
        return totalTickets;
    }

    private void navigate(JPanel panel, String title, int width, int height) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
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
}