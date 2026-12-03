package ui.customer;

import com.formdev.flatlaf.FlatClientProperties;
import model.Movie;
import ui.payment.PaymentThemeHelper;
import util.MovieGenres;
import util.PosterImageLoader;
import util.Theme;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class BrowseMovies {
    private static final int DEFAULT_COLUMNS = 6;
    private static final int MIN_COLUMNS = 2;
    private static final int MIN_CARD_WIDTH = 104;
    private static final int LOCK_SIX_MIN_WIDTH = 660;
    private static final int MIN_SIDE_MARGIN = 20;
    private static final int MAX_CONTENT_WIDTH = 1160;
    private static final int FALLBACK_VIEWPORT_WIDTH = 860;
    private static final int GRID_HGAP = 14;
    private static final int GRID_VGAP = 18;
    private static final int POSTER_RADIUS = 10;
    private static final double POSTER_ASPECT_RATIO = 1.5;
    private static final int RATING_BADGE_HEIGHT = 17;

    private JPanel mainPanel;
    private JPanel filterPanel;
    private JPanel topRowPanel;
    private JTextField searchField;
    private JPanel chipRowPanel;
    private JScrollPane scrollPane;
    private JPanel cardsGridPanel;

    private final CustomerContext context;
    private final List<JToggleButton> genreChips = new ArrayList<>();
    private String activeGenre = MovieGenres.ALL_FILTER;
    private List<CustomerContext.MovieItem> filteredMovies = new ArrayList<>();
    private ViewportContentPanel viewportContentPanel;
    private int lastColumns = -1;
    private int lastCardWidth = -1;
    private int lastLeftMargin = -1;
    private int lastRightMargin = -1;

    public BrowseMovies(CustomerContext context) {
        this.context = context;
        buildUi();
        refreshCards();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void buildUi() {
        mainPanel.setBackground(Theme.BACKGROUND);
        filterPanel.setBackground(Theme.BACKGROUND);
        topRowPanel.setBackground(Theme.BACKGROUND);

        PaymentThemeHelper.styleInput(searchField, "Search movies...");
        searchField.setPreferredSize(new Dimension(240, 36));
        searchField.putClientProperty(
                FlatClientProperties.TEXT_FIELD_LEADING_ICON,
                createSearchIcon()
        );
        searchField.putClientProperty(
                FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON,
                true
        );
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshCards();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshCards();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshCards();
            }
        });

        buildGenreChips();

        cardsGridPanel.setBackground(Theme.BACKGROUND);

        viewportContentPanel = new ViewportContentPanel();
        viewportContentPanel.setBackground(Theme.BACKGROUND);
        viewportContentPanel.add(cardsGridPanel, BorderLayout.NORTH);

        scrollPane.setViewportView(viewportContentPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(Theme.BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                relayoutForCurrentWidth();
            }
        });

        applyContentMargins(MIN_SIDE_MARGIN, MIN_SIDE_MARGIN);
    }

    private void buildGenreChips() {
        chipRowPanel.removeAll();
        chipRowPanel.setLayout(new BoxLayout(chipRowPanel, BoxLayout.X_AXIS));
        chipRowPanel.setBackground(Theme.BACKGROUND);
        genreChips.clear();

        ButtonGroup genreGroup = new ButtonGroup();
        for (int i = 0; i < MovieGenres.BROWSE_FILTERS.size(); i++) {
            String genre = MovieGenres.BROWSE_FILTERS.get(i);
            boolean selected = genre.equals(activeGenre);
            JToggleButton chip = new JToggleButton(genre, selected);
            styleGenreChip(chip, selected);
            chip.addActionListener(e -> {
                activeGenre = genre;
                updateGenreChipStyles();
                refreshCards();
            });
            genreGroup.add(chip);
            genreChips.add(chip);
            if (i > 0) {
                chipRowPanel.add(Box.createHorizontalStrut(8));
            }
            chipRowPanel.add(chip);
        }
        chipRowPanel.add(Box.createHorizontalGlue());
    }

    private void updateGenreChipStyles() {
        for (JToggleButton chip : genreChips) {
            boolean selected = chip.getText().equals(activeGenre);
            chip.setSelected(selected);
            styleGenreChip(chip, selected);
        }
    }

    private void styleGenreChip(JToggleButton chip, boolean selected) {
        chip.setFocusPainted(false);
        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chip.setFont(Theme.SMALL.deriveFont(selected ? Font.BOLD : Font.PLAIN, 12f));
        chip.setMargin(new Insets(4, 13, 4, 13));

        if (selected) {
            String primaryHex = PaymentThemeHelper.toHex(Theme.PRIMARY);
            String cardHex = PaymentThemeHelper.toHex(Theme.CARD);
            chip.setBackground(Theme.PRIMARY);
            chip.setForeground(Theme.CARD);
            chip.putClientProperty(
                    "FlatLaf.style",
                    "arc: 999; borderWidth: 1; borderColor: " + primaryHex
                            + "; selectedBackground: " + primaryHex
                            + "; selectedForeground: " + cardHex
            );
        } else {
            String borderHex = PaymentThemeHelper.toHex(PaymentThemeHelper.borderColor());
            String hoverHex = PaymentThemeHelper.toHex(
                    PaymentThemeHelper.tint(Theme.PRIMARY, 0.92)
            );
            chip.setBackground(Theme.CARD);
            chip.setForeground(Theme.TEXT);
            chip.putClientProperty(
                    "FlatLaf.style",
                    "arc: 999; borderWidth: 1; borderColor: " + borderHex
                            + "; hoverBackground: " + hoverHex
            );
        }
    }

    public void refreshCards() {
        String query = searchField.getText().trim().toLowerCase();
        List<CustomerContext.MovieItem> sourceMovies = loadMoviesFromService();

        filteredMovies = sourceMovies.stream()
                .filter(m -> activeGenre.equals(MovieGenres.ALL_FILTER)
                        || m.genre().equalsIgnoreCase(activeGenre))
                .filter(m -> query.isEmpty()
                        || m.title().toLowerCase().contains(query)
                        || m.genre().toLowerCase().contains(query))
                .toList();

        renderGrid(computeGridMetrics());
    }

    private void relayoutForCurrentWidth() {
        GridMetrics metrics = computeGridMetrics();
        boolean unchanged = metrics.columns() == lastColumns
                && metrics.cardWidth() == lastCardWidth
                && metrics.leftMargin() == lastLeftMargin
                && metrics.rightMargin() == lastRightMargin;
        if (unchanged) {
            return;
        }
        renderGrid(metrics);
    }

    private GridMetrics computeGridMetrics() {
        int viewportWidth = scrollPane.getViewport().getWidth();
        int totalWidth = mainPanel.getWidth();
        if (viewportWidth <= 0) {
            viewportWidth = FALLBACK_VIEWPORT_WIDTH;
        }
        if (totalWidth <= 0) {
            totalWidth = viewportWidth;
        }

        int contentWidth = Math.min(totalWidth - MIN_SIDE_MARGIN * 2, MAX_CONTENT_WIDTH);
        contentWidth = Math.max(240, contentWidth);
        int sideMargin = Math.max(MIN_SIDE_MARGIN, (totalWidth - contentWidth) / 2);

        JScrollBar vBar = scrollPane.getVerticalScrollBar();
        int scrollbarWidth = (vBar != null && vBar.isVisible()) ? vBar.getWidth() : 0;
        int leftMargin = sideMargin;
        int rightMargin = Math.max(4, sideMargin - scrollbarWidth);

        int gridWidth = Math.max(240, viewportWidth - leftMargin - rightMargin);
        int columns = resolveColumnCount(gridWidth);
        int cardWidth = Math.max(80, (gridWidth - (columns - 1) * GRID_HGAP) / columns);

        return new GridMetrics(columns, cardWidth, leftMargin, rightMargin, sideMargin);
    }

    private int resolveColumnCount(int gridWidth) {
        if (gridWidth >= LOCK_SIX_MIN_WIDTH) {
            return DEFAULT_COLUMNS;
        }
        int fitted = (gridWidth + GRID_HGAP) / (MIN_CARD_WIDTH + GRID_HGAP);
        return Math.max(MIN_COLUMNS, Math.min(DEFAULT_COLUMNS, fitted));
    }

    private void applyContentMargins(int filterSideMargin, int viewportRightMargin) {
        filterPanel.setBorder(BorderFactory.createEmptyBorder(
                14, filterSideMargin, 2, filterSideMargin
        ));
        viewportContentPanel.setBorder(BorderFactory.createEmptyBorder(
                4, filterSideMargin, 20, viewportRightMargin
        ));
    }

    private void renderGrid(GridMetrics metrics) {
        lastColumns = metrics.columns();
        lastCardWidth = metrics.cardWidth();
        lastLeftMargin = metrics.leftMargin();
        lastRightMargin = metrics.rightMargin();

        applyContentMargins(metrics.filterSideMargin(), metrics.rightMargin());
        viewportContentPanel.removeAll();
        cardsGridPanel.removeAll();

        if (filteredMovies.isEmpty()) {
            cardsGridPanel.setLayout(new BorderLayout());
            cardsGridPanel.add(createEmptyStatePanel(), BorderLayout.CENTER);
            viewportContentPanel.add(cardsGridPanel, BorderLayout.CENTER);
        } else {
            int columns = metrics.columns();
            int cardWidth = metrics.cardWidth();
            int posterHeight = (int) Math.round(cardWidth * POSTER_ASPECT_RATIO);

            cardsGridPanel.setLayout(new GridLayout(0, columns, GRID_HGAP, GRID_VGAP));
            for (int i = 0; i < filteredMovies.size(); i++) {
                CustomerContext.MovieItem movie = filteredMovies.get(i);
                cardsGridPanel.add(createMovieCard(movie, i, cardWidth, posterHeight));
            }

            int remainder = filteredMovies.size() % columns;
            if (remainder != 0) {
                int fillers = columns - remainder;
                for (int i = 0; i < fillers; i++) {
                    JPanel filler = new JPanel();
                    filler.setOpaque(false);
                    cardsGridPanel.add(filler);
                }
            }
            viewportContentPanel.add(cardsGridPanel, BorderLayout.NORTH);
        }

        viewportContentPanel.revalidate();
        viewportContentPanel.repaint();
    }

    private JPanel createEmptyStatePanel() {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.setBorder(BorderFactory.createEmptyBorder(48, 16, 48, 16));

        boolean hasActiveFilter = !searchField.getText().trim().isEmpty()
                || !activeGenre.equals(MovieGenres.ALL_FILTER);

        JLabel titleLbl = new JLabel(
                hasActiveFilter ? "No movies match your filter" : "No movies showing right now"
        );
        titleLbl.setFont(Theme.HEADING);
        titleLbl.setForeground(hasActiveFilter ? Theme.TEXT : Theme.MUTED);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(titleLbl);

        if (hasActiveFilter) {
            JLabel subLbl = new JLabel("Try a different search keyword or genre.");
            subLbl.setFont(Theme.BODY);
            subLbl.setForeground(Theme.MUTED);
            subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

            JButton resetBtn = new JButton("Reset Filters");
            PaymentThemeHelper.styleSecondaryButton(resetBtn);
            resetBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            resetBtn.addActionListener(e -> {
                activeGenre = MovieGenres.ALL_FILTER;
                updateGenreChipStyles();
                searchField.setText("");
                refreshCards();
            });

            box.add(Box.createVerticalStrut(6));
            box.add(subLbl);
            box.add(Box.createVerticalStrut(14));
            box.add(resetBtn);
        }

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.add(box);
        return wrapper;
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

    private CustomerContext.MovieItem toMovieItem(Movie movie, int index) {
        String id = safeString(movie.getMovieId(), "MOV-" + (index + 1));
        String title = safeString(movie.getTitle(), "Untitled Movie");
        String genre = safeString(movie.getGenre(), "General");
        String rating = safeString(movie.getMtrcbRating(), "NR");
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

        String accentHex = PaymentThemeHelper.toHex(selectFallbackColor(index));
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

    private JPanel createMovieCard(
            CustomerContext.MovieItem movie,
            int index,
            int cardWidth,
            int posterHeight
    ) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setOpaque(false);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setToolTipText(movie.title() + " (" + movie.rating() + ") - " + movie.meta());

        Icon posterIcon = PosterImageLoader.loadCoverIcon(
                movie.posterPath(),
                cardWidth,
                posterHeight,
                POSTER_RADIUS
        );
        PosterPanel posterPanel = new PosterPanel(
                posterIcon,
                movie.title(),
                selectFallbackColor(index),
                cardWidth,
                posterHeight
        );

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        Font titleFont = Theme.BODY.deriveFont(Font.BOLD, 12.5f);
        JLabel titleLbl = new JLabel(formatTwoLineTitleHtml(movie.title(), titleFont, cardWidth));
        titleLbl.setFont(titleFont);
        titleLbl.setForeground(Theme.TEXT);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel metaRow = new JPanel(new BorderLayout(6, 0));
        metaRow.setOpaque(false);
        metaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        metaRow.setPreferredSize(new Dimension(cardWidth, 19));
        metaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 19));

        JLabel ratingLbl = createRatingBadge(movie.rating());
        JLabel metaLbl = new JLabel(movie.meta());
        metaLbl.setFont(Theme.SMALL.deriveFont(10.5f));
        metaLbl.setForeground(Theme.MUTED);

        metaRow.add(ratingLbl, BorderLayout.WEST);
        metaRow.add(metaLbl, BorderLayout.CENTER);

        infoPanel.add(titleLbl);
        infoPanel.add(Box.createVerticalStrut(4));
        infoPanel.add(metaRow);
        infoPanel.add(Box.createVerticalGlue());

        card.add(posterPanel, BorderLayout.NORTH);
        card.add(infoPanel, BorderLayout.CENTER);

        attachCardInteraction(card, posterPanel, titleLbl, movie);
        return card;
    }

    private JLabel createRatingBadge(String rating) {
        JLabel badge = new JLabel();
        Icon imageIcon = PosterImageLoader.loadRatingBadgeIcon(rating, RATING_BADGE_HEIGHT);
        if (imageIcon != null) {
            badge.setIcon(imageIcon);
            badge.setOpaque(false);
            return badge;
        }
        PaymentThemeHelper.styleRatingBadge(badge, rating);
        badge.setFont(Theme.SMALL.deriveFont(Font.BOLD, 10f));
        badge.setBorder(BorderFactory.createEmptyBorder(1, 5, 1, 5));
        return badge;
    }

    private void attachCardInteraction(
            JPanel card,
            PosterPanel posterPanel,
            JLabel titleLbl,
            CustomerContext.MovieItem movie
    ) {
        MouseAdapter interaction = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                posterPanel.setHovered(true);
                titleLbl.setForeground(Theme.PRIMARY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (card.getMousePosition(true) == null) {
                    posterPanel.setHovered(false);
                    titleLbl.setForeground(Theme.TEXT);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    openMovieDetail(movie);
                }
            }
        };
        attachMouseListenerRecursively(card, interaction);
    }

    private void attachMouseListenerRecursively(Component component, MouseAdapter listener) {
        component.addMouseListener(listener);
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                attachMouseListenerRecursively(child, listener);
            }
        }
    }

    private void openMovieDetail(CustomerContext.MovieItem movie) {
        if (context == null) {
            return;
        }
        context.setSelectedMovie(movie);
        navigate(
                new MovieDetail(context).getMainPanel(),
                "Movie Ticket Booking System - Movie Detail",
                720,
                680
        );
    }

    private String formatTwoLineTitleHtml(String title, Font font, int maxWidth) {
        FontMetrics fm = mainPanel.getFontMetrics(font);
        int limit = Math.max(40, maxWidth - 8);
        if (measureTextWidth(fm, title) <= limit) {
            return "<html><nobr>" + PaymentThemeHelper.escapeHtml(title) + "</nobr></html>";
        }

        String[] words = title.trim().split("\\s+");
        StringBuilder line1 = new StringBuilder();
        int idx = 0;
        while (idx < words.length) {
            String candidate = line1.isEmpty() ? words[idx] : line1 + " " + words[idx];
            if (!line1.isEmpty() && measureTextWidth(fm, candidate) > limit) {
                break;
            }
            if (line1.isEmpty() && measureTextWidth(fm, candidate) > limit) {
                line1.append(trimToWidth(words[idx], fm, limit));
                idx++;
                break;
            }
            line1.setLength(0);
            line1.append(candidate);
            idx++;
        }

        StringBuilder line2 = new StringBuilder();
        boolean overflowed = false;
        while (idx < words.length) {
            String candidate = line2.isEmpty() ? words[idx] : line2 + " " + words[idx];
            if (measureTextWidth(fm, candidate) > limit) {
                overflowed = true;
                if (line2.isEmpty()) {
                    line2.append(words[idx]);
                }
                break;
            }
            line2.setLength(0);
            line2.append(candidate);
            idx++;
        }

        String secondLine = overflowed
                ? trimToWidth(line2.toString(), fm, limit)
                : line2.toString();

        if (secondLine.isEmpty()) {
            return "<html><nobr>"
                    + PaymentThemeHelper.escapeHtml(line1.toString())
                    + "</nobr></html>";
        }
        return "<html><nobr>"
                + PaymentThemeHelper.escapeHtml(line1.toString())
                + "</nobr><br><nobr>"
                + PaymentThemeHelper.escapeHtml(secondLine)
                + "</nobr></html>";
    }

    private int measureTextWidth(FontMetrics fm, String text) {
        return (int) Math.ceil(fm.stringWidth(text) * 1.06) + 2;
    }

    private String trimToWidth(String text, FontMetrics fm, int limit) {
        String ellipsis = "...";
        if (measureTextWidth(fm, text + ellipsis) <= limit) {
            return text + ellipsis;
        }
        String trimmed = text;
        while (!trimmed.isEmpty() && measureTextWidth(fm, trimmed + ellipsis) > limit) {
            trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
        }
        return trimmed + ellipsis;
    }

    private Color selectFallbackColor(int index) {
        Color[] palette = {
                Theme.PRIMARY,
                PaymentThemeHelper.darken(Theme.SUCCESS, 0.72),
                PaymentThemeHelper.darken(Theme.WARNING, 0.75),
                PaymentThemeHelper.darken(Theme.TEXT, 0.90)
        };
        return palette[Math.abs(index) % palette.length];
    }

    private Icon createSearchIcon() {
        int size = 16;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.MUTED);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Double(2.5, 2.5, 8.5, 8.5));
        g2.draw(new Line2D.Double(10.0, 10.0, 13.5, 13.5));
        g2.dispose();
        return new ImageIcon(img);
    }

    private String safeString(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value;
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

    private record GridMetrics(
            int columns,
            int cardWidth,
            int leftMargin,
            int rightMargin,
            int filterSideMargin
    ) {}

    private static final class ViewportContentPanel extends JPanel implements Scrollable {
        private ViewportContentPanel() {
            super(new BorderLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(36, visibleRect.height - 36);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            Container parent = getParent();
            return parent != null && getPreferredSize().height < parent.getHeight();
        }
    }

    private static final class PosterPanel extends JPanel {
        private final Icon posterIcon;
        private final String fallbackTitle;
        private final Color fallbackColor;
        private final int posterWidth;
        private final int posterHeight;
        private boolean hovered;

        private PosterPanel(
                Icon posterIcon,
                String fallbackTitle,
                Color fallbackColor,
                int posterWidth,
                int posterHeight
        ) {
            this.posterIcon = posterIcon;
            this.fallbackTitle = fallbackTitle;
            this.fallbackColor = fallbackColor;
            this.posterWidth = posterWidth;
            this.posterHeight = posterHeight;
            setOpaque(false);
            setPreferredSize(new Dimension(posterWidth, posterHeight));
        }

        private void setHovered(boolean hovered) {
            if (this.hovered != hovered) {
                this.hovered = hovered;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            int drawW = Math.min(posterWidth, getWidth());
            int drawH = Math.min(posterHeight, getHeight());
            int x = Math.max(0, (getWidth() - drawW) / 2);
            int y = 0;

            if (posterIcon != null) {
                posterIcon.paintIcon(this, g2, x, y);
            } else {
                g2.setColor(fallbackColor);
                g2.fill(new RoundRectangle2D.Double(
                        x, y, drawW, drawH, POSTER_RADIUS, POSTER_RADIUS
                ));
                paintFallbackTitle(g2, x, y, drawW, drawH);
            }

            if (hovered) {
                g2.setColor(Theme.PRIMARY);
                g2.setStroke(new BasicStroke(2.0f));
                g2.draw(new RoundRectangle2D.Double(
                        x + 1.0,
                        y + 1.0,
                        drawW - 2.0,
                        drawH - 2.0,
                        POSTER_RADIUS,
                        POSTER_RADIUS
                ));
            } else {
                g2.setColor(PaymentThemeHelper.borderColor());
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(new RoundRectangle2D.Double(
                        x + 0.5,
                        y + 0.5,
                        drawW - 1.0,
                        drawH - 1.0,
                        POSTER_RADIUS,
                        POSTER_RADIUS
                ));
            }
            g2.dispose();
        }

        private void paintFallbackTitle(Graphics2D g2, int x, int y, int width, int height) {
            g2.setColor(Theme.CARD);
            g2.setFont(Theme.BODY.deriveFont(Font.BOLD, 12f));
            FontMetrics fm = g2.getFontMetrics();
            String text = fallbackTitle == null ? "" : fallbackTitle.trim();
            int maxW = Math.max(20, width - 16);
            if (fm.stringWidth(text) > maxW) {
                while (text.length() > 1 && fm.stringWidth(text + "...") > maxW) {
                    text = text.substring(0, text.length() - 1).trim();
                }
                text = text + "...";
            }
            int tx = x + (width - fm.stringWidth(text)) / 2;
            int ty = y + (height - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, tx, ty);
        }
    }
}
