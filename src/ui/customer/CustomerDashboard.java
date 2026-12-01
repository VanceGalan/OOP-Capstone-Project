//package ui.customer;
//
//import util.Theme;
//import javax.swing.*;
//
//public class CustomerDashboard extends JFrame {
//        private JPanel mainPanel;
//        private JPanel bannerPanel;
//        private JPanel bottomPanel;
//        private JPanel cardsPanel;
//        private JButton logoutButton;
//        private JLabel welcomeLabel;
//        private JLabel subtitleLabel;
//        private JButton ticketsActiveButton;
//        private JButton browseButton;
//        private JButton bookingsButton;
//        private JButton profileButton;
//        private JButton avatarButton;
//
//    private final CustomerContext context;
////        private final BrowseMoviesPanel browseScreen;
////        private final MyBookingsPanel bookingsScreen;
//
//        public JPanel getMainPanel() {
//            return mainPanel;
//        }
//        public CustomerDashboard(CustomerContext context) {
//            super("Cinema - Customer");
//            this.context = context;
////            this.browseScreen = new BrowseMoviesPanel(context);
////            this.bookingsScreen = new MyBookingsPanel(context);
//
//            mainPanel.setBackground(Theme.BACKGROUND);
//            cardsPanel.setBackground(Theme.CARD);
//            bottomPanel.setBackground(Theme.CARD);
////        bannerPanel.n
//
//            //--------------------------------------------------UI----------------------------------------------------
//            //------------------------------- Banner
//            bannerPanel.setBorder(BorderFactory.createEmptyBorder(30,30,30,30));
//            bannerPanel.setBackground(Theme.PRIMARY);
////            welcomeLabel.setText(context.getCustomerName());
//            welcomeLabel.setFont(Theme.TITLE);
//            welcomeLabel.setForeground(Theme.TEXT);
//            subtitleLabel.setText("Tonight's picks are ready — what are we watching?");
//            subtitleLabel.setFont(Theme.BODY);
//            subtitleLabel.setForeground(Theme.CARD);
//            avatarButton.setText("USER");
//            avatarButton.putClientProperty("FlatLaf.style", "arc: 999; background: #FFFFFF; foreground: #4F46E5");
//            ticketsActiveButton.setText("Active tickets");
//            ticketsActiveButton.putClientProperty("FlatLaf.style", "arc: 999; background: #FFFFFF; foreground: #4F46E5");
//
//            Theme.styleSecondaryButton(avatarButton);
//            //------------------------------- Cards
//            styleCard(browseButton, "Browse Movies", "Find your next movie");
//            Theme.styleSecondaryButton(browseButton);
//            styleCard(bookingsButton, "My Bookings", "2 active tickets");
//            Theme.styleSecondaryButton(bookingsButton);
//            styleCard(profileButton, "My Profile", "Details & preferences");
//            Theme.styleSecondaryButton(profileButton);
//
//            // ------------------------------ Bottom
//            Theme.stylePrimaryButton(logoutButton);
//
//            //--------------------------------------------------UI----------------------------------------------------
//
//
//
////            browseButton.addActionListener(e -> {
////                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
////                if (frame == null) {
////                    return;
////                }
////                frame.setTitle("Movie Ticket Booking System - Browse Movies");
////                frame.setContentPane(new BrowseMovies().getMainPanel());
////                frame.pack();
////                frame.setSize(900,600);
////                frame.setLocationRelativeTo(null);
////                frame.revalidate();
////                frame.repaint();
////            });
//
////            avatarButton.addActionListener(e-> {
////                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
////                if (frame == null) {
////                    return;
////                }
////                frame.setTitle("Movie Ticket Booking System - Browse Movies");
////                frame.setContentPane(new MyProfile().getMyProfilePanelPanel());
////                frame.pack();
////                frame.setSize(900,600);
////                frame.setLocationRelativeTo(null);
////                frame.revalidate();
////                frame.repaint();
////            });
////
//            profileButton.addActionListener(e-> {
//                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
//                if (frame == null) {
//                    return;
//                }
//                frame.setTitle("Movie Ticket Booking System - Browse Movies");
//                frame.setContentPane(new MyProfile().getMainPanel());
//                frame.pack();
//                frame.setSize(900,600);
//                frame.setLocationRelativeTo(null);
//                frame.revalidate();
//                frame.repaint();
//            });
//
//
//        }
//
//    private void styleCard(JButton button, String title, String description) {
//        button.setText("<html><b style='font-size:14px'>" + title + "</b><br>"
//                + description + "<br><br><font color='#4F46E5'><b>Open →</b></font></html>");
//        button.setHorizontalAlignment(SwingConstants.LEFT);
//        button.putClientProperty("FlatLaf.style", "arc: 20; background: #FFFFFF");
//    }
//
////        public static void main(String[] args) {
////            SwingUtilities.invokeLater(()-> {
////                JFrame frame = new JFrame("Customer Dashboard");
////                frame.setContentPane(new CustomerDashboard().getMainPanel());
////                frame.setVisible(true);
////                frame.setSize(900,600);
////                frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
////                frame.setLocationRelativeTo(null);
////            });
////        }
//    }

package ui.customer;

import util.Theme;

import javax.swing.*;
import java.awt.*;

public class CustomerDashboard {
    private static final int WINDOW_WIDTH = 900;
    private static final int WINDOW_HEIGHT = 600;

    private JPanel mainPanel;
    private JPanel bannerPanel;
    private JPanel bottomPanel;
    private JPanel cardsPanel;
    private JButton logoutButton;
    private JLabel welcomeLabel;
    private JLabel subtitleLabel;
    private JButton ticketsActiveButton;
    private JButton browseButton;
    private JButton bookingsButton;
    private JButton profileButton;
    private JButton avatarButton;

    private final CustomerContext context;

    public CustomerDashboard(CustomerContext context) {
        this.context = context;

        applyStyles();
        bindEvents();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void applyStyles() {
        mainPanel.setBackground(Theme.BACKGROUND);
        cardsPanel.setBackground(Theme.CARD);
        bottomPanel.setBackground(Theme.CARD);

        // Banner
        bannerPanel.putClientProperty("FlatLaf.style", "arc: 16; border: 1,1,1,1,#E2E8F0,1,16");
        bannerPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        bannerPanel.setBackground(Theme.PRIMARY);

        String customerName = (context != null && context.getCustomerName() != null)
                ? context.getCustomerName()
                : "Welcome";
        welcomeLabel.setText(customerName);
        welcomeLabel.setFont(Theme.TITLE);
        welcomeLabel.setForeground(Theme.TEXT);

        subtitleLabel.setText("Tonight's picks are ready — what are we watching?");
        subtitleLabel.setFont(Theme.BODY);
        subtitleLabel.setForeground(Theme.CARD);

        avatarButton.putClientProperty("FlatLaf.style", "arc: 999; background: #FFFFFF; foreground: #4F46E5");
//        avatarButton.putClientProperty("FlatLaf.style", "arc: 999");
        avatarButton.setPreferredSize(new Dimension(44, 44));
        avatarButton.setMinimumSize(new Dimension(44, 44));
        avatarButton.setMaximumSize(new Dimension(44, 44));
        avatarButton.setText("Initials");
        Theme.styleSecondaryButton(avatarButton);

        ticketsActiveButton.setText("Active tickets");
        ticketsActiveButton.putClientProperty("FlatLaf.style", "arc: 999; background: #FFFFFF; foreground: #4F46E5");

        // Cards
        styleCard(browseButton, "Browse Movies", "Find your next movie");
        Theme.styleSecondaryButton(browseButton);

        MyBookings myBookings = new MyBookings(context);
        int tickets = myBookings.getTicketCount();
        styleCard(bookingsButton, "My Bookings", tickets + " active ticket/s");
        ticketsActiveButton.setText(tickets + " active ticket/s");
        Theme.styleSecondaryButton(bookingsButton);

        styleCard(profileButton, "My Profile", "Details & preferences");
        Theme.styleSecondaryButton(profileButton);

        // Bottom
        Theme.stylePrimaryButton(logoutButton);
    }

    private void bindEvents() {
        if (profileButton != null) {
            profileButton.addActionListener(e -> {
                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
                if (frame == null) {
                    return;
                }
                MyProfile profileScreen = new MyProfile(context);
                navigateTo(frame, profileScreen.getMainPanel(), "Movie Ticket Booking System - My Profile");
            });
        }

        if (avatarButton != null) {
            avatarButton.addActionListener(e -> {
                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
                if (frame == null) {
                    return;
                }
                MyProfile profileScreen = new MyProfile(context);
                navigateTo(frame, profileScreen.getMainPanel(), "Movie Ticket Booking System - My Profile");
            });
        }

        if (browseButton != null) {
            browseButton.addActionListener(e -> {
                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
                if (frame == null) {
                    return;
                }
                BrowseMovies browseScreen = new BrowseMovies(context);
                navigateTo(frame, browseScreen.getMainPanel(), "Movie Ticket Booking System - Browse Movies");
            });
        }

        if (bookingsButton != null) {
            bookingsButton.addActionListener(e -> {
                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
                if (frame == null) {
                    return;
                }
                MyBookings bookingsScreen = new MyBookings(context);
                navigateTo(frame, bookingsScreen.getMainPanel(), "Movie Ticket Booking System - My Bookings");
            });
        }

        if (logoutButton != null) {
            logoutButton.addActionListener(e -> {
                if (context != null && context.getOnLogout() != null) {
                    context.getOnLogout().run();
                }
            });
        }
    }

    private void styleCard(JButton button, String title, String description) {
        button.setText("<html><b style='font-size:14px'>" + title + "</b><br>"
                + description + "<br><br><font color='#4F46E5'><b>Open →</b></font></html>");
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.putClientProperty("FlatLaf.style", "arc: 20; background: #FFFFFF");
    }

    private void navigateTo(JFrame frame, JPanel targetPanel, String title) {
        frame.setTitle(title);
        frame.setContentPane(targetPanel);
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }
}
