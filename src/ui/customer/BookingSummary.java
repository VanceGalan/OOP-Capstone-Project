package ui.customer;

import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.UUID;

public class BookingSummary{
    private final JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
    private final CustomerContext context;

    public BookingSummary(CustomerContext context) {
        this.context = context;
        Theme.applyTheme();
        buildUi();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void buildUi() {
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        CustomerContext.MovieItem movie = (context != null) ? context.getSelectedMovie() : null;
        CustomerContext.ScreeningItem screening = (context != null) ? context.getSelectedScreening() : null;
        List<String> seats = (context != null) ? context.getSelectedSeats() : List.of();

        String title = (movie != null) ? movie.title() : "Dune: Part Two";
        String accent = (movie != null) ? movie.accentHex() : "#1E3A8A";
        String screeningText = (screening != null)
                ? screening.displayDateTime() + " | " + screening.cinemaHall() + " (" + screening.screeningId() + ")"
                : "Sat, Nov 14, 2026 • 7:00 PM | Cinema 1";
        double pricePerSeat = (screening != null) ? screening.price() : 250.00;
        double total = seats.size() * pricePerSeat;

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

        JLabel seatsLbl = new JLabel("Seats: " + (seats.isEmpty() ? "None" : String.join(", ", seats)));
        seatsLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        seatsLbl.setForeground(new Color(0x43, 0x38, 0xCA));

        JLabel totalLbl = new JLabel(String.format("Total: ₱%.2f", total));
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

        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setBackground(Theme.BACKGROUND);

        JButton backBtn = new JButton("Back");
        Theme.styleSecondaryButton(backBtn);
        backBtn.addActionListener(e -> navigate(new SeatSelection(context).getMainPanel(),
                "Movie Ticket Booking System - Seat Selection", 700, 580));

        JButton proceedBtn = new JButton("Proceed to Payment →");
        Theme.stylePrimaryButton(proceedBtn);
        proceedBtn.addActionListener(e -> {
            if (context != null) {
                String bookingId = "BK-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                context.addBooking(new CustomerContext.BookingItem(
                        bookingId,
                        screening != null ? screening.screeningId() : "SCR-102",
                        title,
                        screeningText,
                        seats,
                        total,
                        "Confirmed"
                ));
            }
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Booking confirmed and added to My Bookings.",
                    "Booking Confirmed",
                    JOptionPane.INFORMATION_MESSAGE
            );
            navigate(new MyBookings(context).getMainPanel(),
                    "Movie Ticket Booking System - My Bookings", 720, 520);
        });

        actions.add(backBtn);
        actions.add(proceedBtn);

        mainPanel.add(card, BorderLayout.CENTER);
        mainPanel.add(actions, BorderLayout.SOUTH);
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