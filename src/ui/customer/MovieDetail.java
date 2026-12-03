package ui.customer;

import util.Theme;

import javax.swing.*;
import java.awt.*;
//import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Screening;
import service.SeatService;
import util.PosterImageLoader;

public class MovieDetail {
    private static final Color INDIGO = new Color(0x4F, 0x46, 0xE5);
    private static final Color BORDER_GRAY = new Color(0xE5, 0xE7, 0xEB);

    private final JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
    private final JPanel showtimeListPanel = new JPanel();
    private final JButton continueButton = new JButton("Continue to Seat Selection");
    private final CustomerContext context;
    private final CustomerContext.MovieItem movie;
    private final SeatService seatService = new SeatService();

    private CustomerContext.ScreeningItem chosenScreening;

    public MovieDetail(CustomerContext context) {
        this.context = context;
        this.movie = context == null ? null : context.getSelectedMovie();

        Theme.applyTheme();
        if (movie == null) {
            mainPanel.setBackground(Theme.BACKGROUND);
            JLabel message = new JLabel(
                    "No movie selected. Return to Browse Movies.",
                    SwingConstants.CENTER
            );
            message.setForeground(Theme.MUTED);
            mainPanel.add(message, BorderLayout.CENTER);
            return;
        }

        buildUi();
        loadShowtimes();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void buildUi() {
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JButton backBtn = new JButton("← Back to Browse");
        Theme.styleSecondaryButton(backBtn);
        backBtn.addActionListener(e -> navigate(new CustomerDashboard(context).getMainPanel(),
                "Movie Ticket Booking System - Browse Movies", 900, 600));

        // Top movie info header
        JPanel topPanel = new JPanel(new BorderLayout(14, 0));
        topPanel.setBackground(Theme.CARD);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JPanel poster = new JPanel(new GridBagLayout());
        poster.setPreferredSize(new Dimension(150, 200));
        poster.setBackground(Color.decode(movie.accentHex()));
        JLabel posterLbl = new JLabel(movie.title());
        posterLbl.setForeground(Color.WHITE);
        posterLbl.setFont(new Font("SansSerif", Font.BOLD, 13));

        ImageIcon posterIcon = PosterImageLoader.load(
                movie.posterPath(),
                150,
                200
        );

        if (posterIcon != null) {
            posterLbl.setText("");
            posterLbl.setIcon(posterIcon);
        }

        poster.add(posterLbl);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBackground(Theme.CARD);

        JLabel titleLbl = new JLabel(movie.title());
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel ratingLbl = new JLabel("Rating: " + movie.rating() + "  ·  " + movie.meta());
        ratingLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        ratingLbl.setForeground(new Color(0x6B7280));

        JTextArea descArea = new JTextArea(movie.synopsis());
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setFont(new Font("SansSerif", Font.PLAIN, 13));

        details.add(titleLbl);
        details.add(Box.createVerticalStrut(4));
        details.add(ratingLbl);
        details.add(Box.createVerticalStrut(8));
        details.add(descArea);

        topPanel.add(poster, BorderLayout.WEST);
        topPanel.add(details, BorderLayout.CENTER);

        JPanel northContainer = new JPanel(new BorderLayout(0, 10));
        northContainer.setBackground(Theme.BACKGROUND);
        northContainer.add(backBtn, BorderLayout.WEST);
        northContainer.add(topPanel, BorderLayout.SOUTH);

        // Dynamic Showtime Picker list (CENTER)
        showtimeListPanel.setLayout(new BoxLayout(showtimeListPanel, BoxLayout.Y_AXIS));
        showtimeListPanel.setBackground(Theme.BACKGROUND);

        JScrollPane scrollPane = new JScrollPane(showtimeListPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Select Showtime (Approved + Future Only)"));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Bottom Continue button (SOUTH)
        Theme.stylePrimaryButton(continueButton);
        continueButton.setEnabled(false);
        continueButton.addActionListener(e -> {
            if (chosenScreening == null) {
                return;
            }
            if ("R-18".equalsIgnoreCase(movie.rating()) && context != null && context.isUnderEighteen()) {
                JOptionPane.showMessageDialog(
                        mainPanel,
                        "Restricted — R-18. You must be 18 or older to book this movie (Age: " + context.getAge() + ").",
                        "Age Restriction",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            if (context != null) {
                context.setSelectedScreening(chosenScreening);
            }
            navigate(new SeatSelection(context).getMainPanel(),
                    "Movie Ticket Booking System - Seat Selection", 700, 580);
        });

        mainPanel.add(northContainer, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(continueButton, BorderLayout.SOUTH);
    }

    private void loadShowtimes() {
        List<CustomerContext.ScreeningItem> visible = new ArrayList<>();

        if (context == null || context.getScreeningService() == null || movie == null) {
            chosenScreening = null;
            renderShowtimes(visible);
            return;
        }

        List<Screening> screenings =
                context.getScreeningService().getScreeningsForMovie(movie.id());

        for (Screening screening : screenings) {
            String screeningId = screening.getScreeningId();
            List<String> reservedSeats =
                    new ArrayList<>(seatService.getReservedSeatLabels(screeningId));
            int seatsLeft = seatService.getAvailableSeatCount(screeningId);

            visible.add(new CustomerContext.ScreeningItem(
                    screeningId,
                    screening.getMovieId(),
                    movie.title(),
                    screening.getShowDateTime(),
                    screening.getFormattedDateTime(),
                    screening.getCinemaHall(),
                    screening.getPrice(),
                    seatsLeft,
                    screening.getStatus(),
                    reservedSeats
            ));
        }

        if (visible.size() == 1 && visible.get(0).seatsLeft() > 0) {
            chosenScreening = visible.get(0);
        } else {
            chosenScreening = null;
        }

        renderShowtimes(visible);
    }

    private void renderShowtimes(List<CustomerContext.ScreeningItem> items) {
        showtimeListPanel.removeAll();

        if (items.isEmpty()) {
            showtimeListPanel.add(new JLabel("No upcoming approved showtimes available."));
            continueButton.setEnabled(false);
        } else {
            for (CustomerContext.ScreeningItem item : items) {
                boolean soldOut = item.seatsLeft() <= 0;
                boolean isSelected = chosenScreening != null && chosenScreening.screeningId().equals(item.screeningId());

                JPanel row = new JPanel(new BorderLayout(10, 0));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
                row.setBackground(soldOut ? new Color(0xF3, 0xF4, 0xF6)
                        : isSelected ? new Color(0xEE, 0xF2, 0xFF) : Theme.CARD);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(isSelected ? INDIGO : BORDER_GRAY, isSelected ? 2 : 1, true),
                        BorderFactory.createEmptyBorder(10, 12, 10, 12)
                ));

                String statusText = soldOut ? "Sold Out" : item.seatsLeft() + " seats left";
                JLabel label = new JLabel((isSelected ? "✓  " : "")
                        + item.displayDateTime() + " | " + item.cinemaHall()
                        + " | ₱" + (int) item.price() + " | " + statusText
                        + " (" + item.screeningId() + ")");
                label.setFont(new Font("SansSerif", Font.BOLD, 12));
                label.setForeground(soldOut ? new Color(0x9C, 0xA3, 0xAF) : new Color(0x11, 0x18, 0x27));

                row.add(label, BorderLayout.CENTER);

                if (!soldOut) {
                    JButton pickBtn = new JButton(isSelected ? "Selected" : "Select");
                    if (isSelected) {
                        Theme.stylePrimaryButton(pickBtn);
                    } else {
                        Theme.styleSecondaryButton(pickBtn);
                    }
                    pickBtn.addActionListener(e -> {
                        chosenScreening = item;
                        renderShowtimes(items);
                    });
                    row.add(pickBtn, BorderLayout.EAST);
                }

                showtimeListPanel.add(row);
                showtimeListPanel.add(Box.createVerticalStrut(8));
            }
            continueButton.setEnabled(chosenScreening != null && chosenScreening.seatsLeft() > 0);
        }

        showtimeListPanel.revalidate();
        showtimeListPanel.repaint();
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