package ui.admin;

import javax.swing.*;
import model.Admin;
import service.RefundRequestService;
import service.ScreeningService;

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

    public AdminDashboard(
            Admin admin,
            ScreeningService screeningService,
            RefundRequestService refundRequestService,
            Runnable onLogout
    ) {
        String firstName = admin.getFirstName();
        greetingLabel.setText(
                firstName == null || firstName.isBlank()
                        ? "Admin Dashboard 🛡"
                        : "Good morning, " + firstName + " 🛡"
        );

        int pendingScreenings = screeningService.getPendingCount();
        pendingPill.setText(pendingScreenings + " pending");

        int pendingRefunds = refundRequestService.getPendingRequestCount();
        refundPill.setText(pendingRefunds + " refunds");

        logoutButton.addActionListener(e -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}
