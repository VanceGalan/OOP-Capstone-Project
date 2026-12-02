package ui.organizer;

import model.EventOrganizer;
import service.MovieService;
import service.ScreeningService;
import ui.auth.Login;

import javax.swing.*;
import java.awt.*;

/**
 * Shared dependency and navigation context passed across Organizer screens
 * so UI forms stay decoupled from global singletons and login/main entrypoints.
 */
public class OrganizerContext {
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final String organizerId;
    private final EventOrganizer organizer;
    private final Runnable onLogout;

    public OrganizerContext(MovieService movieService,
                            ScreeningService screeningService,
                            String organizerId,
                            EventOrganizer organizer,
                            Runnable onLogout) {
        if (movieService == null || screeningService == null) {
            throw new IllegalArgumentException("MovieService and ScreeningService are required.");
        }
        this.movieService = movieService;
        this.screeningService = screeningService;
        if (organizerId == null || organizerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Organizer ID is required.");
        }

        this.organizerId = organizerId.trim();
        this.organizer = organizer;
        this.onLogout = onLogout;
    }

    public MovieService getMovieService() {
        return movieService;
    }

    public ScreeningService getScreeningService() {
        return screeningService;
    }

    public EventOrganizer getOrganizer() {
        return organizer;
    }

    public String getOrganizerId() {
        return organizerId;
    }

    public String getOrganizerFirstName() {
        if (organizer != null && organizer.getFirstName() != null && !organizer.getFirstName().trim().isEmpty()) {
            return organizer.getFirstName().trim();
        }
        return "Organizer";
    }

    public void logout(JPanel currentPanel) {
        if (onLogout != null) {
            onLogout.run();
            return;
        }
        navigateTo(currentPanel, "Movie Ticket Booking System - Login", new Login().getMainPanel());
    }

    public static void navigateTo(JPanel currentPanel, String frameTitle, JPanel nextPanel) {
        if (currentPanel == null || nextPanel == null) {
            return;
        }
        Window ancestor = SwingUtilities.getWindowAncestor(currentPanel);
        if (ancestor instanceof JFrame frame) {
            frame.setTitle(frameTitle);
            frame.setContentPane(nextPanel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.revalidate();
            frame.repaint();
        }
    }
}
