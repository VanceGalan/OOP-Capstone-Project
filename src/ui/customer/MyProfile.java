package ui.customer;

import util.Theme;

import javax.swing.*;

public class MyProfile {
    private JPanel mainPanel;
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
    private JTextField textField5;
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

    public MyProfile() {
        profilePanel.setBackground(Theme.PRIMARY);
        editProfilePanel.setBackground(Theme.CARD);
        changeEmailPanel.setBackground(Theme.CARD);
        changePassPanel.setBackground(Theme.CARD);

        Theme.stylePrimaryButton(saveProfileBtn);
        Theme.stylePrimaryButton(saveEmailBtn);
        Theme.stylePrimaryButton(savePassBtn);

        returnToDashboard(saveProfileBtn);
        returnToDashboard(saveEmailBtn);
        returnToDashboard(savePassBtn);
        returnToDashboard(backButton);

    }

    public void returnToDashboard(JButton button) {
        button.addActionListener(e-> {
            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
            if (frame == null) {
                return;
            }
            frame.setTitle("Movie Ticket Booking System - Browse Movies");
            frame.setContentPane(new Dashboard().getMainPanel());
            frame.pack();
            frame.setSize(900,600);
            frame.setLocationRelativeTo(null);
            frame.revalidate();
            frame.repaint();
        });
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(()-> {
            JFrame frame = new JFrame("My Profile");
            frame.setContentPane(new ui.customer.MyProfile().getMainPanel());
            frame.setVisible(true);
            frame.setSize(640,660);
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
        });
    }
}
