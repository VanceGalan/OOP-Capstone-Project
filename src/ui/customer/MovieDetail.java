package ui.customer;

import model.Screening;
import service.SeatService;
import ui.payment.PaymentThemeHelper;
import util.PosterImageLoader;
import util.Theme;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class MovieDetail {
    private static final int WINDOW_WIDTH = 900;
    private static final int WINDOW_HEIGHT = 600;
    private static final int MIN_SIDE_MARGIN = 20;
    private static final int MAX_CONTENT_WIDTH = 960;
    private static final int POSTER_WIDTH = 124;
    private static final int POSTER_HEIGHT = 186;
    private static final int POSTER_RADIUS = 10;
    private static final int RATING_BADGE_HEIGHT = 18;
    private static final int DATE_TILE_WIDTH = 64;
    private static final int DATE_TILE_HEIGHT = 62;
    private static final int TIME_TILE_WIDTH = 120;
    private static final int TIME_TILE_HEIGHT = 50;

    private static final DateTimeFormatter DAY_NAME_FORMAT =
            DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);
    private static final DateTimeFormatter DAY_NUMBER_FORMAT =
            DateTimeFormatter.ofPattern("dd", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private JPanel mainPanel;
    private JScrollPane pageScroll;
    private JPanel scrollContentPanel;
    private JPanel headerRowPanel;
    private JButton backBtn;
    private JPanel cardsStackPanel;
    private JPanel heroCardPanel;
    private JPanel posterHolderPanel;
    private JPanel movieInfoPanel;
    private JPanel movieHeaderPanel;
    private JTextArea movieTitleArea;
    private JPanel metaRowPanel;
    private JSeparator heroDivider;
    private JPanel synopsisSectionPanel;
    private JLabel synopsisHeadingLbl;
    private JTextArea synopsisArea;
    private JPanel showtimesCardPanel;
    private JPanel showtimesHeaderPanel;
    private JLabel showtimesTitleLbl;
    private JLabel showtimesHintLbl;
    private JPanel showtimesBodyPanel;
    private JPanel dateSectionPanel;
    private JScrollPane dateStripScroll;
    private JPanel dateStripPanel;
    private JSeparator showtimesDivider;
    private JPanel hallsListPanel;

    private final CustomerContext context;
    private final CustomerContext.MovieItem movie;
    private final SeatService seatService = new SeatService();
    private final Map<LocalDate, List<CustomerContext.ScreeningItem>> screeningsByDate =
            new TreeMap<>();
    private final Map<LocalDate, JToggleButton> dateButtons = new LinkedHashMap<>();

    private ViewportContentPanel viewportContentPanel;
    private LocalDate selectedDate;
    private int lastLeftMargin = -1;
    private int lastRightMargin = -1;

    public MovieDetail(CustomerContext context) {
        this.context = context;
        this.movie = context == null ? null : context.getSelectedMovie();
        buildUi();
        if (movie == null) {
            showMissingMovieState();
            return;
        }
        populateMovieHero();
        loadShowtimes();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void buildUi() {
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));

        scrollContentPanel.setBackground(Theme.BACKGROUND);
        headerRowPanel.setOpaque(false);
        cardsStackPanel.setOpaque(false);

        PaymentThemeHelper.styleSecondaryButton(backBtn);
        backBtn.setText("← Back to Browse");
        backBtn.addActionListener(e -> navigate(
                new CustomerDashboard(context).getMainPanel(),
                "Movie Ticket Booking System - Browse Movies",
                WINDOW_WIDTH,
                WINDOW_HEIGHT
        ));

        stylePaddedCard(heroCardPanel, 16, 18);

        posterHolderPanel.setOpaque(false);
        movieInfoPanel.setOpaque(false);
        movieHeaderPanel.setOpaque(false);
        metaRowPanel.setOpaque(false);
        synopsisSectionPanel.setOpaque(false);

        movieTitleArea.setFont(Theme.TITLE);
        movieTitleArea.setForeground(Theme.TEXT);
        movieTitleArea.setOpaque(false);
        movieTitleArea.setEditable(false);
        movieTitleArea.setFocusable(false);
        movieTitleArea.setLineWrap(true);
        movieTitleArea.setWrapStyleWord(true);
        movieTitleArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        movieTitleArea.setRows(1);
        movieTitleArea.setColumns(1);

        heroDivider.setForeground(PaymentThemeHelper.borderColor());

        synopsisHeadingLbl.setText("SYNOPSIS");
        synopsisHeadingLbl.setFont(Theme.SMALL.deriveFont(Font.BOLD, 11f));
        synopsisHeadingLbl.setForeground(Theme.MUTED);

        synopsisArea.setFont(Theme.BODY);
        synopsisArea.setForeground(Theme.TEXT);
        synopsisArea.setOpaque(false);
        synopsisArea.setEditable(false);
        synopsisArea.setFocusable(false);
        synopsisArea.setLineWrap(true);
        synopsisArea.setWrapStyleWord(true);
        synopsisArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        synopsisArea.setRows(1);
        synopsisArea.setColumns(1);

        stylePaddedCard(showtimesCardPanel, 16, 18);

        showtimesHeaderPanel.setOpaque(false);
        showtimesBodyPanel.setOpaque(false);
        dateSectionPanel.setOpaque(false);

        showtimesTitleLbl.setText("Showtimes");
        showtimesTitleLbl.setFont(Theme.HEADING);
        showtimesTitleLbl.setForeground(Theme.TEXT);

        showtimesHintLbl.setText("Select a time to pick seats");
        showtimesHintLbl.setFont(Theme.SMALL);
        showtimesHintLbl.setForeground(Theme.MUTED);
        showtimesHintLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        dateStripPanel.setOpaque(false);
        dateStripPanel.setLayout(new BoxLayout(dateStripPanel, BoxLayout.X_AXIS));
        dateStripScroll.setBorder(BorderFactory.createEmptyBorder());
        dateStripScroll.setOpaque(false);
        dateStripScroll.getViewport().setOpaque(false);
        dateStripScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        dateStripScroll.getHorizontalScrollBar().setUnitIncrement(16);

        showtimesDivider.setForeground(PaymentThemeHelper.borderColor());

        hallsListPanel.setOpaque(false);
        hallsListPanel.setLayout(new BoxLayout(hallsListPanel, BoxLayout.Y_AXIS));

        viewportContentPanel = new ViewportContentPanel();
        viewportContentPanel.setBackground(Theme.BACKGROUND);
        viewportContentPanel.add(scrollContentPanel, BorderLayout.NORTH);

        pageScroll.setViewportView(viewportContentPanel);
        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        pageScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pageScroll.getViewport().setBackground(Theme.BACKGROUND);
        pageScroll.getVerticalScrollBar().setUnitIncrement(18);
        pageScroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateHorizontalMargins();
            }
        });

        applyMargins(MIN_SIDE_MARGIN, MIN_SIDE_MARGIN);
    }

    private void stylePaddedCard(JPanel panel, int padV, int padH) {
        PaymentThemeHelper.styleCardPanel(panel);
        Border outer = panel.getBorder();
        Border inner = BorderFactory.createEmptyBorder(padV, padH, padV, padH);
        panel.setBorder(outer != null ? BorderFactory.createCompoundBorder(outer, inner) : inner);
    }

    private void showMissingMovieState() {
        cardsStackPanel.removeAll();
        JLabel message = new JLabel(
                "No movie selected. Return to Browse Movies.",
                SwingConstants.CENTER
        );
        message.setFont(Theme.HEADING);
        message.setForeground(Theme.MUTED);
        message.setBorder(BorderFactory.createEmptyBorder(60, 16, 60, 16));
        cardsStackPanel.add(message, BorderLayout.CENTER);
        cardsStackPanel.revalidate();
        cardsStackPanel.repaint();
    }

    private void populateMovieHero() {
        posterHolderPanel.removeAll();
        Icon posterIcon = PosterImageLoader.loadCoverIcon(
                movie.posterPath(),
                POSTER_WIDTH,
                POSTER_HEIGHT,
                POSTER_RADIUS
        );
        PosterBox posterBox = new PosterBox(
                posterIcon,
                movie.title(),
                selectFallbackColor(movie.title())
        );
        posterHolderPanel.add(posterBox, BorderLayout.NORTH);

        movieTitleArea.setText(movie.title());

        metaRowPanel.removeAll();
        metaRowPanel.setLayout(new BoxLayout(metaRowPanel, BoxLayout.X_AXIS));
        JLabel ratingBadge = createRatingBadge(movie.rating());
        JLabel metaLbl = new JLabel(movie.meta());
        metaLbl.setFont(Theme.BODY);
        metaLbl.setForeground(Theme.MUTED);
        metaLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        metaRowPanel.add(ratingBadge);
        metaRowPanel.add(Box.createHorizontalStrut(10));
        metaRowPanel.add(metaLbl);
        metaRowPanel.add(Box.createHorizontalGlue());

        String synopsis = movie.synopsis() == null || movie.synopsis().isBlank()
                ? "No synopsis available for this movie."
                : movie.synopsis().trim();
        synopsisArea.setText(synopsis);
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
        badge.setFont(Theme.SMALL.deriveFont(Font.BOLD, 10.5f));
        badge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        return badge;
    }

    private void loadShowtimes() {
        screeningsByDate.clear();
        if (context == null || context.getScreeningService() == null || movie == null) {
            selectedDate = null;
            renderShowtimesSection();
            return;
        }

        List<Screening> screenings =
                context.getScreeningService().getScreeningsForMovie(movie.id());

        for (Screening screening : screenings) {
            if (screening.getShowDateTime() == null) {
                continue;
            }
            String screeningId = screening.getScreeningId();
            List<String> reservedSeats =
                    new ArrayList<>(seatService.getReservedSeatLabels(screeningId));
            int seatsLeft = seatService.getAvailableSeatCount(screeningId);
            String hall = (screening.getCinemaHall() == null || screening.getCinemaHall().isBlank())
                    ? "Cinema Hall"
                    : screening.getCinemaHall().trim();

            CustomerContext.ScreeningItem item = new CustomerContext.ScreeningItem(
                    screeningId,
                    screening.getMovieId(),
                    movie.title(),
                    screening.getShowDateTime(),
                    screening.getFormattedDateTime(),
                    hall,
                    screening.getPrice(),
                    seatsLeft,
                    screening.getStatus(),
                    reservedSeats
            );

            LocalDate date = screening.getShowDateTime().toLocalDate();
            screeningsByDate.computeIfAbsent(date, d -> new ArrayList<>()).add(item);
        }

        for (List<CustomerContext.ScreeningItem> dayItems : screeningsByDate.values()) {
            dayItems.sort(Comparator.comparing(CustomerContext.ScreeningItem::showDateTime));
        }

        if (screeningsByDate.isEmpty()) {
            selectedDate = null;
        } else if (selectedDate == null || !screeningsByDate.containsKey(selectedDate)) {
            selectedDate = screeningsByDate.keySet().iterator().next();
        }

        renderShowtimesSection();
    }

    private void renderShowtimesSection() {
        dateStripPanel.removeAll();
        dateButtons.clear();

        if (screeningsByDate.isEmpty()) {
            dateSectionPanel.setVisible(false);
            showtimesHintLbl.setVisible(false);
            renderEmptyShowtimes();
            return;
        }

        dateSectionPanel.setVisible(true);
        showtimesHintLbl.setVisible(true);

        ButtonGroup dateGroup = new ButtonGroup();
        int index = 0;
        for (LocalDate date : screeningsByDate.keySet()) {
            boolean selected = date.equals(selectedDate);
            JToggleButton tile = createDateTile(date, selected);
            tile.addActionListener(e -> {
                selectedDate = date;
                updateDateTileStyles();
                renderHallsForSelectedDate();
            });
            dateGroup.add(tile);
            dateButtons.put(date, tile);
            if (index > 0) {
                dateStripPanel.add(Box.createHorizontalStrut(8));
            }
            dateStripPanel.add(tile);
            index++;
        }
        dateStripPanel.add(Box.createHorizontalGlue());

        renderHallsForSelectedDate();
    }

    private JToggleButton createDateTile(LocalDate date, boolean selected) {
        JToggleButton btn = new JToggleButton();
        btn.setSelected(selected);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(DATE_TILE_WIDTH, DATE_TILE_HEIGHT));
        btn.setMinimumSize(new Dimension(DATE_TILE_WIDTH, DATE_TILE_HEIGHT));
        btn.setMaximumSize(new Dimension(DATE_TILE_WIDTH, DATE_TILE_HEIGHT));
        btn.setMargin(new Insets(3, 4, 3, 4));
        styleDateTile(btn, date, selected);
        return btn;
    }

    private void updateDateTileStyles() {
        for (Map.Entry<LocalDate, JToggleButton> entry : dateButtons.entrySet()) {
            boolean selected = entry.getKey().equals(selectedDate);
            entry.getValue().setSelected(selected);
            styleDateTile(entry.getValue(), entry.getKey(), selected);
        }
    }

    private void styleDateTile(JToggleButton btn, LocalDate date, boolean selected) {
        boolean isToday = date.equals(LocalDate.now());
        String topLabel = isToday ? "TODAY" : date.format(DAY_NAME_FORMAT).toUpperCase(Locale.ENGLISH);
        String monthLabel = date.format(MONTH_FORMAT).toUpperCase(Locale.ENGLISH);
        String dayNum = date.format(DAY_NUMBER_FORMAT);

        String topColor = PaymentThemeHelper.toHex(selected ? Theme.CARD : Theme.MUTED);
        String dayColor = PaymentThemeHelper.toHex(selected ? Theme.CARD : Theme.TEXT);

        btn.setText("<html><div style='text-align:center;line-height:1.05;'>"
                + "<span style='font-size:9px;font-weight:bold;color:" + topColor + ";'>"
                + topLabel + "</span><br>"
                + "<span style='font-size:9px;color:" + topColor + ";'>"
                + monthLabel + "</span><br>"
                + "<span style='font-size:14px;font-weight:bold;color:" + dayColor + ";'>"
                + dayNum + "</span></div></html>");

        if (selected) {
            String primaryHex = PaymentThemeHelper.toHex(Theme.PRIMARY);
            btn.setBackground(Theme.PRIMARY);
            btn.setForeground(Theme.CARD);
            btn.putClientProperty(
                    "FlatLaf.style",
                    "arc: 12; borderWidth: 1; borderColor: " + primaryHex
                            + "; selectedBackground: " + primaryHex
                            + "; selectedForeground: " + PaymentThemeHelper.toHex(Theme.CARD)
            );
        } else {
            String borderHex = PaymentThemeHelper.toHex(PaymentThemeHelper.borderColor());
            String hoverHex = PaymentThemeHelper.toHex(
                    PaymentThemeHelper.tint(Theme.PRIMARY, 0.92)
            );
            btn.setBackground(Theme.BACKGROUND);
            btn.setForeground(Theme.TEXT);
            btn.putClientProperty(
                    "FlatLaf.style",
                    "arc: 12; borderWidth: 1; borderColor: " + borderHex
                            + "; hoverBackground: " + hoverHex
            );
        }
    }

    private void renderHallsForSelectedDate() {
        hallsListPanel.removeAll();
        List<CustomerContext.ScreeningItem> dayScreenings = screeningsByDate.get(selectedDate);
        if (dayScreenings == null || dayScreenings.isEmpty()) {
            renderEmptyShowtimes();
            return;
        }

        Map<String, List<CustomerContext.ScreeningItem>> byHall =
                new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (CustomerContext.ScreeningItem item : dayScreenings) {
            byHall.computeIfAbsent(item.cinemaHall(), h -> new ArrayList<>()).add(item);
        }

        int groupIndex = 0;
        for (Map.Entry<String, List<CustomerContext.ScreeningItem>> entry : byHall.entrySet()) {
            if (groupIndex > 0) {
                hallsListPanel.add(Box.createVerticalStrut(14));
            }
            hallsListPanel.add(createHallGroupPanel(entry.getKey(), entry.getValue()));
            groupIndex++;
        }

        hallsListPanel.revalidate();
        hallsListPanel.repaint();
        showtimesCardPanel.revalidate();
        showtimesCardPanel.repaint();
    }

    private JPanel createHallGroupPanel(
            String hallName,
            List<CustomerContext.ScreeningItem> hallScreenings
    ) {
        JPanel group = new JPanel(new BorderLayout(0, 8));
        group.setOpaque(false);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);

        boolean uniformPrice = hasUniformPrice(hallScreenings);
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.X_AXIS));
        header.setOpaque(false);

        JLabel hallLbl = new JLabel(hallName);
        hallLbl.setFont(Theme.BODY.deriveFont(Font.BOLD, 14f));
        hallLbl.setForeground(Theme.TEXT);
        hallLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        header.add(hallLbl);

        if (uniformPrice) {
            JLabel priceLbl = new JLabel(
                    "·  " + PaymentThemeHelper.formatPeso(hallScreenings.get(0).price())
            );
            priceLbl.setFont(Theme.BODY);
            priceLbl.setForeground(Theme.MUTED);
            priceLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
            header.add(priceLbl);
        }
        header.add(Box.createHorizontalGlue());

        JPanel timesRow = new JPanel(new FlushWrapLayout(10, 10));
        timesRow.setOpaque(false);
        for (CustomerContext.ScreeningItem item : hallScreenings) {
            timesRow.add(createTimeButton(item, !uniformPrice));
        }

        group.add(header, BorderLayout.NORTH);
        group.add(timesRow, BorderLayout.CENTER);
        return group;
    }

    private JButton createTimeButton(
            CustomerContext.ScreeningItem item,
            boolean showPriceOnButton
    ) {
        boolean soldOut = item.seatsLeft() <= 0;
        String timeText = item.showDateTime().toLocalTime().format(TIME_FORMAT);
        String subText;
        if (soldOut) {
            subText = "Sold Out";
        } else if (showPriceOnButton) {
            subText = PaymentThemeHelper.formatPeso(item.price())
                    + " · " + item.seatsLeft() + " left";
        } else {
            subText = item.seatsLeft() == 1
                    ? "1 seat left"
                    : item.seatsLeft() + " seats left";
        }

        String timeColor = PaymentThemeHelper.toHex(soldOut ? Theme.MUTED : Theme.PRIMARY);
        String subColor = PaymentThemeHelper.toHex(Theme.MUTED);

        JButton btn = new JButton("<html><div style='text-align:center;line-height:1.15;'>"
                + "<span style='font-size:12px;font-weight:bold;color:" + timeColor + ";'>"
                + PaymentThemeHelper.escapeHtml(timeText) + "</span><br>"
                + "<span style='font-size:9px;color:" + subColor + ";'>"
                + PaymentThemeHelper.escapeHtml(subText) + "</span></div></html>");

        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(TIME_TILE_WIDTH, TIME_TILE_HEIGHT));
        btn.setMargin(new Insets(4, 8, 4, 8));
        btn.setToolTipText(item.cinemaHall() + " · " + PaymentThemeHelper.formatPeso(item.price())
                + " · " + subText);

        if (soldOut) {
            btn.setEnabled(false);
            btn.setBackground(Theme.BACKGROUND);
            btn.setCursor(Cursor.getDefaultCursor());
            btn.putClientProperty(
                    "FlatLaf.style",
                    "arc: 10; borderWidth: 1; borderColor: "
                            + PaymentThemeHelper.toHex(PaymentThemeHelper.borderColor())
                            + "; disabledBackground: "
                            + PaymentThemeHelper.toHex(Theme.BACKGROUND)
            );
        } else {
            Color softFill = PaymentThemeHelper.tint(Theme.PRIMARY, 0.93);
            Color hoverFill = PaymentThemeHelper.tint(Theme.PRIMARY, 0.84);
            Color borderColor = PaymentThemeHelper.tint(Theme.PRIMARY, 0.45);
            btn.setBackground(softFill);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.putClientProperty(
                    "FlatLaf.style",
                    "arc: 10; borderWidth: 1; borderColor: " + PaymentThemeHelper.toHex(borderColor)
                            + "; hoverBackground: " + PaymentThemeHelper.toHex(hoverFill)
                            + "; hoverBorderColor: " + PaymentThemeHelper.toHex(Theme.PRIMARY)
            );
            btn.addActionListener(e -> handleScreeningSelection(item));
        }
        return btn;
    }

    private void handleScreeningSelection(CustomerContext.ScreeningItem item) {
        if (item == null || item.seatsLeft() <= 0) {
            return;
        }
        if ("R-18".equalsIgnoreCase(movie.rating())
                && context != null
                && context.isUnderEighteen()) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Restricted — R-18. You must be 18 or older to book this movie (Age: "
                            + context.getAge() + ").",
                    "Age Restriction",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        if (context != null) {
            context.setSelectedScreening(item);
        }
        navigate(
                new SeatSelection(context).getMainPanel(),
                "Movie Ticket Booking System - Seat Selection",
                700,
                580
        );
    }

    private void renderEmptyShowtimes() {
        hallsListPanel.removeAll();
        JPanel emptyBox = new JPanel();
        emptyBox.setLayout(new BoxLayout(emptyBox, BoxLayout.Y_AXIS));
        emptyBox.setOpaque(false);
        emptyBox.setBorder(BorderFactory.createEmptyBorder(22, 12, 22, 12));

        JLabel title = new JLabel("No upcoming showtimes available");
        title.setFont(Theme.BODY.deriveFont(Font.BOLD, 14f));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Check back later for approved screening schedules.");
        subtitle.setFont(Theme.SMALL);
        subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        emptyBox.add(title);
        emptyBox.add(Box.createVerticalStrut(4));
        emptyBox.add(subtitle);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(emptyBox);
        hallsListPanel.add(centerWrap);

        hallsListPanel.revalidate();
        hallsListPanel.repaint();
    }

    private boolean hasUniformPrice(List<CustomerContext.ScreeningItem> items) {
        if (items == null || items.isEmpty()) {
            return false;
        }
        double first = items.get(0).price();
        for (int i = 1; i < items.size(); i++) {
            if (Math.abs(items.get(i).price() - first) > 0.009) {
                return false;
            }
        }
        return true;
    }

    private void updateHorizontalMargins() {
        int viewportWidth = pageScroll.getViewport().getWidth();
        int totalWidth = mainPanel.getWidth();
        if (viewportWidth <= 0) {
            return;
        }
        if (totalWidth <= 0) {
            totalWidth = viewportWidth;
        }

        int contentWidth = Math.min(totalWidth - MIN_SIDE_MARGIN * 2, MAX_CONTENT_WIDTH);
        contentWidth = Math.max(320, contentWidth);
        int sideMargin = Math.max(MIN_SIDE_MARGIN, (totalWidth - contentWidth) / 2);

        JScrollBar vBar = pageScroll.getVerticalScrollBar();
        int scrollbarWidth = (vBar != null && vBar.isVisible()) ? vBar.getWidth() : 0;
        int leftMargin = sideMargin;
        int rightMargin = Math.max(4, sideMargin - scrollbarWidth);

        if (leftMargin != lastLeftMargin || rightMargin != lastRightMargin) {
            applyMargins(leftMargin, rightMargin);
        }
    }

    private void applyMargins(int leftMargin, int rightMargin) {
        lastLeftMargin = leftMargin;
        lastRightMargin = rightMargin;
        viewportContentPanel.setBorder(BorderFactory.createEmptyBorder(
                12, leftMargin, 16, rightMargin
        ));
        viewportContentPanel.revalidate();
        viewportContentPanel.repaint();
    }

    private Color selectFallbackColor(String seed) {
        Color[] palette = {
                Theme.PRIMARY,
                PaymentThemeHelper.darken(Theme.SUCCESS, 0.72),
                PaymentThemeHelper.darken(Theme.WARNING, 0.75),
                PaymentThemeHelper.darken(Theme.TEXT, 0.90)
        };
        if (seed == null || seed.isBlank()) {
            return palette[0];
        }
        return palette[Math.abs(seed.hashCode()) % palette.length];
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

    private static final class PosterBox extends JPanel {
        private final Icon posterIcon;
        private final String fallbackTitle;
        private final Color fallbackColor;

        private PosterBox(Icon posterIcon, String fallbackTitle, Color fallbackColor) {
            this.posterIcon = posterIcon;
            this.fallbackTitle = fallbackTitle;
            this.fallbackColor = fallbackColor;
            setOpaque(false);
            setPreferredSize(new Dimension(POSTER_WIDTH, POSTER_HEIGHT));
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

            if (posterIcon != null) {
                posterIcon.paintIcon(this, g2, 0, 0);
            } else {
                g2.setColor(fallbackColor);
                g2.fill(new RoundRectangle2D.Double(
                        0, 0, POSTER_WIDTH, POSTER_HEIGHT, POSTER_RADIUS, POSTER_RADIUS
                ));
                paintFallbackTitle(g2);
            }

            g2.setColor(PaymentThemeHelper.borderColor());
            g2.setStroke(new BasicStroke(1.0f));
            g2.draw(new RoundRectangle2D.Double(
                    0.5, 0.5, POSTER_WIDTH - 1.0, POSTER_HEIGHT - 1.0, POSTER_RADIUS, POSTER_RADIUS
            ));
            g2.dispose();
        }

        private void paintFallbackTitle(Graphics2D g2) {
            g2.setColor(Theme.CARD);
            g2.setFont(Theme.BODY.deriveFont(Font.BOLD, 12f));
            FontMetrics fm = g2.getFontMetrics();
            String text = fallbackTitle == null ? "" : fallbackTitle.trim();
            int maxW = POSTER_WIDTH - 16;
            if (fm.stringWidth(text) > maxW) {
                while (text.length() > 1 && fm.stringWidth(text + "...") > maxW) {
                    text = text.substring(0, text.length() - 1).trim();
                }
                text = text + "...";
            }
            int tx = (POSTER_WIDTH - fm.stringWidth(text)) / 2;
            int ty = (POSTER_HEIGHT - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, tx, ty);
        }
    }

    private static final class FlushWrapLayout implements LayoutManager {
        private final int hgap;
        private final int vgap;

        private FlushWrapLayout(int hgap, int vgap) {
            this.hgap = hgap;
            this.vgap = vgap;
        }

        @Override
        public void addLayoutComponent(String name, Component comp) {
        }

        @Override
        public void removeLayoutComponent(Component comp) {
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return computeSize(target);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            return computeSize(target);
        }

        @Override
        public void layoutContainer(Container target) {
            synchronized (target.getTreeLock()) {
                Insets insets = target.getInsets();
                int maxWidth = Math.max(1, target.getWidth() - insets.left - insets.right);
                int x = insets.left;
                int y = insets.top;
                int rowHeight = 0;

                for (int i = 0; i < target.getComponentCount(); i++) {
                    Component comp = target.getComponent(i);
                    if (!comp.isVisible()) {
                        continue;
                    }
                    Dimension d = comp.getPreferredSize();
                    if (x > insets.left && (x - insets.left) + d.width > maxWidth) {
                        x = insets.left;
                        y += rowHeight + vgap;
                        rowHeight = 0;
                    }
                    comp.setBounds(x, y, d.width, d.height);
                    x += d.width + hgap;
                    rowHeight = Math.max(rowHeight, d.height);
                }
            }
        }

        private Dimension computeSize(Container target) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getWidth();
                Container p = target.getParent();
                while (targetWidth <= 0 && p != null) {
                    targetWidth = p.getWidth();
                    p = p.getParent();
                }
                if (targetWidth <= 0) {
                    targetWidth = 600;
                }

                Insets insets = target.getInsets();
                int maxWidth = Math.max(1, targetWidth - insets.left - insets.right);
                int x = 0;
                int totalHeight = 0;
                int rowHeight = 0;
                int maxRowWidth = 0;

                for (int i = 0; i < target.getComponentCount(); i++) {
                    Component comp = target.getComponent(i);
                    if (!comp.isVisible()) {
                        continue;
                    }
                    Dimension d = comp.getPreferredSize();
                    if (x > 0 && x + d.width > maxWidth) {
                        maxRowWidth = Math.max(maxRowWidth, x - hgap);
                        totalHeight += rowHeight + vgap;
                        x = 0;
                        rowHeight = 0;
                    }
                    x += d.width + hgap;
                    rowHeight = Math.max(rowHeight, d.height);
                }

                if (x > 0) {
                    maxRowWidth = Math.max(maxRowWidth, x - hgap);
                }
                totalHeight += rowHeight;
                return new Dimension(
                        maxRowWidth + insets.left + insets.right,
                        totalHeight + insets.top + insets.bottom
                );
            }
        }
    }
}
