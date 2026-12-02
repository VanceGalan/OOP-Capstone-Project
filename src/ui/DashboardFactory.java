package ui;

import model.Admin;
import model.Customer;
import model.EventOrganizer;
import model.User;
import service.AuthService;
import service.MovieService;
import service.ScreeningService;
import ui.admin.AdminDashboard;
import ui.auth.Login;
import ui.customer.CustomerContext;
import ui.customer.CustomerDashboard;
import ui.organizer.OrganizerContext;
import ui.organizer.OrganizerDashboard;
import javax.swing.*;
import java.awt.*;

import service.RefundRequestService;
import service.payment.PaymentFileStore;

public class DashboardFactory {
    private static final MovieService MOVIE_SERVICE = new MovieService();
    private static final ScreeningService SCREENING_SERVICE = new ScreeningService();
    private static final RefundRequestService REFUND_REQUEST_SERVICE = new RefundRequestService();

    /*static {
        OrganizerContext oc = OrganizerContext.createDemoContext();
        MOVIE_SERVICE = oc.getMovieService();
        SCREENING_SERVICE = oc.getScreeningService();
    }*/

    public static JPanel createDashboard(User user){
        if (user instanceof Admin admin) {
            return new AdminDashboard(
                    admin,
                    MOVIE_SERVICE,
                    SCREENING_SERVICE,
                    REFUND_REQUEST_SERVICE,
                    DashboardFactory::logoutToLogin
            ).getMainPanel();
        } else if (user instanceof EventOrganizer organizer){
            OrganizerContext c = new OrganizerContext(MOVIE_SERVICE, SCREENING_SERVICE,
                    organizer.getUserId(), organizer, DashboardFactory::logoutToLogin);
            return new OrganizerDashboard(c).getMainPanel();
        } else if (user instanceof Customer customer){
           CustomerContext cc = new CustomerContext(MOVIE_SERVICE, SCREENING_SERVICE,
                   customer.getUserId(), customer.getFullName(), DashboardFactory::logoutToLogin);

           if (customer.getEmail() != null){
               cc.setEmail(customer.getEmail());
           }
           if (customer.getBirthdate() != null) {
               cc.setBirthdate(customer.getBirthdate());
           }

            cc.loadSavedBookings(
                    new PaymentFileStore(),
                    new RefundRequestService()
            );

           JPanel panel = new CustomerDashboard(cc).getMainPanel();
           panel.setPreferredSize(new Dimension(900, 600));
           return panel;
        }
        throw new IllegalArgumentException("User role not found.");
    }

    public static String getDashboardTitle(User user){
        if (user instanceof Admin) {
            return "Movie Ticket Booking System - Admin Dashboard";
        } else if (user instanceof EventOrganizer) {
            return "Movie Ticket Booking System - Organizer Dashboard";
        } else if (user instanceof Customer) {
            return "Movie Ticket Booking System - Customer Dashboard";
        }
        return "Movie Ticket Booking System";
    }

    private static void logoutToLogin(){
        AuthService.logout();
        for (Frame frame : Frame.getFrames()){
            if (frame instanceof JFrame jf && frame.isDisplayable()){
                jf.setTitle("Movie Ticket Booking System - Login");
                jf.setContentPane(new Login().getMainPanel());
                jf.pack();
                jf.setLocationRelativeTo(null);
                jf.revalidate();
                jf.repaint();
                break;
            }
        }
    }
}
