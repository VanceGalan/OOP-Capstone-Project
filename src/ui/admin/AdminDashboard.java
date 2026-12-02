package ui.admin;

import model.Admin;
import service.MovieService;
import service.RefundRequestService;
import service.ScreeningService;
import ui.organizer.OrganizerThemeHelper;
import util.Theme;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard {
    private JPanel mainPanel;
    private JPanel bannerPanel;
    private JLabel greetingLabel;
    private JLabel subtitleLabel;
    private JPanel pillPanel;
    private JLabel pendingPill;
    private JLabel refundPill;
    private JPanel cardsPanel;
    private JPanel card1Panel;
    private JLabel card1IconLabel;
    private JLabel card1TitleLabel;
    private JLabel card1SubtitleLabel;
    private JButton card1OpenButton;
    private JPanel card2Panel;
    private JLabel card2IconLabel;
    private JLabel card2TitleLabel;
    private JLabel card2SubtitleLabel;
    private JButton card2OpenButton;
    private JPanel card3Panel;
    private JLabel card3IconLabel;
    private JLabel card3TitleLabel;
    private JLabel card3SubtitleLabel;
    private JButton card3OpenButton;
    private JButton logoutButton;

    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final RefundRequestService refundRequestService;
    private final Runnable onLogout;

    public AdminDashboard(
            Admin admin,
            MovieService movieService,
            ScreeningService screeningService,
            RefundRequestService refundRequestService,
            Runnable onLogout
    ) {
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.refundRequestService = refundRequestService;
        this.onLogout = onLogout;

        OrganizerThemeHelper.styleSecondaryButton(logoutButton, false);
        logoutButton.setPreferredSize(new Dimension(130, 34));

        styleActionButton(card1OpenButton);
        styleActionButton(card2OpenButton);
        styleActionButton(card3OpenButton);

        String firstName = admin.getFirstName();
        greetingLabel.setText(
                firstName == null || firstName.isBlank()
                        ? "Admin Dashboard 🛡"
                        : "Good morning, " + firstName + " 🛡"
        );

        refreshSummary();

        card1OpenButton.addActionListener(e -> openApproveScreening());
        card2OpenButton.addActionListener(e -> openRefundScreen());
        card3OpenButton.addActionListener(e -> openManageUsers());

        logoutButton.addActionListener(e -> {
            if (this.onLogout != null) {
                this.onLogout.run();
            }
        });
    }

    private void styleActionButton(JButton button) {
        button.setBackground(Theme.CARD);
        button.setForeground(Theme.PRIMARY);
        button.setFont(Theme.BODY.deriveFont(Font.BOLD));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.putClientProperty(
                "FlatLaf.style",
                "arc: 8; hoverBackground: "
                        + OrganizerThemeHelper.toHex(
                                OrganizerThemeHelper.tint(Theme.PRIMARY, 0.94)
                        )
        );
    }

    private void refreshSummary() {
        int pendingScreenings = screeningService.getPendingCount();
        pendingPill.setText(pendingScreenings + " pending");

        int pendingRefunds = refundRequestService.getPendingRequestCount();
        refundPill.setText(
                pendingRefunds
                        + (pendingRefunds == 1 ? " refund" : " refunds")
        );
    }

    private void openRefundScreen() {
        Window window = SwingUtilities.getWindowAncestor(mainPanel);
        if (!(window instanceof JFrame frame)) {
            return;
        }

        Refund refundScreen = new Refund(
                refundRequestService,
                movieService,
                screeningService,
                () -> showScreen(
                        frame,
                        mainPanel,
                        "Movie Ticket Booking System - Admin Dashboard"
                ),
                this::refreshSummary
        );

        showScreen(
                frame,
                refundScreen.getMainPanel(),
                "Movie Ticket Booking System - Refund"
        );
    }

    private void showScreen(JFrame frame, JPanel panel, String title) {
        frame.setTitle(title);
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }

    private void openApproveScreening() {
        Window window = SwingUtilities.getWindowAncestor(mainPanel);
        if (!(window instanceof JFrame frame)) {
            return;
        }

        ApproveScreening approvalScreen = new ApproveScreening(
                movieService,
                screeningService,
                () -> showScreen(
                        frame,
                        mainPanel,
                        "Movie Ticket Booking System - Admin Dashboard"
                ),
                this::refreshSummary
        );

        showScreen(
                frame,
                approvalScreen.getMainPanel(),
                "Movie Ticket Booking System - Approve Screening"
        );
    }

    private void openManageUsers() {
        Window window = SwingUtilities.getWindowAncestor(mainPanel);
        if (!(window instanceof JFrame frame)) {
            return;
        }

        ManageUsers manageUsersScreen = new ManageUsers(
                () -> showScreen(
                        frame,
                        mainPanel,
                        "Movie Ticket Booking System - Admin Dashboard"
                )
        );

        showScreen(
                frame,
                manageUsersScreen.getMainPanel(),
                "Movie Ticket Booking System - Manage Users"
        );
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}