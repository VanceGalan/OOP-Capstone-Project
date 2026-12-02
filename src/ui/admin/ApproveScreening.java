package ui.admin;

import model.Movie;
import model.Screening;
import model.User;
import service.AuthService;
import service.MovieService;
import service.ScreeningService;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ApproveScreening {
    // Keep the fields bound in ApproveScreening.form.
    private JPanel mainPanel;
    private JScrollPane cardsScrollPane;
    private JPanel cardsPanel;
    private JPanel card1Panel;
    private JLabel avatar1Label;
    private JPanel info1Panel;
    private JLabel title1Label;
    private JLabel subtitle1Label;
    private JLabel hall1Label;
    private JPanel buttons1Panel;
    private JButton approve1Btn;
    private JButton reject1Btn;
    private JPanel card2Panel;
    private JLabel avatar2Label;
    private JLabel title2Label;
    private JLabel subtitle2Label;
    private JLabel hall2Label;
    private JPanel buttons2Panel;
    private JButton approve2Btn;
    private JButton reject2Btn;
    private JPanel info2Panel;

    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final Runnable onBack;
    private final Runnable onScreeningsChanged;

    public ApproveScreening(
            MovieService movieService,
            ScreeningService screeningService,
            Runnable onBack,
            Runnable onScreeningsChanged
    ) {
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.onBack = onBack;
        this.onScreeningsChanged = onScreeningsChanged;

        buildUi();
        renderPendingScreenings();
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

        JLabel title = new JLabel("Approve Screenings");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.add(backButton, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);

        JLabel calloutText = new JLabel(
                "Review screening details before making them available to customers."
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

        cardsPanel.removeAll();
        cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));
        cardsPanel.setBackground(Theme.BACKGROUND);

        cardsScrollPane.setViewportView(cardsPanel);
        cardsScrollPane.setBorder(BorderFactory.createEmptyBorder());
        cardsScrollPane.getViewport().setBackground(Theme.BACKGROUND);
        cardsScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(callout, BorderLayout.NORTH);
        content.add(cardsScrollPane, BorderLayout.CENTER);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(content, BorderLayout.CENTER);
    }

    private void renderPendingScreenings() {
        cardsPanel.removeAll();

        List<Screening> pending = screeningService.getPendingScreenings();

        if (pending.isEmpty()) {
            JLabel emptyLabel = new JLabel("There are no pending screenings.");
            emptyLabel.setFont(Theme.BODY);
            emptyLabel.setForeground(Theme.MUTED);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(16, 4, 16, 4));
            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            cardsPanel.add(emptyLabel);
        } else {
            for (Screening screening : pending) {
                cardsPanel.add(createScreeningCard(screening));
                cardsPanel.add(Box.createVerticalStrut(10));
            }
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createScreeningCard(Screening screening) {
        Movie movie = movieService.getMovieById(screening.getMovieId());

        String movieTitle = movie == null
                ? "Movie unavailable"
                : movie.getTitle();

        String organizerName = findOrganizerName(screening.getOrganizerId());

        String movieDetails = movie == null
                ? organizerName + " · Organizer"
                : organizerName + " · Organizer · "
                + movie.getGenre() + " · "
                + movie.getDurationMins() + " min";

        JPanel card = new JPanel(new BorderLayout(16, 0));
        card.setBackground(Theme.CARD);
        card.putClientProperty("FlatLaf.style", "arc: 16");
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BACKGROUND.darker()),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        card.setPreferredSize(new Dimension(840, 112));
        card.setMinimumSize(new Dimension(0, 112));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // The wrapper fills the card's west area; GridBagLayout keeps the avatar square.
        JPanel avatarWrap = new JPanel(new GridBagLayout());
        avatarWrap.setOpaque(false);
        avatarWrap.setPreferredSize(new Dimension(76, 76));
        avatarWrap.setMinimumSize(new Dimension(76, 76));
        avatarWrap.setMaximumSize(new Dimension(76, 76));

        JLabel avatar = new JLabel(initials(organizerName), SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(Theme.WARNING);
        avatar.setForeground(Color.WHITE);
        avatar.setFont(Theme.HEADING);
        avatar.putClientProperty("FlatLaf.style", "arc: 999");
        avatar.setPreferredSize(new Dimension(64, 64));
        avatar.setMinimumSize(new Dimension(64, 64));
        avatar.setMaximumSize(new Dimension(64, 64));
        avatarWrap.add(avatar);

        JLabel movieTitleLabel = new JLabel(movieTitle);
        movieTitleLabel.setFont(Theme.HEADING);
        movieTitleLabel.setForeground(Theme.TEXT);
        movieTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel detailsLabel = new JLabel(movieDetails);
        detailsLabel.setFont(Theme.BODY);
        detailsLabel.setForeground(Theme.MUTED);
        detailsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String hall = screening.getCinemaHall() == null
                ? "Hall unavailable"
                : screening.getCinemaHall();

        String showtime = screening.getShowDateTime() == null
                ? "Showtime unavailable"
                : screening.getShowDateTime().format(
                DateTimeFormatter.ofPattern("EEE, MMM d, yyyy • h:mm a")
        );

        JLabel hallTimeLabel = new JLabel(hall + " · " + showtime);
        hallTimeLabel.setFont(Theme.BODY.deriveFont(Font.BOLD));
        hallTimeLabel.setForeground(Theme.PRIMARY);
        hallTimeLabel.setOpaque(true);
        hallTimeLabel.setBackground(tintTowardWhite(Theme.PRIMARY));
        hallTimeLabel.putClientProperty("FlatLaf.style", "arc: 999");
        hallTimeLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JPanel hallTimeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        hallTimeRow.setOpaque(false);
        hallTimeRow.add(hallTimeLabel);
        hallTimeRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.add(movieTitleLabel);
        details.add(Box.createVerticalStrut(4));
        details.add(detailsLabel);
        details.add(Box.createVerticalStrut(7));
        details.add(hallTimeRow);

        JButton approveButton = new JButton("Approve");
        approveButton.setFont(Theme.BODY.deriveFont(Font.BOLD));
        approveButton.setBackground(Theme.SUCCESS);
        approveButton.setForeground(Color.WHITE);
        approveButton.setFocusPainted(false);
        approveButton.setBorderPainted(false);
        approveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        approveButton.addActionListener(e -> approve(screening));

        JButton rejectButton = new JButton("Reject");
        Theme.styleSecondaryButton(rejectButton);
        rejectButton.setForeground(Theme.DANGER);
        rejectButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.DANGER),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        rejectButton.addActionListener(e -> reject(screening));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(approveButton);
        buttons.add(rejectButton);

        card.add(avatarWrap, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.EAST);

        return card;
    }

    private void approve(Screening screening) {
        try {
            if (!screeningService.approveScreening(screening.getScreeningId())) {
                throw new IllegalArgumentException("Screening not found.");
            }

            renderPendingScreenings();
            notifyScreeningsChanged();
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void reject(Screening screening) {
        String reason = JOptionPane.showInputDialog(
                mainPanel,
                "Enter a reason for rejecting this screening:",
                "Reject Screening",
                JOptionPane.QUESTION_MESSAGE
        );

        if (reason == null) {
            return;
        }

        try {
            if (!screeningService.rejectScreening(
                    screening.getScreeningId(),
                    reason
            )) {
                throw new IllegalArgumentException("Screening not found.");
            }

            renderPendingScreenings();
            notifyScreeningsChanged();
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private String findOrganizerName(String organizerId) {
        if (organizerId == null || organizerId.isBlank()) {
            return "Organizer";
        }

        for (User user : AuthService.loadUsers()) {
            if (organizerId.equals(user.getUserId())) {
                return user.getFullName();
            }
        }

        return "Organizer " + organizerId;
    }

    private String initials(String name) {
        if (name == null || name.isBlank()) {
            return "O";
        }

        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }

        return (parts[0].substring(0, 1)
                + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    private Color tintTowardWhite(Color color) {
        double amount = 0.86;
        return new Color(
                (int) (color.getRed() * (1 - amount) + 255 * amount),
                (int) (color.getGreen() * (1 - amount) + 255 * amount),
                (int) (color.getBlue() * (1 - amount) + 255 * amount)
        );
    }

    private void notifyScreeningsChanged() {
        if (onScreeningsChanged != null) {
            onScreeningsChanged.run();
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                mainPanel,
                message,
                "Screening Action Failed",
                JOptionPane.ERROR_MESSAGE
        );
    }
}