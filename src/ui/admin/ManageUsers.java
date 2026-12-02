package ui.admin;

import model.EventOrganizer;
import model.User;
import service.AuthService;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ManageUsers {
    private JPanel mainPanel;
    private JScrollPane cardsScrollPane;
    private JPanel cardsPanel;

    private final Runnable onBack;
    private List<User> users;

    public ManageUsers(Runnable onBack) {
        this.onBack = onBack;
        buildUi();
        loadAndRenderUsers();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void buildUi() {
        mainPanel.removeAll();
        mainPanel.setLayout(new BorderLayout(0, 14));
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        mainPanel.setPreferredSize(new Dimension(900, 600));

        JButton backButton = new JButton("← Dashboard");
        Theme.styleSecondaryButton(backButton);
        backButton.addActionListener(e -> {
            if (onBack != null) {
                onBack.run();
            }
        });

        JLabel title = new JLabel("Manage Users");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);

        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setOpaque(false);
        header.add(backButton, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);

        cardsPanel.removeAll();
        cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));
        cardsPanel.setBackground(Theme.BACKGROUND);

        cardsScrollPane.setViewportView(cardsPanel);
        cardsScrollPane.setBorder(BorderFactory.createEmptyBorder());
        cardsScrollPane.getViewport().setBackground(Theme.BACKGROUND);
        cardsScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(cardsScrollPane, BorderLayout.CENTER);
    }

    private JPanel createBanner(JLabel message) {
        message.setFont(Theme.BODY);
        message.setForeground(Theme.WARNING.darker());

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(tintTowardWhite(Theme.WARNING));
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNING),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        banner.add(message, BorderLayout.CENTER);
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        return banner;
    }

    private void loadAndRenderUsers() {
        users = AuthService.loadUsers();
        cardsPanel.removeAll();

        if (users.isEmpty()) {
            JLabel emptyLabel = new JLabel("No users found.");
            emptyLabel.setFont(Theme.BODY);
            emptyLabel.setForeground(Theme.MUTED);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(16, 4, 16, 4));
            cardsPanel.add(emptyLabel);
        } else {
            for (int i = 0; i < users.size(); i++) {
                cardsPanel.add(createUserCard(users.get(i), i));
                cardsPanel.add(Box.createVerticalStrut(12));
            }
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createUserCard(User user, int index) {
        JPanel card = new JPanel(new BorderLayout(14, 0));
        card.setBackground(Theme.CARD);
        card.putClientProperty("FlatLaf.style", "arc: 16");
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BACKGROUND.darker()),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        card.setPreferredSize(new Dimension(840, 90));
        card.setMinimumSize(new Dimension(0, 90));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel avatarWrap = new JPanel(new GridBagLayout());
        avatarWrap.setOpaque(false);
        avatarWrap.setPreferredSize(new Dimension(64, 64));
        avatarWrap.setMinimumSize(new Dimension(64, 64));
        avatarWrap.setMaximumSize(new Dimension(64, 64));

        JLabel avatar = new JLabel(getInitials(user), SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(getAvatarColor(user));
        avatar.setForeground(Color.WHITE);
        avatar.setFont(Theme.HEADING);
        avatar.putClientProperty("FlatLaf.style", "arc: 999");
        avatar.setPreferredSize(new Dimension(54, 54));
        avatar.setMinimumSize(new Dimension(54, 54));
        avatar.setMaximumSize(new Dimension(54, 54));
        avatarWrap.add(avatar);

        JLabel name = new JLabel(user.getFullName());
        name.setFont(Theme.HEADING);
        name.setForeground(Theme.TEXT);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);


        String birthdateText = user.getBirthdate() == null
                ? "Birthdate not set"
                : "Birthdate " + user.getBirthdate().format(DateTimeFormatter.ISO_LOCAL_DATE)
                + " · Age " + user.getAge();

        JLabel details = new JLabel(user.getEmail() + " · " + birthdateText);
        details.setFont(Theme.BODY);
        details.setForeground(Theme.MUTED);
        details.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(name);
        info.add(Box.createVerticalStrut(4));
        info.add(details);

        JPanel badgesAndEdit = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        badgesAndEdit.setOpaque(false);
        badgesAndEdit.add(createBadge(getRoleName(user), Theme.PRIMARY));
        badgesAndEdit.add(createBadge(user.getStatus(), statusColor(user.getStatus())));

        JButton editButton = new JButton("Edit");
        Theme.stylePrimaryButton(editButton);
        editButton.addActionListener(e -> editUser(index));
        badgesAndEdit.add(editButton);

        JPanel infoCenter = new JPanel(new GridBagLayout());
        infoCenter.setOpaque(false);

        GridBagConstraints infoConstraints = new GridBagConstraints();
        infoConstraints.gridx = 0;
        infoConstraints.gridy = 0;
        infoConstraints.weightx = 1.0;
        infoConstraints.weighty = 1.0;
        infoConstraints.fill = GridBagConstraints.HORIZONTAL;
        infoConstraints.anchor = GridBagConstraints.WEST;
        infoCenter.add(info, infoConstraints);

        JPanel actionsCenter = new JPanel(new GridBagLayout());
        actionsCenter.setOpaque(false);

        GridBagConstraints actionsConstraints = new GridBagConstraints();
        actionsConstraints.gridx = 0;
        actionsConstraints.gridy = 0;
        actionsConstraints.weighty = 1.0;
        actionsConstraints.anchor = GridBagConstraints.CENTER;
        actionsCenter.add(badgesAndEdit, actionsConstraints);

        card.add(avatarWrap, BorderLayout.WEST);
        card.add(infoCenter, BorderLayout.CENTER);
        card.add(actionsCenter, BorderLayout.EAST);
        return card;
    }

    private JLabel createBadge(String text, Color baseColor) {
        JLabel badge = new JLabel(text, SwingConstants.CENTER);
        badge.setFont(Theme.BODY.deriveFont(Font.BOLD));
        badge.setForeground(baseColor.darker());
        badge.setOpaque(true);
        badge.setBackground(tintTowardWhite(baseColor));
        badge.putClientProperty("FlatLaf.style", "arc: 999");
        badge.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        return badge;
    }

    private void editUser(int index) {
        Window window = SwingUtilities.getWindowAncestor(mainPanel);
        EditUserDialog dialog = new EditUserDialog(window, users, index);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            loadAndRenderUsers();
        }
    }

    private String getRoleName(User user) {
        if (user instanceof EventOrganizer) {
            return "Organizer";
        }
        return user.getClass().getSimpleName();
    }

    private Color statusColor(String status) {
        return "Active".equalsIgnoreCase(status)
                ? Theme.SUCCESS
                : Theme.DANGER;
    }

    private Color getAvatarColor(User user) {
        if (user instanceof EventOrganizer) {
            return Theme.WARNING;
        }
        if ("Admin".equals(user.getClass().getSimpleName())) {
            return Theme.SUCCESS;
        }
        return Theme.PRIMARY;
    }

    private String getInitials(User user) {
        String first = user.getFirstName() == null || user.getFirstName().isBlank()
                ? ""
                : user.getFirstName().substring(0, 1);

        String last = user.getLastName() == null || user.getLastName().isBlank()
                ? ""
                : user.getLastName().substring(0, 1);

        return (first + last).toUpperCase();
    }

    private Color tintTowardWhite(Color color) {
        double amount = 0.86;
        return new Color(
                (int) (color.getRed() * (1 - amount) + 255 * amount),
                (int) (color.getGreen() * (1 - amount) + 255 * amount),
                (int) (color.getBlue() * (1 - amount) + 255 * amount)
        );
    }
}