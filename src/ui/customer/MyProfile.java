package ui.customer;

import model.User;
import service.AuthService;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.Month;
import java.time.Period;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class MyProfile {
    private static final int WINDOW_WIDTH = 900;
    private static final int WINDOW_HEIGHT = 600;

    private JPanel secPanel, profilePanel, editProfilePanel, changeEmailPanel, changePassPanel, mainPanel;
    private JLabel nameLbl, detailsLbl, editProfileLbl, lastNameLbl, ageLbl, birthdateLbl, firstNameLbl;
    private JLabel changeLbl, newEmailLbl, newPassLbl, confirmPassLbl, oldPassLbl, updatedBdayLbl, updatedAgeLbl;
    private JTextField firstNameField, lastNameField, ageField, newEmailField;
    private JPasswordField oldPassField, newPassField, confirmPassField;
    private JButton saveProfileBtn, saveEmailBtn, savePassBtn, backButton, editProfileBtn, editEmailBtn, editPassBtn;
    private JComboBox<String> yearCombo, dayCombo, monthCombo;

    private final CustomerContext context;

    public MyProfile() {
        this(null);
    }

    public MyProfile(CustomerContext context) {
        this.context = context;
        Theme.applyTheme();
        applyStyles();
        initCombos();
        loadUserData();
        bindEvents();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void applyStyles() {
        profilePanel.setBackground(Theme.PRIMARY);
        for (JLabel lbl : List.of(nameLbl, detailsLbl, updatedBdayLbl, updatedAgeLbl)) {
            lbl.setFont(Theme.HEADING);
            lbl.setForeground(Color.WHITE);
        }
        for (JPanel p : List.of(profilePanel, editProfilePanel, changeEmailPanel, changePassPanel)) {
            if (p != profilePanel) p.setBackground(Theme.CARD);
            p.putClientProperty("FlatLaf.style", "arc: 16; border: 1,1,1,1,#E2E8F0,1,16");
        }
        nameLbl.setFont(Theme.HEADING);
        nameLbl.setForeground(Color.WHITE);
        detailsLbl.setFont(Theme.HEADING);
        detailsLbl.setForeground(Color.WHITE);
        updatedAgeLbl.setFont(Theme.HEADING);
        updatedAgeLbl.setForeground(Color.WHITE);
        updatedBdayLbl.setFont(Theme.HEADING);
        updatedBdayLbl.setForeground(Color.WHITE);

        profilePanel.putClientProperty("FlatLaf.style", "arc: 16; border: 1,1,1,1,#E2E8F0,1,16");
        editProfilePanel.setBackground(Theme.CARD);
        editProfilePanel.putClientProperty("FlatLaf.style", "arc: 16; border: 1,1,1,1,#E2E8F0,1,16");

        changeEmailPanel.setBackground(Theme.CARD);
        changeEmailPanel.putClientProperty("FlatLaf.style", "arc: 16; border: 1,1,1,1,#E2E8F0,1,16");

        changePassPanel.setBackground(Theme.CARD);
        changePassPanel.putClientProperty("FlatLaf.style", "arc: 16; border: 1,1,1,1,#E2E8F0,1,16");
        backButton.setText("← Dashboard");
        editProfileBtn.setText("Edit Profile");
        editEmailBtn.setText("Edit Email");
        editPassBtn.setText("Edit Password");

        for (JButton b : List.of(editProfileBtn, editEmailBtn, editPassBtn, saveProfileBtn, saveEmailBtn, savePassBtn)) {
            Theme.stylePrimaryButton(b);
            b.putClientProperty("FlatLaf.style", "arc: 999");
        }
        setPanelEnabled(editProfilePanel, false);
        setPanelEnabled(changeEmailPanel, false);
        setPanelEnabled(changePassPanel, false);
    }

    private void setPanelEnabled(Container c, boolean enabled) {
        c.setEnabled(enabled);
        for (Component comp : c.getComponents()) {
            comp.setEnabled(enabled);
            if (comp instanceof Container child) setPanelEnabled(child, enabled);
        }
    }

    private void initCombos() {
        monthCombo.addItem("Month");
        for (Month m : Month.values()) {
            monthCombo.addItem(m.getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
        }
        yearCombo.addItem("Year");
        for (int y = LocalDate.now().getYear(); y >= 1920; y--) {
            yearCombo.addItem(String.valueOf(y));
        }
        refreshDays();

        monthCombo.addActionListener(e -> { refreshDays(); syncAgeFromDate(); });
        yearCombo.addActionListener(e -> { refreshDays(); syncAgeFromDate(); });
        dayCombo.addActionListener(e -> syncAgeFromDate());
    }

    private void refreshDays() {
        String prevDay = dayCombo.getSelectedItem() != null ? dayCombo.getSelectedItem().toString() : "Day";
        int maxDays = 31;
        if (monthCombo.getSelectedIndex() > 0) {
            int year = yearCombo.getSelectedIndex() > 0
                    ? Integer.parseInt(yearCombo.getSelectedItem().toString()) : 2000;
            maxDays = YearMonth.of(year, monthCombo.getSelectedIndex()).lengthOfMonth();
        }
        dayCombo.removeAllItems();
        dayCombo.addItem("Day");
        for (int d = 1; d <= maxDays; d++) dayCombo.addItem(String.valueOf(d));
        if (!prevDay.equals("Day") && Integer.parseInt(prevDay) <= maxDays) {
            dayCombo.setSelectedItem(prevDay);
        }
    }

    private void setDateCombos(LocalDate date) {
        if (date == null) {
            monthCombo.setSelectedIndex(0);
            yearCombo.setSelectedIndex(0);
            dayCombo.setSelectedIndex(0);
            return;
        }
        monthCombo.setSelectedIndex(date.getMonthValue());
        yearCombo.setSelectedItem(String.valueOf(date.getYear()));
        refreshDays();
        dayCombo.setSelectedItem(String.valueOf(date.getDayOfMonth()));
    }

    private LocalDate getDateFromCombos() {
        int m = monthCombo.getSelectedIndex(), d = dayCombo.getSelectedIndex(), y = yearCombo.getSelectedIndex();
        if (m <= 0 && d <= 0 && y <= 0) return null;
        if (m <= 0 || d <= 0 || y <= 0) {
            throw new IllegalArgumentException("Select Month, Day, and Year.");
        }
        return LocalDate.of(Integer.parseInt(yearCombo.getSelectedItem().toString()), m, Integer.parseInt(dayCombo.getSelectedItem().toString()));
    }

    private void syncAgeFromDate() {
        try {
            LocalDate bday = getDateFromCombos();
            if (bday != null && !bday.isAfter(LocalDate.now())) {
                ageField.setText(String.valueOf(Period.between(bday, LocalDate.now()).getYears()));
            }
        } catch (IllegalArgumentException ignored) {}
    }

    private User currentUserRecord(List<User> users) {
        String id = (context != null && context.getCustomerId() != null && !context.getCustomerId().isBlank())
                ? context.getCustomerId().trim()
                : (AuthService.getCurrentUser() != null ? AuthService.getCurrentUser().getUserId() : null);
        if (id == null) return null;
        return users.stream().filter(u -> id.equals(u.getUserId())).findFirst().orElse(null);
    }

    private void loadUserData() {
        User u = currentUserRecord(AuthService.loadUsers());
        if (u == null) return;

        String fullName = (u.getFirstName() + " " + u.getLastName()).trim();
        nameLbl.setText(fullName);
        detailsLbl.setText("Customer ID: " + u.getUserId());
        firstNameField.setText(u.getFirstName());
        lastNameField.setText(u.getLastName());
        newEmailField.setText(u.getEmail());

        LocalDate bday = u.getBirthdate();
        setDateCombos(bday);
        if (bday != null) {
            int age = Period.between(bday, LocalDate.now()).getYears();
            ageField.setText(String.valueOf(age));
            updatedBdayLbl.setText("Birthdate: " + bday);
            updatedAgeLbl.setText("Age: " + age);
        } else {
            updatedBdayLbl.setText("Birthdate: N/A");
            updatedAgeLbl.setText("Age: N/A");
        }

        if (context != null) {
            context.setCustomerName(fullName);
            context.setEmail(u.getEmail());
            context.setBirthdate(bday);
        }
    }

    private void bindEvents() {
        backButton.addActionListener(e -> returnToDashboard());
        editProfileBtn.addActionListener(e -> setPanelEnabled(editProfilePanel, true));
        editEmailBtn.addActionListener(e -> setPanelEnabled(changeEmailPanel, true));
        editPassBtn.addActionListener(e -> setPanelEnabled(changePassPanel, true));

        saveProfileBtn.addActionListener(e -> {
            String first = firstNameField.getText().trim(), last = lastNameField.getText().trim();
            String ageText = ageField.getText().trim();
            if (first.isEmpty() || last.isEmpty()) {
                showError("First name and last name are required.");
                return;
            }
            LocalDate bday;
            try {
                bday = getDateFromCombos();
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
                return;
            }
            Integer age = null;
            if (!ageText.isEmpty()) {
                try {
                    age = Integer.parseInt(ageText);
                    if (age <= 0) { showError("Age must be positive."); return; }
                } catch (NumberFormatException ex) {
                    showError("Enter a valid numeric age.");
                    return;
                }
            }
            if (bday == null && age != null) {
                bday = LocalDate.now().minusYears(age);
                setDateCombos(bday);
            }
            if (bday != null && bday.isAfter(LocalDate.now())) {
                showError("Birthdate cannot be in the future.");
                return;
            }

            List<User> users = AuthService.loadUsers();
            User u = currentUserRecord(users);
            if (u == null) { showError("User not found in users.txt."); return; }

            u.setFirstName(first);
            u.setLastName(last);
            u.setBirthdate(bday);
            AuthService.saveUsers(users);
            AuthService.refreshCurrentUser(u);


            String fullName = first + " " + last;
            if (context != null) { context.setCustomerName(fullName); context.setBirthdate(bday); }
            int shownAge = bday != null ? Period.between(bday, LocalDate.now()).getYears() : (age != null ? age : 0);

            nameLbl.setText(fullName);
            updatedBdayLbl.setText("Birthdate: " + (bday != null ? bday : "N/A"));
            updatedAgeLbl.setText("Age: " + (shownAge > 0 ? shownAge : "N/A"));
            setPanelEnabled(editProfilePanel, false);
            JOptionPane.showMessageDialog(mainPanel, "Profile updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        saveEmailBtn.addActionListener(e -> {
            String email = newEmailField.getText().trim();
            if (email.isEmpty() || !email.contains("@")) {
                showError("Enter a valid email address.");
                return;
            }
            List<User> users = AuthService.loadUsers();
            User u = currentUserRecord(users);
            if (u == null) { showError("User not found in users.txt."); return; }

            boolean emailInUse = users.stream().anyMatch(existing ->
                    existing != null
                            && !java.util.Objects.equals(
                            existing.getUserId(),
                            u.getUserId()
                    )
                            && existing.getEmail() != null
                            && existing.getEmail().trim().equalsIgnoreCase(email)
            );

            if (emailInUse) {
                showError("An account with this email already exists.");
                return;
            }

            u.setEmail(email);
            AuthService.saveUsers(users);
            AuthService.refreshCurrentUser(u);
            if (context != null) context.setEmail(email);

            setPanelEnabled(changeEmailPanel, false);
            JOptionPane.showMessageDialog(mainPanel, "Email updated to " + email + ".", "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        savePassBtn.addActionListener(e -> {
            String oldP = new String(oldPassField.getPassword());
            String newP = new String(newPassField.getPassword());
            String confP = new String(confirmPassField.getPassword());
            if (oldP.isEmpty() || newP.isEmpty() || confP.isEmpty()) {
                showError("All password fields are required.");
                return;
            }
            if (newP.length() < AuthService.MIN_PASSWORD_LENGTH) {
                showError(
                        "New password must be at least "
                                + AuthService.MIN_PASSWORD_LENGTH
                                + " characters."
                );
                return;
            }
            if (!newP.equals(confP)) {
                showError("New password and confirmation do not match.");
                return;
            }
            List<User> users = AuthService.loadUsers();
            User u = currentUserRecord(users);
            if (u == null) { showError("User not found in users.txt."); return; }
            if (!AuthService.hashPassword(oldP).equals(u.getPasswordHash())) {
                showError("Current password is incorrect.");
                return;
            }

            u.setPasswordHash(AuthService.hashPassword(newP));
            AuthService.saveUsers(users);
            AuthService.refreshCurrentUser(u);
            oldPassField.setText(""); newPassField.setText(""); confirmPassField.setText("");
            setPanelEnabled(changePassPanel, false);
            JOptionPane.showMessageDialog(mainPanel, "Password updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(mainPanel, msg, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    private void returnToDashboard() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
        if (frame == null) return;
        frame.setTitle("Movie Ticket Booking System - Customer Dashboard");
        frame.setContentPane(new CustomerDashboard(context).getMainPanel());
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }
}