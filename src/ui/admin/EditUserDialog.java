package ui.admin;

import model.Admin;
import model.Customer;
import model.EventOrganizer;
import model.User;
import service.AuthService;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class EditUserDialog extends JDialog {
    private JPanel contentPane;
    private JButton buttonOK;
    private JButton buttonCancel;
    private JLabel firstNameLabel;
    private JLabel lastNameLabel;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JLabel emailLabel;
    private JLabel birthdateLabel;
    private JTextField emailField;
    private JTextField birthdateField;
    private JLabel roleLabel;
    private JLabel statusLabel;
    private JComboBox roleCombo;
    private JComboBox statusCombo;
    private JLabel resetTitleLabel;
    private JPasswordField tempPassField;
    private JButton resetBtn;
    private JPanel resetRowPanel;

    private final List<User> users;
    private final int userIndex;
    private final User originalUser;
    private boolean resetPasswordRequested;
    private boolean saved;

    public EditUserDialog(Window owner, List<User> users, int userIndex) {
        super(owner, "Edit User", Dialog.ModalityType.APPLICATION_MODAL);
        this.users = users;
        this.userIndex = userIndex;
        this.originalUser = users.get(userIndex);

        setContentPane(contentPane);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        populateFields();
        wireActions();

        pack();
        setLocationRelativeTo(owner);
    }

    private void populateFields() {
        firstNameField.setText(originalUser.getFirstName());
        lastNameField.setText(originalUser.getLastName());
        emailField.setText(originalUser.getEmail());

        LocalDate birthdate = originalUser.getBirthdate();
        birthdateField.setText(
                birthdate == null ? "" : birthdate.format(DateTimeFormatter.ofPattern("MM/dd/yyyy"))
        );

        roleCombo.removeAllItems();
        roleCombo.addItem("Customer");
        roleCombo.addItem("Organizer");
        roleCombo.addItem("Admin");
        roleCombo.setSelectedItem(getRoleName(originalUser));

        statusCombo.removeAllItems();
        statusCombo.addItem("Active");
        statusCombo.addItem("Inactive");
        statusCombo.setSelectedItem(originalUser.getStatus());

        tempPassField.setText("");

        Theme.stylePrimaryButton(buttonOK);
        Theme.styleSecondaryButton(buttonCancel);
        Theme.styleSecondaryButton(resetBtn);

        buttonOK.setText("Save User");
        resetBtn.setText("Use New Password");
    }

    private void wireActions() {
        buttonOK.addActionListener(e -> saveUser());
        buttonCancel.addActionListener(e -> dispose());

        resetBtn.addActionListener(e -> {
            char[] password = tempPassField.getPassword();

            if (password.length == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Enter a temporary password first.",
                        "Password Required",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (password.length < AuthService.MIN_PASSWORD_LENGTH) {
                JOptionPane.showMessageDialog(
                        this,
                        "Temporary password must be at least "
                                + AuthService.MIN_PASSWORD_LENGTH
                                + " characters.",
                        "Password Required",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }



            resetPasswordRequested = true;
            JOptionPane.showMessageDialog(
                    this,
                    "The password will be reset when you save the user.",
                    "Password Reset",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }

    private void saveUser() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String status = String.valueOf(statusCombo.getSelectedItem());
        String role = String.valueOf(roleCombo.getSelectedItem());

        if (firstName.isBlank() || lastName.isBlank() || email.isBlank()) {
            showError("First name, last name, and email are required.");
            return;
        }

        for (User user : users) {
            if (!user.getUserId().equals(originalUser.getUserId())
                    && user.getEmail() != null
                    && user.getEmail().equalsIgnoreCase(email)) {
                showError("Another account already uses this email.");
                return;
            }
        }

        LocalDate birthdate;
        try {
            birthdate = parseBirthdate(birthdateField.getText().trim());
        } catch (DateTimeParseException ex) {
            showError("Enter the birthdate as MM/DD/YYYY or YYYY-MM-DD.");
            return;
        }

        String passwordHash = originalUser.getPasswordHash();
        if (resetPasswordRequested) {
            char[] password = tempPassField.getPassword();
            if (password.length < AuthService.MIN_PASSWORD_LENGTH) {
                showError(password.length == 0
                        ? "Enter a temporary password."
                        : "Temporary password must be at least "
                        + AuthService.MIN_PASSWORD_LENGTH
                        + " characters.");
                return;
            }
            passwordHash = AuthService.hashPassword(new String(password));
        }

        User currentUser = AuthService.getCurrentUser();
        if (currentUser != null
                && currentUser.getUserId().equals(originalUser.getUserId())
                && !"Active".equalsIgnoreCase(status)) {
            showError("You cannot deactivate your own account.");
            return;
        }

        User updatedUser = createUser(
                role,
                originalUser.getUserId(),
                firstName,
                lastName,
                email,
                passwordHash,
                birthdate,
                status
        );

        List<User> updatedUsers = new ArrayList<>(users);
        updatedUsers.set(userIndex, updatedUser);

        try {
            AuthService.saveUsers(updatedUsers);
            users.clear();
            users.addAll(updatedUsers);
            saved = true;
            dispose();
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private User createUser(
            String role,
            String userId,
            String firstName,
            String lastName,
            String email,
            String passwordHash,
            LocalDate birthdate,
            String status
    ) {
        return switch (role) {
            case "Admin" -> new Admin(
                    userId, firstName, lastName, email, passwordHash, birthdate, status
            );
            case "Organizer" -> new EventOrganizer(
                    userId, firstName, lastName, email, passwordHash, birthdate, status
            );
            default -> new Customer(
                    userId, firstName, lastName, email, passwordHash, birthdate, status
            );
        };
    }

    private LocalDate parseBirthdate(String value) {
        if (value.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ignored) {
            return LocalDate.parse(
                    value,
                    DateTimeFormatter.ofPattern("M/d/yyyy")
            );
        }
    }

    private String getRoleName(User user) {
        if (user instanceof EventOrganizer) {
            return "Organizer";
        }
        return user.getClass().getSimpleName();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Could Not Save User",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public boolean isSaved() {
        return saved;
    }

    public JPanel getMainPanel() {
        return contentPane;
    }
}