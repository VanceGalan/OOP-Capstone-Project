//package ui.customer;
//
//import service.MovieService;
//import service.ScreeningService;
//import util.Theme;
//
//import javax.swing.*;
//
//public class MyProfile {
//    private JPanel secPanel;
//    private JLabel nameLbl;
//    private JLabel detailsLbl;
//    private JPanel profilePanel;
//    private JTextField firstNameField;
//    private JTextField lastNameField;
//    private JTextField birthdateField;
//    private JTextField ageField;
//    private JButton saveProfileBtn;
//    private JLabel editProfileLbl;
//    private JPanel editProfilePanel;
//    private JLabel lastNameLbl;
//    private JLabel ageLbl;
//    private JLabel birthdateLbl;
//    private JLabel firstNameLbl;
//    private JPanel changeEmailPanel;
//    private JTextField textField5;
//    private JButton saveEmailBtn;
//    private JLabel changeLbl;
//    private JLabel newEmailLbl;
//    private JPanel changePassPanel;
//    private JPasswordField oldPassField;
//    private JPasswordField newPassField;
//    private JPasswordField confirmPassField;
//    private JButton savePassBtn;
//    private JLabel newPassLbl;
//    private JLabel confirmPassLbl;
//    private JLabel oldPassLbl;
//    private JButton backButton;
//    private JPanel mainPanel;
//
//    public MyProfile() {
//        Theme.applyTheme();
//
//        profilePanel.setBackground(Theme.PRIMARY);
//        editProfilePanel.setBackground(Theme.CARD);
//        changeEmailPanel.setBackground(Theme.CARD);
//        changePassPanel.setBackground(Theme.CARD);
//
//        Theme.stylePrimaryButton(saveProfileBtn);
//        saveProfileBtn.putClientProperty("FlatLaf.style", "arc: 999");
//        Theme.stylePrimaryButton(saveEmailBtn);
//        saveEmailBtn.putClientProperty("FlatLaf.style", "arc: 999");
//        Theme.stylePrimaryButton(savePassBtn);
//        savePassBtn.putClientProperty("FlatLaf.style", "arc: 999");
//
//        returnToDashboard(saveProfileBtn);
//        returnToDashboard(saveEmailBtn);
//        returnToDashboard(savePassBtn);
//        returnToDashboard(backButton);
//
//    }
//
////    public void returnToDashboard(JButton button) {
////        button.addActionListener(e-> {
////
////            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(secPanel);
////            if (frame == null) {
////                return;
////            }
////            MovieService movieService = new MovieService();
////            ScreeningService screeningService = new ScreeningService();
////
////            frame.setTitle("Movie Ticket Booking System - Browse Movies");
////            frame.setContentPane(dashboard.getMainPanel());
////            frame.pack();
////            frame.setSize(900,600);
////            frame.setLocationRelativeTo(null);
////            frame.revalidate();
////            frame.repaint();
////        });
////    }
//
//    public JPanel getMainPanel() {
//        return mainPanel;
//    }
//
//
//
//////    public static void main(String[] args) {
////        SwingUtilities.invokeLater(()-> {
////            JFrame frame = new JFrame("My Profile");
////            frame.setContentPane(new ui.customer.MyProfile().getMainPanel());
////            frame.setVisible(true);
////            frame.setSize(900,600);
////            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
////            frame.setLocationRelativeTo(null);
////        });
////    }
//}

package ui.customer;

import util.Theme;

import javax.swing.*;
import java.awt.*;

public class MyProfile {
    private static final int WINDOW_WIDTH = 900;
    private static final int WINDOW_HEIGHT = 600;

    private JPanel secPanel;
    private JLabel nameLbl;
    private JLabel detailsLbl;
    private JPanel profilePanel;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField birthdateField;
    private JTextField ageField;
    private JButton saveProfileBtn;
    private JLabel editProfileLbl;
    private JPanel editProfilePanel;
    private JLabel lastNameLbl;
    private JLabel ageLbl;
    private JLabel birthdateLbl;
    private JLabel firstNameLbl;
    private JPanel changeEmailPanel;
    private JTextField newEmailField;
    private JButton saveEmailBtn;
    private JLabel changeLbl;
    private JLabel newEmailLbl;
    private JPanel changePassPanel;
    private JPasswordField oldPassField;
    private JPasswordField newPassField;
    private JPasswordField confirmPassField;
    private JButton savePassBtn;
    private JLabel newPassLbl;
    private JLabel confirmPassLbl;
    private JLabel oldPassLbl;
    private JButton backButton;
    private JPanel mainPanel;
    private JLabel updatedBdayLbl;
    private JLabel updatedAgeLbl;
    private JButton editProfileBtn;
    private JButton editEmailBtn;
    private JButton editPassBtn;

    private final CustomerContext context;

    public MyProfile() {
        this(null);
    }

    public MyProfile(CustomerContext context) {
        this.context = context;
        Theme.applyTheme();

        applyStyles();
        populateInitialInfo();
        bindEvents();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void applyStyles() {
        profilePanel.setBackground(Theme.PRIMARY);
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

        stylePillButton(editProfileBtn);
        stylePillButton(editEmailBtn);
        stylePillButton(editPassBtn);

        stylePillButton(saveProfileBtn);
        stylePillButton(saveEmailBtn);
        stylePillButton(savePassBtn);

        setPanelEnabled(editProfilePanel, false);
        setPanelEnabled(changeEmailPanel, false);
        setPanelEnabled(changePassPanel, false);
    }

    private void setPanelEnabled(Container container, boolean enabled) {
        container.setEnabled(enabled);
        for (Component comp : container.getComponents()) {
            comp.setEnabled(enabled);
            if (comp instanceof Container childContainer) {
                setPanelEnabled(childContainer, enabled);
            }
        }
    }

    private void stylePillButton(JButton button) {
        Theme.stylePrimaryButton(button);
        button.putClientProperty("FlatLaf.style", "arc: 999");
    }

    private void populateInitialInfo() {
        if (context != null && context.getCustomerName() != null) {
            nameLbl.setText(context.getCustomerName());
            detailsLbl.setText("Customer ID: " + context.getCustomerId());
            updatedBdayLbl.setText("Birthdate: " + birthdateField.getText());
            updatedAgeLbl.setText("Age: " + updatedAgeLbl.getText());
        }
    }

    private void bindEvents() {
        backButton.addActionListener(e -> returnToDashboard());

        editProfileBtn.addActionListener(e-> {
            setPanelEnabled(editProfilePanel, true);
        });

        editEmailBtn.addActionListener(e-> {
            setPanelEnabled(changeEmailPanel, true);
        });

        editPassBtn.addActionListener(e-> {
            setPanelEnabled(changePassPanel, true);
        });

        saveProfileBtn.addActionListener(e -> {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String birthdate = birthdateField.getText().trim();
            String ageText = ageField.getText().trim();

//            birthdateCombo.addItem("");
            if (firstName.isEmpty() || lastName.isEmpty()) {
                showError("First name and last name are required.");
                return;
            }

            if (!ageText.isEmpty()) {
                try {
                    int age = Integer.parseInt(ageText);
                    if (age <= 0) {
                        showError("Age must be a positive number.");
                        return;
                    }
                } catch (NumberFormatException ex) {
                    showError("Please enter a valid numeric age.");
                    return;
                }
            }

            nameLbl.setText(firstName + " " + lastName);
            updatedBdayLbl.setText("Birthdate: " + (birthdate.isEmpty() ? "N/A" : birthdate));
            updatedAgeLbl.setText("Age: " + (ageText.isEmpty() ? "N/A" : ageText));
            setPanelEnabled(editProfilePanel, false);
            JOptionPane.showMessageDialog(mainPanel, "Profile updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        saveEmailBtn.addActionListener(e -> {
            String email = newEmailField.getText().trim();
            if (email.isEmpty() || !email.contains("@")) {
                showError("Please enter a valid email address.");
                return;
            }

            newEmailField.setText("");
            setPanelEnabled(changeEmailPanel, false);
            JOptionPane.showMessageDialog(mainPanel, "Email updated to " + email + ".", "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        savePassBtn.addActionListener(e -> {
            String oldPass = new String(oldPassField.getPassword());
            String newPass = new String(newPassField.getPassword());
            String confirmPass = new String(confirmPassField.getPassword());

            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                showError("All password fields are required.");
                return;
            }

            if (!newPass.equals(confirmPass)) {
                showError("New password and confirmation do not match.");
                return;
            }

            clearPasswordFields();
            setPanelEnabled(changePassPanel, false);
            JOptionPane.showMessageDialog(mainPanel, "Password updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void clearPasswordFields() {
        oldPassField.setText("");
        newPassField.setText("");
        confirmPassField.setText("");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(mainPanel, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    private void returnToDashboard() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
        if (frame == null) {
            return;
        }

        CustomerDashboard dashboard = new CustomerDashboard(context);
        frame.setTitle("Movie Ticket Booking System - Customer Dashboard");
        frame.setContentPane(dashboard.getMainPanel());
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }
}
