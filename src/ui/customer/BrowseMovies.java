package ui.customer;

import model.Movie;
import util.Theme;
import util.MovieGenres;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
//import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import util.PosterImageLoader;

public class BrowseMovies {
    private static final int WINDOW_WIDTH = 820;
    private static final int WINDOW_HEIGHT = 560;
    private String activeGenre = MovieGenres.ALL_FILTER;

    // Non-final so Swing GUI form binding works if BrowseMovies.form binds mainPanel
    private JPanel mainPanel;// = new JPanel(new BorderLayout(0, 12));
    private JPanel topRowPanel;// = new JPanel(new BorderLayout(8, 0));
    private JPanel cardsGridPanel;// = new JPanel(new GridLayout(0, 3, 12, 12));
    private JButton backBtn;
    private JTextField searchField;
    private JPanel chipRowPanel;
    private JPanel filterPanel;// = new JPanel(new BorderLayout(0, 8));
    private JScrollPane scrollPane;
    private final CustomerContext context;
    //private String activeGenre = "All";

    // Fallback movies if context or MovieService has no movies yet
    /*private static final List<CustomerContext.MovieItem> SAMPLE_MOVIES = List.of(
            new CustomerContext.MovieItem(
                    "MOV-1", "DUNE: PART TWO", "Action", "Sci-Fi · 166 min", "PG-13",
                    "Sat, Nov 14 • 7:00 PM", 4,
                    "A desert epic about destiny, spice and survival.", "#1E3A8A"
            ),
            new CustomerContext.MovieItem(
                    "MOV-2", "INSIDE OUT 2", "Comedy", "Animation · 97 min", "PG",
                    "Sat, Nov 14 • 11:00 AM", 3,
                    "New emotions arrive as Riley grows up.", "#EA580C"
            ),
            new CustomerContext.MovieItem(
                    "MOV-3", "HELLO LOVE AGAIN", "Romance", "Romance · 122 min", "PG",
                    "Sat, Nov 14 • 2:30 PM", 2,
                    "Two lives cross again in a new city.", "#DB2777"
            ),
            new CustomerContext.MovieItem(
                    "MOV-4", "THE LAST JEEPNEY", "Drama", "Drama · 118 min", "PG",
                    "Sat, Nov 14 • 7:00 PM", 1,
                    "A veteran driver takes one last route through Manila.", "#0F766E"
            )
    );*/

    public BrowseMovies(CustomerContext context) {
        this.context = context;
        Theme.applyTheme();
        buildUi();
        refreshCards();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void createUIComponents() {
        cardsGridPanel = new JPanel(new GridLayout(0, 3, 12, 12));
    }

    private void buildUi() {
        mainPanel.setLayout(new BorderLayout(0, 12));
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        Theme.styleSecondaryButton(backBtn);
        backBtn.setText(" ← Dashboard ");
        backBtn.addActionListener(e -> navigate(new CustomerDashboard(context).getMainPanel(),
                "Movie Ticket Booking System - Customer Dashboard", 900, 600));

        searchField.putClientProperty("JTextField.placeholderText", "Search movies...");
        searchField.setPreferredSize(new Dimension(240, 32));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshCards(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshCards(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshCards(); }
        });

        filterPanel.setLayout(new BorderLayout(0, 8));
        filterPanel.setBackground(Theme.BACKGROUND);

        topRowPanel.setLayout(new BorderLayout(8, 0));
        topRowPanel.setBackground(Theme.BACKGROUND);
        topRowPanel.add(backBtn, BorderLayout.WEST);
        topRowPanel.add(searchField, BorderLayout.CENTER);

        chipRowPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chipRowPanel.setBackground(Theme.BACKGROUND);

        ButtonGroup genreGroup = new ButtonGroup();
        for (String genre : MovieGenres.BROWSE_FILTERS) {
            JToggleButton chip = new JToggleButton(genre, genre.equals(activeGenre));
            chip.putClientProperty("FlatLaf.style", "arc: 999");
            chip.addActionListener(e -> {
                activeGenre = genre;
                refreshCards();
            });
            genreGroup.add(chip);
            chipRowPanel.add(chip);
        }

        filterPanel.add(topRowPanel, BorderLayout.NORTH);
        filterPanel.add(chipRowPanel, BorderLayout.SOUTH);

        // Dynamic grid inside scroll pane (CENTER)
        cardsGridPanel.setLayout(new GridLayout(0, 3, 12, 12));
        cardsGridPanel.setBackground(Theme.BACKGROUND);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        mainPanel.add(filterPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

    }

    /**
     * Loads movies added by the organizer (via MovieService), maps them to
     * MovieItems, applies genre + search filters, and rebuilds the card grid.
     */
    public void refreshCards() {
        cardsGridPanel.removeAll();
        String query = searchField.getText().trim().toLowerCase();

        List<CustomerContext.MovieItem> sourceMovies = loadMoviesFromService();

        List<CustomerContext.MovieItem> filtered = sourceMovies.stream()
                .filter(m -> activeGenre.equals(MovieGenres.ALL_FILTER)
                        || m.genre().equalsIgnoreCase(activeGenre))
                .filter(m -> query.isEmpty()
                        || m.title().toLowerCase().contains(query)
                        || m.genre().toLowerCase().contains(query))
                .toList();

//        for (CustomerContext.MovieItem movie : filtered) {
//            cardsGridPanel.add(createMovieCard(movie));
//        }

        if (filtered.isEmpty()) {
            cardsGridPanel.setLayout(new BorderLayout());
            JLabel emptyLbl = new JLabel("No movies showing", SwingConstants.CENTER);
            emptyLbl.setFont(Theme.HEADING);
            emptyLbl.setForeground(Theme.MUTED);
            cardsGridPanel.add(emptyLbl, BorderLayout.CENTER);
        } else {
            cardsGridPanel.setLayout(new GridLayout(0, 3, 12, 12));
            for (CustomerContext.MovieItem movie : filtered) {
                cardsGridPanel.add(createMovieCard(movie));
            }
        }

        cardsGridPanel.revalidate();
        cardsGridPanel.repaint();
    }

    private List<CustomerContext.MovieItem> loadMoviesFromService() {
        if (context == null || context.getMovieService() == null) {
            return new ArrayList<>();
        }

        List<Movie> serviceMovies = context.getMovieService().getAllMovies();
        if (serviceMovies == null || serviceMovies.isEmpty()) {
            return new ArrayList<>();
        }

        List<CustomerContext.MovieItem> mapped = new ArrayList<>();
        for (int i = 0; i < serviceMovies.size(); i++) {
            mapped.add(toMovieItem(serviceMovies.get(i), i));
        }
        return mapped;
    }

//    private List<CustomerContext.MovieItem> loadMoviesFromService() {
//        if (context == null || context.getMovieService() == null) {
//            return SAMPLE_MOVIES;
//        }
//
//        List<Movie> serviceMovies = context.getMovieService().getAllMovies();
//        if (serviceMovies == null || serviceMovies.isEmpty()) {
//            return SAMPLE_MOVIES;
//        }
//
//        List<CustomerContext.MovieItem> mapped = new ArrayList<>();
//        for (int i = 0; i < serviceMovies.size(); i++) {
//            mapped.add(toMovieItem(serviceMovies.get(i), i));
//        }
//        return mapped;
//    }

    private CustomerContext.MovieItem toMovieItem(Movie movie, int index) {
        String id = safeString(movie.getMovieId(), "MOV-" + (index + 1));
        String title = safeString(movie.getTitle(), "Untitled Movie");
        String genre = safeString(movie.getGenre(), "General");

        String rating = safeString(movie.getMtrcbRating(), "Not rated");
        int durationMinutes = movie.getDurationMins();
        String meta = genre + " · " + durationMinutes + " min";
        String synopsis = safeString(movie.getDescription(), "");

        int showtimeCount = 0;
        String nextShowtime = "No approved showtimes";
        if (context != null && context.getScreeningService() != null) {
            var upcoming = context.getScreeningService().getScreeningsForMovie(id);
            showtimeCount = upcoming.size();
            if (!upcoming.isEmpty()) {
                nextShowtime = upcoming.get(0).getFormattedDateTime();
            }
        }

        String[] palette = {"#1E3A8A", "#EA580C", "#DB2777", "#0F766E", "#4338CA", "#047857"};
        String accentHex = palette[index % palette.length];
        String posterPath = safeString(movie.getPoster(), "");

        return new CustomerContext.MovieItem(
                id,
                title,
                genre,
                meta,
                rating,
                nextShowtime,
                showtimeCount,
                synopsis,
                accentHex,
                posterPath
        );
    }

    /*private String invokeStringGetter(Object target, String... methodNames) {
        if (target == null) {
            return null;
        }
        for (String name : methodNames) {
            try {
                Method method = target.getClass().getMethod(name);
                Object result = method.invoke(target);
                if (result != null) {
                    return result.toString();
                }
            } catch (ReflectiveOperationException ignored) {
                // Try next candidate getter name
            }
        }
        return null;
    }

    private int invokeIntGetter(Object target, int fallback, String... methodNames) {
        if (target == null) {
            return fallback;
        }
        for (String name : methodNames) {
            try {
                Method method = target.getClass().getMethod(name);
                Object result = method.invoke(target);
                if (result instanceof Number num) {
                    return num.intValue();
                }
            } catch (ReflectiveOperationException ignored) {
                // Try next candidate getter name
            }
        }
        return fallback;
    }*/

    private String safeString(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value;
    }

    private JPanel createMovieCard(CustomerContext.MovieItem movie) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5E7EB), 1, true),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JPanel poster = new JPanel(new GridBagLayout());
        poster.setPreferredSize(new Dimension(0, 120));
        poster.setBackground(Color.decode(movie.accentHex()));
        JLabel posterTitle = new JLabel(movie.title());
        posterTitle.setForeground(Color.WHITE);
        posterTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        ImageIcon posterIcon = PosterImageLoader.load(
                movie.posterPath(),
                220,
                120
        );

        if (posterIcon != null) {
            posterTitle.setText("");
            posterTitle.setIcon(posterIcon);
        }

        poster.add(posterTitle);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Theme.CARD);

        JLabel titleLbl = new JLabel(movie.title() + "  [" + movie.rating() + "]");
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel metaLbl = new JLabel(movie.meta());
        metaLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        metaLbl.setForeground(new Color(0x6B7280));

        JLabel nextLbl = new JLabel("Next: " + movie.nextShowtime());
        nextLbl.setFont(new Font("SansSerif", Font.BOLD, 12));

        String countText = movie.showtimeCount() == 1
                ? "1 showtime"
                : movie.showtimeCount() + " showtimes available";
        JLabel countLbl = new JLabel(countText);
        countLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        countLbl.setForeground(new Color(0x6B7280));

        infoPanel.add(titleLbl);
        infoPanel.add(Box.createVerticalStrut(4));
        infoPanel.add(metaLbl);
        infoPanel.add(Box.createVerticalStrut(6));
        infoPanel.add(nextLbl);
        infoPanel.add(countLbl);

        JButton viewBtn = new JButton("View Showtimes →");
        Theme.stylePrimaryButton(viewBtn);
        viewBtn.addActionListener(e -> {
            context.setSelectedMovie(movie);
            navigate(new MovieDetail(context).getMainPanel(),
                    "Movie Ticket Booking System - Movie Detail", 720, 680);
        });

        card.add(poster, BorderLayout.NORTH);
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(viewBtn, BorderLayout.SOUTH);
        return card;
    }

    private void navigate(JPanel panel, String title, int width, int height) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
        if (frame == null) {
            return;
        }
        frame.setTitle(title);
        frame.setContentPane(panel);
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }

}