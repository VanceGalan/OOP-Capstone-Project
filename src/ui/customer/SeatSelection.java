package ui.customer;

import model.Seat;
import service.SeatService;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class SeatSelection {
    private JPanel mainPanel;
    private JPanel topBarPanel;
    private JButton backBtn;
    private JPanel headerInfoPanel;
    private JLabel movieTitleLbl;
    private JLabel screeningMetaLbl;
    private JPanel centerPanel;
    private JPanel screenHeaderPanel;
    private JLabel screenBannerLbl;
    private JPanel legendPanel;
    private JLabel availableLegendLbl;
    private JLabel selectedLegendLbl;
    private JLabel reservedLegendLbl;
    private JScrollPane seatScrollPane;
    private JPanel seatsGridPanel;
    private JPanel summaryPanel;
    private JPanel summaryInfoPanel;
    private JLabel selectedSeatsLbl;
    private JLabel subtotalLbl;
    private JButton continueBtn;

    private final CustomerContext context;
    private final SeatService seatService;
    private final CustomerContext.ScreeningItem screening;
    private final List<String> pickedSeats = new ArrayList<>();

    public SeatSelection(CustomerContext context) {
        this(context, new SeatService());
    }

    public SeatSelection(CustomerContext context, SeatService seatService) {
        this.context = context;
        this.seatService = seatService == null ? new SeatService() : seatService;
        this.screening = extractScreening(context);

        applyStyles();
        populateHeader();
        wireActions();
        loadSeatMap();
        updateSummary();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void applyStyles() {
        mainPanel.setBackground(Theme.BACKGROUND);
        topBarPanel.setBackground(Theme.BACKGROUND);
        headerInfoPanel.setBackground(Theme.BACKGROUND);
        centerPanel.setBackground(Theme.BACKGROUND);
        screenHeaderPanel.setBackground(Theme.BACKGROUND);
        legendPanel.setBackground(Theme.BACKGROUND);

        styleHeader();
        styleScreenAndLegend();
        styleSeatContainer();
        styleSummaryCard();
    }

    private void styleHeader() {
        Theme.styleSecondaryButton(backBtn);
        backBtn.setFont(Theme.BODY.deriveFont(Font.BOLD));
        backBtn.putClientProperty(
                "FlatLaf.style",
                "arc: 10; borderColor: " + toHex(borderColor())
        );

        movieTitleLbl.setFont(Theme.HEADING);
        movieTitleLbl.setForeground(Theme.TEXT);

        screeningMetaLbl.setFont(Theme.SMALL);
        screeningMetaLbl.setForeground(Theme.MUTED);
    }

    private void styleScreenAndLegend() {
        screenBannerLbl.setOpaque(true);
        screenBannerLbl.setBackground(screenBannerFill());
        screenBannerLbl.setForeground(Theme.MUTED);
        screenBannerLbl.setFont(Theme.SMALL.deriveFont(Font.BOLD));
        screenBannerLbl.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        screenBannerLbl.putClientProperty("FlatLaf.style", "arc: 8");

        styleLegendItem(availableLegendLbl, Theme.CARD, borderColor());
        styleLegendItem(selectedLegendLbl, Theme.PRIMARY, Theme.PRIMARY);
        styleLegendItem(reservedLegendLbl, reservedFill(), borderColor());
    }

    private void styleLegendItem(JLabel label, Color fill, Color border) {
        label.setFont(Theme.SMALL);
        label.setForeground(Theme.MUTED);
        label.setIcon(createSwatchIcon(fill, border));
        label.setIconTextGap(6);
    }

    private void styleSeatContainer() {
        seatsGridPanel.setBackground(Theme.CARD);
        seatsGridPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        seatScrollPane.getViewport().setBackground(Theme.CARD);
        seatScrollPane.setBorder(BorderFactory.createLineBorder(borderColor(), 1, true));
        seatScrollPane.getVerticalScrollBar().setUnitIncrement(16);
    }

    private void styleSummaryCard() {
        summaryPanel.setBackground(Theme.CARD);
        summaryPanel.putClientProperty(
                "FlatLaf.style",
                "arc: 14; border: 1,1,1,1," + toHex(borderColor()) + ",1,14"
        );

        summaryInfoPanel.setOpaque(false);

        selectedSeatsLbl.setFont(Theme.BODY.deriveFont(Font.BOLD));
        selectedSeatsLbl.setForeground(Theme.TEXT);

        subtotalLbl.setFont(Theme.HEADING);
        subtotalLbl.setForeground(Theme.TEXT);

        continueBtn.setPreferredSize(new Dimension(-1, 38));
        styleContinueButton(false);
    }

    private void styleContinueButton(boolean enabled) {
        Theme.stylePrimaryButton(continueBtn);
        continueBtn.setFont(Theme.BODY.deriveFont(Font.BOLD));
        continueBtn.setEnabled(enabled);

        Color disabledBg = disabledPrimaryFill();
        continueBtn.setBackground(enabled ? Theme.PRIMARY : disabledBg);
        continueBtn.setForeground(Theme.CARD);
        continueBtn.setCursor(
                enabled ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor()
        );
        continueBtn.putClientProperty(
                "FlatLaf.style",
                "arc: 10; disabledBackground: " + toHex(disabledBg)
                        + "; disabledText: " + toHex(Theme.CARD)
        );
    }

    private void populateHeader() {
        if (screening == null) {
            movieTitleLbl.setText("No Screening Selected");
            screeningMetaLbl.setText("Go back and choose a showtime first.");
            return;
        }

        movieTitleLbl.setText(screening.movieTitle());
        String meta = screening.displayDateTime()
                + " | " + screening.cinemaHall()
                + " (" + screening.screeningId() + ")";
        screeningMetaLbl.setText(meta);
    }

    private void wireActions() {
        backBtn.addActionListener(e -> navigate(
                new MovieDetail(context).getMainPanel(),
                "Movie Ticket Booking System - Movie Detail",
                720,
                680
        ));

        continueBtn.addActionListener(e -> handleContinue());
    }

    private void loadSeatMap() {
        seatsGridPanel.removeAll();
        pickedSeats.clear();

        if (screening == null) {
            showEmptySeatState();
            return;
        }

        seatsGridPanel.setLayout(new GridLayout(
                SeatService.ROWS.length,
                SeatService.SEATS_PER_ROW,
                8,
                8
        ));

        Set<String> previouslyPicked = collectPreviouslyPickedSeats();
        List<Seat> seats = seatService.getSeatsForScreening(screening.screeningId());

        for (Seat seat : seats) {
            String label = SeatService.normalizeLabel(seat.getSeatLabel());
            boolean preselect = !seat.isReserved() && previouslyPicked.contains(label);
            if (preselect) {
                pickedSeats.add(label);
            }
            seatsGridPanel.add(createSeatButton(seat, preselect));
        }

        pickedSeats.sort(SeatService::compareSeatLabels);
        seatsGridPanel.revalidate();
        seatsGridPanel.repaint();
    }

    private void showEmptySeatState() {
        seatsGridPanel.setLayout(new BorderLayout());
        JLabel emptyLbl = new JLabel(
                "Select a showtime first to load the seat map.",
                SwingConstants.CENTER
        );
        emptyLbl.setFont(Theme.BODY);
        emptyLbl.setForeground(Theme.MUTED);
        seatsGridPanel.add(emptyLbl, BorderLayout.CENTER);
        seatsGridPanel.revalidate();
        seatsGridPanel.repaint();
    }

    private Set<String> collectPreviouslyPickedSeats() {
        Set<String> restored = new HashSet<>();
        if (context == null || context.getSelectedSeats() == null) {
            return restored;
        }
        for (String seatLabel : context.getSelectedSeats()) {
            restored.add(SeatService.normalizeLabel(seatLabel));
        }
        return restored;
    }

    private JToggleButton createSeatButton(Seat seat, boolean preselected) {
        String seatCode = SeatService.normalizeLabel(seat.getSeatLabel());
        JToggleButton seatBtn = new JToggleButton(seatCode);
        seatBtn.setPreferredSize(new Dimension(48, 36));
        seatBtn.setFont(Theme.SMALL.deriveFont(Font.BOLD));
        seatBtn.setFocusPainted(false);

        if (seat.isReserved()) {
            styleReservedSeatButton(seatBtn);
            return seatBtn;
        }

        seatBtn.setSelected(preselected);
        seatBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        styleAvailableSeatButton(seatBtn, preselected);

        seatBtn.addActionListener(e -> handleSeatToggle(seatBtn, seatCode));
        return seatBtn;
    }

    private void styleReservedSeatButton(JToggleButton seatBtn) {
        Color fill = reservedFill();
        seatBtn.setEnabled(false);
        seatBtn.setBackground(fill);
        seatBtn.setForeground(Theme.MUTED);
        seatBtn.setToolTipText("Already reserved");
        seatBtn.putClientProperty(
                "FlatLaf.style",
                "arc: 8; borderWidth: 1; borderColor: " + toHex(borderColor())
                        + "; disabledBackground: " + toHex(fill)
                        + "; disabledText: " + toHex(Theme.MUTED)
        );
    }

    private void styleAvailableSeatButton(JToggleButton seatBtn, boolean selected) {
        if (selected) {
            seatBtn.setBackground(Theme.PRIMARY);
            seatBtn.setForeground(Theme.CARD);
            seatBtn.putClientProperty(
                    "FlatLaf.style",
                    "arc: 8; borderWidth: 1; borderColor: " + toHex(Theme.PRIMARY)
                            + "; selectedBackground: " + toHex(Theme.PRIMARY)
                            + "; selectedForeground: " + toHex(Theme.CARD)
            );
        } else {
            seatBtn.setBackground(Theme.CARD);
            seatBtn.setForeground(Theme.TEXT);
            seatBtn.putClientProperty(
                    "FlatLaf.style",
                    "arc: 8; borderWidth: 1; borderColor: " + toHex(borderColor())
                            + "; hoverBackground: " + toHex(Theme.BACKGROUND)
            );
        }
    }

    private void handleSeatToggle(JToggleButton seatBtn, String seatCode) {
        boolean selected = seatBtn.isSelected();
        if (selected) {
            if (!pickedSeats.contains(seatCode)) {
                pickedSeats.add(seatCode);
            }
        } else {
            pickedSeats.remove(seatCode);
        }

        pickedSeats.sort(SeatService::compareSeatLabels);
        styleAvailableSeatButton(seatBtn, selected);
        updateSummary();
    }

    private void updateSummary() {
        double unitPrice = screening != null ? screening.price() : 0.0;
        double subtotal = pickedSeats.size() * unitPrice;

        String seatsText = pickedSeats.isEmpty() ? "None" : String.join(", ", pickedSeats);
        selectedSeatsLbl.setText("Selected seats: " + seatsText);
        subtotalLbl.setText(String.format(Locale.US, "Subtotal: ₱%,.2f", subtotal));

        boolean canContinue = screening != null && !pickedSeats.isEmpty();
        styleContinueButton(canContinue);
    }

    private void handleContinue() {
        if (screening == null || pickedSeats.isEmpty()) {
            return;
        }

        List<String> newlyTaken = findConflictsInFile();
        if (!newlyTaken.isEmpty()) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Seat(s) already reserved: " + String.join(", ", newlyTaken)
                            + ". The seat map has been refreshed.",
                    "Seat Unavailable",
                    JOptionPane.WARNING_MESSAGE
            );
            loadSeatMap();
            updateSummary();
            return;
        }

        if (context != null) {
            context.setSelectedSeats(pickedSeats);
        }

        navigate(
                new BookingSummary(context).getMainPanel(),
                "Movie Ticket Booking System - Booking Summary",
                560,
                440
        );
    }

    private List<String> findConflictsInFile() {
        Set<String> liveReserved = seatService.getReservedSeatLabels(screening.screeningId());
        List<String> conflicts = new ArrayList<>();
        for (String seatCode : pickedSeats) {
            if (liveReserved.contains(seatCode)) {
                conflicts.add(seatCode);
            }
        }
        return conflicts;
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

    private static CustomerContext.ScreeningItem extractScreening(CustomerContext context) {
        if (context == null) {
            return null;
        }
        return context.getSelectedScreening();
    }

    private static Color borderColor() {
        return blend(Theme.CARD, Theme.MUTED, 0.78);
    }

    private static Color reservedFill() {
        return blend(Theme.CARD, Theme.MUTED, 0.80);
    }

    private static Color screenBannerFill() {
        return blend(Theme.CARD, Theme.MUTED, 0.84);
    }

    private static Color disabledPrimaryFill() {
        return blend(Theme.CARD, Theme.PRIMARY, 0.58);
    }

    private static Color blend(Color base, Color accent, double baseWeight) {
        double accentWeight = 1.0 - baseWeight;
        int r = clamp((int) Math.round(base.getRed() * baseWeight + accent.getRed() * accentWeight));
        int g = clamp((int) Math.round(base.getGreen() * baseWeight + accent.getGreen() * accentWeight));
        int b = clamp((int) Math.round(base.getBlue() * baseWeight + accent.getBlue() * accentWeight));
        return new Color(r, g, b);
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static String toHex(Color color) {
        return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }

    private static Icon createSwatchIcon(Color fill, Color border) {
        int size = 14;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fill);
        g2.fillRoundRect(1, 1, size - 2, size - 2, 4, 4);
        g2.setColor(border);
        g2.drawRoundRect(1, 1, size - 3, size - 3, 4, 4);
        g2.dispose();
        return new ImageIcon(img);
    }

    /*public static void main(String[] args) {
        Theme.applyTheme();
        SwingUtilities.invokeLater(() -> {
            CustomerContext demoContext = createDemoContext();
            JFrame frame = new JFrame("Movie Ticket Booking System - Seat Selection");
            frame.setContentPane(new SeatSelection(demoContext).getMainPanel());
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private static CustomerContext createDemoContext() {
        CustomerContext demo = new CustomerContext(null, null, "U-999", "Shima Demo", null);
        demo.setSelectedScreening(new CustomerContext.ScreeningItem(
                "SCR-001",
                "MOV-001",
                "Dune: Part Two",
                LocalDateTime.now().plusDays(1).withHour(19).withMinute(0),
                "Sat, Nov 14, 2026 • 7:00 PM",
                "Hall 1",
                320.00,
                48,
                "Approved",
                List.of()
        ));
        return demo;
    }*/
}
