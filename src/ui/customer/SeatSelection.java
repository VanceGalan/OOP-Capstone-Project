package ui.customer;

import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SeatSelection {
    private static final Color INDIGO = new Color(0x4F, 0x46, 0xE5);
    private static final String[] ROWS = {"A", "B", "C", "D", "E"};
    private static final int COLS = 10;

    private final JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
    private final JPanel seatsGrid = new JPanel(new GridLayout(0, COLS, 8, 8));
    private final JLabel selectedSeatsLbl = new JLabel("Selected seats: None");
    private final JLabel totalLbl = new JLabel("Total: ₱0.00");
    private final JButton continueBtn = new JButton("Continue to Summary →");

    private final CustomerContext context;
    private final CustomerContext.ScreeningItem screening;
    private final Set<String> reservedSeats;
    private final List<String> pickedSeats = new ArrayList<>();

    public SeatSelection(CustomerContext context) {
        this.context = context;
        this.screening = (context != null && context.getSelectedScreening() != null)
                ? context.getSelectedScreening()
                : null;
        this.reservedSeats = new HashSet<>(
                screening != null && screening.reservedSeats() != null
                        ? screening.reservedSeats()
                        : List.of("B4", "C6", "D2", "D7", "E5")
        );

        Theme.applyTheme();
        buildUi();
        buildSeatMap();
        updateSummary();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void buildUi() {
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        String headerText = (screening != null)
                ? screening.movieTitle() + " — " + screening.displayDateTime()
                + " | " + screening.cinemaHall() + " (" + screening.screeningId() + ")"
                : "No screening selected";

        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setBackground(Theme.BACKGROUND);

        JButton backBtn = new JButton("← Showtimes");
        Theme.styleSecondaryButton(backBtn);
        backBtn.addActionListener(e -> navigate(new MovieDetail(context).getMainPanel(),
                "Movie Ticket Booking System - Movie Detail", 720, 680));

        JLabel titleLbl = new JLabel(headerText);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 13));

        topBar.add(backBtn, BorderLayout.WEST);
        topBar.add(titleLbl, BorderLayout.CENTER);

        JLabel screenBar = new JLabel("SCREEN", SwingConstants.CENTER);
        screenBar.setOpaque(true);
        screenBar.setBackground(new Color(0xE5, 0xE7, 0xEB));
        screenBar.setForeground(new Color(0x37, 0x41, 0x51));
        screenBar.setFont(new Font("SansSerif", Font.BOLD, 12));
        screenBar.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel centerContainer = new JPanel(new BorderLayout(0, 10));
        centerContainer.setBackground(Theme.BACKGROUND);
        centerContainer.add(screenBar, BorderLayout.NORTH);

        seatsGrid.setBackground(Theme.CARD);
        seatsGrid.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JScrollPane scrollPane = new JScrollPane(seatsGrid);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0xE5, 0xE7, 0xEB), 1, true));
        centerContainer.add(scrollPane, BorderLayout.CENTER);

        JPanel summaryPanel = new JPanel(new BorderLayout(10, 8));
        summaryPanel.setBackground(Theme.CARD);
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5, 0xE7, 0xEB), 1, true),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        selectedSeatsLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        totalLbl.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel infoRow = new JPanel(new BorderLayout());
        infoRow.setBackground(Theme.CARD);
        infoRow.add(selectedSeatsLbl, BorderLayout.WEST);
        infoRow.add(totalLbl, BorderLayout.EAST);

        Theme.stylePrimaryButton(continueBtn);
        continueBtn.addActionListener(e -> {
            if (context != null) {
                context.setSelectedSeats(pickedSeats);
            }
            navigate(new BookingSummary(context).getMainPanel(),
                    "Movie Ticket Booking System - Booking Summary", 560, 440);
        });

        summaryPanel.add(infoRow, BorderLayout.NORTH);
        summaryPanel.add(continueBtn, BorderLayout.SOUTH);

        mainPanel.add(topBar, BorderLayout.NORTH);
        mainPanel.add(centerContainer, BorderLayout.CENTER);
        mainPanel.add(summaryPanel, BorderLayout.SOUTH);
    }

    private void buildSeatMap() {
        seatsGrid.removeAll();
        for (String row : ROWS) {
            for (int col = 1; col <= COLS; col++) {
                String seatCode = row + col;
                boolean isReserved = reservedSeats.contains(seatCode);

                JToggleButton seatBtn = new JToggleButton(seatCode);
                seatBtn.setPreferredSize(new Dimension(44, 34));
                seatBtn.setFont(new Font("SansSerif", Font.BOLD, 10));
                seatBtn.putClientProperty("FlatLaf.style", "arc: 8");

                if (isReserved) {
                    seatBtn.setEnabled(false);
                    seatBtn.setBackground(new Color(0xE5, 0xE7, 0xEB));
                    seatBtn.setForeground(new Color(0x9C, 0xA3, 0xAF));
                } else {
                    seatBtn.addActionListener(e -> {
                        if (seatBtn.isSelected()) {
                            pickedSeats.add(seatCode);
                            seatBtn.setBackground(INDIGO);
                            seatBtn.setForeground(Color.WHITE);
                        } else {
                            pickedSeats.remove(seatCode);
                            seatBtn.setBackground(Color.WHITE);
                            seatBtn.setForeground(new Color(0x37, 0x41, 0x51));
                        }
                        updateSummary();
                    });
                }

                seatsGrid.add(seatBtn);
            }
        }

        seatsGrid.revalidate();
        seatsGrid.repaint();
    }

    private void updateSummary() {
        double unitPrice = (screening != null) ? screening.price() : 250.00;
        double total = pickedSeats.size() * unitPrice;

        selectedSeatsLbl.setText("Selected seats: " + (pickedSeats.isEmpty() ? "None" : String.join(", ", pickedSeats)));
        totalLbl.setText(String.format("Total: ₱%.2f", total));
        continueBtn.setEnabled(!pickedSeats.isEmpty() && screening != null);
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