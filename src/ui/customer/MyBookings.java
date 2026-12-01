package ui.customer;

import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MyBookings {
    private JPanel mainPanel;// = new JPanel(new BorderLayout(0, 10));
    private JPanel topPanel;// = new JPanel(new BorderLayout(10,0));
    private JScrollPane scrollPane;
    private JPanel listPanel;// = new JPanel();
    private JButton backBtn;
    private JLabel titleLbl;
    private final CustomerContext context;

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
        scrollPane.add(listPanel);
        scrollPane.setViewportView(listPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }

    private void renderBookings() {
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
                        if (choice == JOptionPane.YES_OPTION && context != null) {
                            List<CustomerContext.BookingItem> mutable = new ArrayList<>(context.getBookings());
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