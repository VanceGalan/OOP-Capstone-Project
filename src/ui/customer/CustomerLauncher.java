package ui.customer;

import service.MovieService;
import service.ScreeningService;
import util.Theme;

import javax.swing.*;

/**
 * Standalone preview launcher for the Customer screens.
 * Keeps shared src/Main.java untouched until team integration.
 */
public class CustomerLauncher {

    public static void main(String[] args) {
        Theme.applyTheme();

        SwingUtilities.invokeLater(() -> {
            MovieService movieService = new MovieService();
            ScreeningService screeningService = new ScreeningService();

            CustomerContext context = new CustomerContext(
                    movieService,
                    screeningService,
                    "143",
                    "Vance Galan",
                    () -> System.out.println("Customer logged out")
            );

            CustomerDashboard dashboard = new CustomerDashboard(context);

            JFrame frame = new JFrame("Movie Ticket Booking System - Customer Dashboard");
            frame.setContentPane(dashboard.getMainPanel());
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(900, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}