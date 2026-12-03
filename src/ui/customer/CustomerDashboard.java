package ui.customer;

import ui.payment.PaymentThemeHelper;
import util.Theme;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Locale;

public class CustomerDashboard {
    private static final int WINDOW_WIDTH = 900;
    private static final int WINDOW_HEIGHT = 600;
    private static final int NAV_HEIGHT = 56;
    private static final long MENU_REOPEN_GUARD_MS = 180L;

    private enum ActiveTab {
        BROWSE,
        BOOKINGS,
        PROFILE
    }

    private JPanel mainPanel;
    private JPanel navBarPanel;
    private JLabel brandLbl;
    private JPanel navTabsPanel;
    private JButton browseTabBtn;
    private JButton bookingsTabBtn;
    private JPanel avatarWrapPanel;
    private JButton avatarBtn;
    private JPanel contentPanel;

    private final CustomerContext context;
    private ActiveTab activeTab = ActiveTab.BROWSE;
    private boolean accountMenuOpen;
    private boolean avatarHovered;
    private long lastMenuClosedAt;

    private JPopupMenu accountMenu;
    private JLabel menuAvatarLbl;
    private JLabel menuNameLbl;
    private JLabel menuEmailLbl;

    public CustomerDashboard(CustomerContext context) {
        this.context = context;
        applyStyles();
        buildAccountMenu();
        bindEvents();
        showTab(ActiveTab.BROWSE);
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void applyStyles() {
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));

        navBarPanel.setBackground(Theme.CARD);
        navBarPanel.setPreferredSize(new Dimension(WINDOW_WIDTH, NAV_HEIGHT));
        navBarPanel.setBorder(BorderFactory.createMatteBorder(
                0, 0, 1, 0, PaymentThemeHelper.borderColor()
        ));

        navTabsPanel.setOpaque(false);
        avatarWrapPanel.setOpaque(false);
        contentPanel.setBackground(Theme.BACKGROUND);

        brandLbl.setText("Callisto");
        brandLbl.setFont(Theme.TITLE);
        brandLbl.setForeground(Theme.PRIMARY);
        brandLbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        initTabButton(browseTabBtn, "Browse Movies");
        initTabButton(bookingsTabBtn, "My Bookings");

        avatarBtn.setText("");
        avatarBtn.setContentAreaFilled(false);
        avatarBtn.setBorderPainted(false);
        avatarBtn.setFocusPainted(false);
        avatarBtn.setOpaque(false);
        avatarBtn.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 2));
        avatarBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        avatarBtn.setToolTipText("Account");
    }

    private void initTabButton(JButton btn, String label) {
        btn.setText(label);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setHorizontalTextPosition(SwingConstants.LEFT);
        btn.setIconTextGap(6);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void buildAccountMenu() {
        accountMenu = new JPopupMenu();
        accountMenu.setBackground(Theme.CARD);
        accountMenu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PaymentThemeHelper.borderColor(), 1, true),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        JPanel headerPanel = new JPanel(new BorderLayout(10, 0));
        headerPanel.setBackground(Theme.CARD);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 8, 12));

        menuAvatarLbl = new JLabel();
        menuNameLbl = new JLabel();
        menuNameLbl.setFont(Theme.BODY.deriveFont(Font.BOLD));
        menuNameLbl.setForeground(Theme.TEXT);

        menuEmailLbl = new JLabel();
        menuEmailLbl.setFont(Theme.SMALL);
        menuEmailLbl.setForeground(Theme.MUTED);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(menuNameLbl);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(menuEmailLbl);
        textPanel.add(Box.createHorizontalStrut(150));

        headerPanel.add(menuAvatarLbl, BorderLayout.WEST);
        headerPanel.add(textPanel, BorderLayout.CENTER);
        accountMenu.add(headerPanel);

        JSeparator divider = new JSeparator();
        divider.setForeground(PaymentThemeHelper.borderColor());
        accountMenu.add(divider);

        JMenuItem profileItem = createMenuItem(
                "My Profile",
                Theme.TEXT,
                Theme.BODY,
                createProfileIcon(Theme.MUTED)
        );
        profileItem.addActionListener(e -> showTab(ActiveTab.PROFILE));

        JMenuItem logoutItem = createMenuItem(
                "Log out",
                Theme.DANGER,
                Theme.BODY.deriveFont(Font.BOLD),
                createLogoutIcon(Theme.DANGER)
        );
        logoutItem.addActionListener(e -> handleLogout());

        accountMenu.add(profileItem);
        accountMenu.add(logoutItem);

        accountMenu.addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                accountMenuOpen = true;
                refreshAvatarIcon();
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                accountMenuOpen = false;
                lastMenuClosedAt = System.currentTimeMillis();
                refreshAvatarIcon();
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                accountMenuOpen = false;
                lastMenuClosedAt = System.currentTimeMillis();
                refreshAvatarIcon();
            }
        });
    }

    private JMenuItem createMenuItem(String text, Color foreground, Font font, Icon icon) {
        JMenuItem item = new JMenuItem(text, icon);
        item.setFont(font);
        item.setForeground(foreground);
        item.setBackground(Theme.CARD);
        item.setIconTextGap(10);
        item.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 14));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return item;
    }

    private void bindEvents() {
        brandLbl.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (activeTab != ActiveTab.BROWSE) {
                    showTab(ActiveTab.BROWSE);
                }
            }
        });

        browseTabBtn.addActionListener(e -> showTab(ActiveTab.BROWSE));
        bookingsTabBtn.addActionListener(e -> showTab(ActiveTab.BOOKINGS));

        attachTabHover(browseTabBtn, ActiveTab.BROWSE);
        attachTabHover(bookingsTabBtn, ActiveTab.BOOKINGS);

        avatarBtn.addActionListener(e -> toggleAccountMenu());
        avatarBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                avatarHovered = true;
                refreshAvatarIcon();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                avatarHovered = false;
                refreshAvatarIcon();
            }
        });
    }

    private void attachTabHover(JButton btn, ActiveTab tab) {
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (activeTab != tab) {
                    btn.setForeground(Theme.TEXT);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (activeTab != tab) {
                    btn.setForeground(Theme.MUTED);
                }
            }
        });
    }

    private void toggleAccountMenu() {
        long elapsed = System.currentTimeMillis() - lastMenuClosedAt;
        if (accountMenu.isVisible() || elapsed < MENU_REOPEN_GUARD_MS) {
            return;
        }
        refreshAccountMenuData();
        int popupWidth = accountMenu.getPreferredSize().width;
        int x = avatarBtn.getWidth() - popupWidth;
        int y = avatarBtn.getHeight() + 6;
        accountMenu.show(avatarBtn, x, y);
    }

    private void showTab(ActiveTab tab) {
        activeTab = tab;
        refreshHeaderState();

        JPanel targetPanel;
        String windowTitle;
        if (tab == ActiveTab.BOOKINGS) {
            targetPanel = new MyBookings(context, this::refreshHeaderState).getMainPanel();
            windowTitle = "Movie Ticket Booking System - My Bookings";
        } else if (tab == ActiveTab.PROFILE) {
            targetPanel = new MyProfile(context, this::refreshHeaderState).getMainPanel();
            windowTitle = "Movie Ticket Booking System - My Profile";
        } else {
            targetPanel = new BrowseMovies(context).getMainPanel();
            windowTitle = "Movie Ticket Booking System - Browse Movies";
        }

        contentPanel.removeAll();
        contentPanel.add(targetPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();

        updateWindowTitle(windowTitle);
    }

    public void refreshHeaderState() {
        styleTabState(browseTabBtn, activeTab == ActiveTab.BROWSE);
        styleTabState(bookingsTabBtn, activeTab == ActiveTab.BOOKINGS);
        refreshBookingsBadge();
        refreshAvatarIcon();
        refreshAccountMenuData();
    }

    private void styleTabState(JButton btn, boolean active) {
        Color underline = active ? Theme.PRIMARY : Theme.CARD;
        Border border = BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, underline),
                BorderFactory.createEmptyBorder(0, 4, 0, 4)
        );
        btn.setBorder(border);
        btn.setFont(active ? Theme.BODY.deriveFont(Font.BOLD) : Theme.BODY);
        btn.setForeground(active ? Theme.PRIMARY : Theme.MUTED);
    }

    private void refreshBookingsBadge() {
        int activeCount = countActiveTickets();
        if (activeCount <= 0) {
            bookingsTabBtn.setIcon(null);
            return;
        }
        boolean active = activeTab == ActiveTab.BOOKINGS;
        bookingsTabBtn.setIcon(createCountBadgeIcon(activeCount, active));
    }

    private void refreshAvatarIcon() {
        String initials = getInitials(resolveCustomerName());
        boolean highlighted = activeTab == ActiveTab.PROFILE || accountMenuOpen;
        avatarBtn.setIcon(createAvatarTriggerIcon(
                initials,
                highlighted,
                avatarHovered,
                accountMenuOpen
        ));
    }

    private void refreshAccountMenuData() {
        if (menuNameLbl == null || menuEmailLbl == null || menuAvatarLbl == null) {
            return;
        }
        String name = resolveCustomerName();
        String email = resolveCustomerEmail();
        menuAvatarLbl.setIcon(createCircleAvatarIcon(getInitials(name), 30, true, false));
        menuNameLbl.setText(name);
        menuEmailLbl.setText(email);
        menuEmailLbl.setVisible(!email.isEmpty());
    }

    private void handleLogout() {
        if (context != null && context.getOnLogout() != null) {
            context.getOnLogout().run();
        }
    }

    private void updateWindowTitle(String title) {
        Window window = SwingUtilities.getWindowAncestor(mainPanel);
        if (window instanceof JFrame frame) {
            frame.setTitle(title);
        }
    }

    private int countActiveTickets() {
        if (context == null || context.getBookings() == null) {
            return 0;
        }
        int total = 0;
        for (CustomerContext.BookingItem booking : context.getBookings()) {
            if (booking != null
                    && "Confirmed".equalsIgnoreCase(booking.status())
                    && booking.seats() != null) {
                total += booking.seats().size();
            }
        }
        return total;
    }

    private String resolveCustomerName() {
        if (context != null
                && context.getCustomerName() != null
                && !context.getCustomerName().isBlank()) {
            return context.getCustomerName().trim();
        }
        return "Customer";
    }

    private String resolveCustomerEmail() {
        if (context != null && context.getEmail() != null) {
            return context.getEmail().trim();
        }
        return "";
    }

    private String getInitials(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "C";
        }
        String[] parts = fullName.trim().split("\\s+");
        String firstInitial = parts[0].substring(0, 1);
        if (parts.length == 1) {
            return firstInitial.toUpperCase(Locale.ROOT);
        }
        String lastInitial = parts[parts.length - 1].substring(0, 1);
        return (firstInitial + lastInitial).toUpperCase(Locale.ROOT);
    }

    private Icon createAvatarTriggerIcon(
            String initials,
            boolean highlighted,
            boolean hovered,
            boolean open
    ) {
        int circleDiameter = 34;
        int ringPad = 2;
        int circleBox = circleDiameter + ringPad * 2;
        int gap = 4;
        int chevronSize = 16;
        int totalWidth = circleBox + gap + chevronSize;
        int totalHeight = circleBox;

        BufferedImage img = new BufferedImage(totalWidth, totalHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        enableSmoothing(g2);

        ImageIcon circle = createCircleAvatarIcon(initials, circleDiameter, highlighted, hovered);
        circle.paintIcon(null, g2, ringPad, ringPad);

        if (highlighted) {
            g2.setColor(PaymentThemeHelper.tint(Theme.PRIMARY, 0.50));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new Ellipse2D.Double(1.0, 1.0, circleBox - 2.0, circleBox - 2.0));
        }

        Color chevronColor = (highlighted || hovered) ? Theme.PRIMARY : Theme.MUTED;
        ImageIcon chevron = PaymentThemeHelper.createDropDownIcon(open ? 180.0 : 0.0, chevronColor);
        int chevronY = (totalHeight - chevron.getIconHeight()) / 2;
        chevron.paintIcon(null, g2, circleBox + gap, chevronY);

        g2.dispose();
        return new ImageIcon(img);
    }

    private ImageIcon createCircleAvatarIcon(
            String initials,
            int diameter,
            boolean solidPrimary,
            boolean hovered
    ) {
        BufferedImage img = new BufferedImage(diameter, diameter, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        enableSmoothing(g2);

        Color fill = solidPrimary
                ? Theme.PRIMARY
                : PaymentThemeHelper.tint(Theme.PRIMARY, hovered ? 0.78 : 0.86);
        Color ink = solidPrimary ? Theme.CARD : Theme.PRIMARY;

        g2.setColor(fill);
        g2.fill(new Ellipse2D.Double(0.5, 0.5, diameter - 1.0, diameter - 1.0));

        if (!solidPrimary) {
            g2.setColor(PaymentThemeHelper.tint(Theme.PRIMARY, 0.58));
            g2.setStroke(new BasicStroke(1.0f));
            g2.draw(new Ellipse2D.Double(0.5, 0.5, diameter - 1.0, diameter - 1.0));
        }

        Font font = Theme.SMALL.deriveFont(Font.BOLD, diameter >= 34 ? 12.5f : 11.5f);
        g2.setFont(font);
        g2.setColor(ink);
        FontMetrics fm = g2.getFontMetrics();
        int textX = (diameter - fm.stringWidth(initials)) / 2;
        int textY = (diameter - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(initials, textX, textY);

        g2.dispose();
        return new ImageIcon(img);
    }

    private Icon createCountBadgeIcon(int count, boolean active) {
        String text = count > 99 ? "99+" : String.valueOf(count);
        Font font = Theme.SMALL.deriveFont(Font.BOLD, 10.5f);

        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pg = probe.createGraphics();
        FontMetrics fm = pg.getFontMetrics(font);
        int textWidth = fm.stringWidth(text);
        pg.dispose();

        int height = 18;
        int width = Math.max(height, textWidth + 12);

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        enableSmoothing(g2);

        Color fill = active ? Theme.PRIMARY : PaymentThemeHelper.tint(Theme.PRIMARY, 0.86);
        Color ink = active ? Theme.CARD : Theme.PRIMARY;

        g2.setColor(fill);
        g2.fill(new RoundRectangle2D.Double(0, 0, width, height, height, height));

        g2.setFont(font);
        g2.setColor(ink);
        FontMetrics drawFm = g2.getFontMetrics();
        int textX = (width - drawFm.stringWidth(text)) / 2;
        int textY = (height - drawFm.getHeight()) / 2 + drawFm.getAscent();
        g2.drawString(text, textX, textY);

        g2.dispose();
        return new ImageIcon(img);
    }

    private Icon createProfileIcon(Color color) {
        int size = 16;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Double(5.0, 2.2, 6.0, 6.0));
        g2.draw(new Arc2D.Double(2.5, 9.5, 11.0, 8.0, 15.0, 150.0, Arc2D.OPEN));
        g2.dispose();
        return new ImageIcon(img);
    }

    private Icon createLogoutIcon(Color color) {
        int size = 16;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        Path2D door = new Path2D.Double();
        door.moveTo(8.5, 2.5);
        door.lineTo(3.5, 2.5);
        door.lineTo(3.5, 13.5);
        door.lineTo(8.5, 13.5);
        g2.draw(door);

        Path2D arrow = new Path2D.Double();
        arrow.moveTo(6.8, 8.0);
        arrow.lineTo(13.2, 8.0);
        arrow.moveTo(10.8, 5.5);
        arrow.lineTo(13.2, 8.0);
        arrow.lineTo(10.8, 10.5);
        g2.draw(arrow);

        g2.dispose();
        return new ImageIcon(img);
    }

    private void enableSmoothing(Graphics2D g2) {
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );
        g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );
    }
}
