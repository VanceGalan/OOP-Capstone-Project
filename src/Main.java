import ui.auth.Login;
import util.Theme;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        Theme.applyTheme();

        SwingUtilities.invokeLater(() -> {
            Login login = new Login();

            JFrame frame = new JFrame("Movie Ticket Booking System - Login");
            frame.setContentPane(login.getMainPanel());
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}