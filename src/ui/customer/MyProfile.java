package ui.customer;

import com.formdev.flatlaf.FlatClientProperties;
import model.User;
import service.AuthService;
import ui.payment.PaymentThemeHelper;
import util.Theme;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.time.Month;
import java.time.Period;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class MyProfile {
    private static final int MIN_SIDE_MARGIN = 20;
    private static final int MAX_CONTENT_WIDTH = 740;
    private static final int AVATAR_SIZE = 56;
    private static final DateTimeFormatter BIRTHDATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    private JPanel mainPanel;
    private JScrollPane pageScroll;
    private JPanel scrollContentPanel;

    private JPanel profileCardPanel;
    private JLabel avatarLbl;
    private JLabel nameLbl;
    private JLabel headerEmailLbl;
    private JPanel metaBadgesPanel;
    private JLabel customerIdBadgeLbl;
    private JLabel roleBadgeLbl;
    private JLabel birthSummaryLbl;

    private JPanel personalCardPanel;
    private JLabel personalTitleLbl;
    private JButton editProfileBtn;
    private JSeparator personalDivider;
    private JLabel firstNameLbl;
    private JLabel lastNameLbl;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JLabel birthdateLbl;
    private JTextField birthdateReadOnlyField;
    private JPanel birthdatePickerPanel;
    private JComboBox<String> monthCombo;
    private JComboBox<String> dayCombo;
    private JComboBox<String> yearCombo;
    private JLabel birthdateHintLbl;
    private JPanel profileActionsPanel;
    private JButton cancelProfileBtn;
    private JButton saveProfileBtn;

    private JPanel emailCardPanel;
    private JLabel emailTitleLbl;
    private JButton editEmailBtn;
    private JSeparator emailDivider;
    private JLabel newEmailLbl;
    private JTextField newEmailField;
    private JPanel emailActionsPanel;
    private JButton cancelEmailBtn;
    private JButton saveEmailBtn;

    private JPanel passwordCardPanel;
    private JLabel passwordTitleLbl;
    private JButton editPassBtn;
    private JSeparator passwordDivider;
    private JLabel oldPassLbl;
    private JPasswordField oldPassField;
    private JLabel newPassLbl;
    private JLabel confirmPassLbl;
    private JPasswordField newPassField;
    private JPasswordField confirmPassField;
    private JPanel passwordActionsPanel;
    private JButton cancelPassBtn;
    private JButton savePassBtn;

    private final CustomerContext context;
    private final Runnable onProfileUpdated;

    private CustomerUiHelper.ViewportContentPanel viewportContentPanel;
    private int lastLeftMargin = -1;
    private int lastRightMargin = -1;
    private String savedFirstName = "";
    private String savedLastName = "";
    private String savedEmail = "";
    private LocalDate savedBirthdate;

    public MyProfile() {
        this(null, null);
    }

    public MyProfile(CustomerContext context) {
        this(context, null);
    }

    public MyProfile(CustomerContext context, Runnable onProfileUpdated) {
        this.context = context;
        this.onProfileUpdated = onProfileUpdated;
        applyStyles();
        initCombos();
        loadUserData();
        bindEvents();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void applyStyles() {
        mainPanel.setBackground(Theme.BACKGROUND);
        scrollContentPanel.setBackground(Theme.BACKGROUND);

        for (JPanel card : new JPanel[]{
                profileCardPanel, personalCardPanel, emailCardPanel, passwordCardPanel
        }) {
            CustomerUiHelper.stylePaddedCard(card, 18, 22);
        }

        styleHeroSection();
        styleCardHeaders();
        styleFieldLabels();
        styleInputs();
        styleButtons();
        configureScrollViewport();

        setProfileEditing(false);
        setEmailEditing(false);
        setPasswordEditing(false);
    }

    private void styleHeroSection() {
        nameLbl.setFont(Theme.TITLE);
        nameLbl.setForeground(Theme.TEXT);

        headerEmailLbl.setFont(Theme.BODY);
        headerEmailLbl.setForeground(Theme.MUTED);

        metaBadgesPanel.setLayout(new CustomerUiHelper.FlushWrapLayout(8, 6));
        metaBadgesPanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        stylePillBadge(
                customerIdBadgeLbl,
                PaymentThemeHelper.tint(Theme.PRIMARY, 0.88),
                PaymentThemeHelper.tint(Theme.PRIMARY, 0.65),
                Theme.PRIMARY
        );
        stylePillBadge(
                roleBadgeLbl,
                Theme.BACKGROUND,
                PaymentThemeHelper.borderColor(),
                Theme.MUTED
        );

        birthSummaryLbl.setFont(Theme.SMALL);
        birthSummaryLbl.setForeground(Theme.MUTED);
        birthSummaryLbl.setBorder(BorderFactory.createEmptyBorder(3, 2, 3, 0));
    }

    private void stylePillBadge(JLabel badge, Color fill, Color border, Color text) {
        badge.setOpaque(true);
        badge.setBackground(fill);
        badge.setForeground(text);
        badge.setFont(Theme.SMALL.deriveFont(Font.BOLD));
        badge.putClientProperty(
                FlatClientProperties.STYLE,
                "arc: 999; border: 3,10,3,10," + PaymentThemeHelper.toHex(border) + ",1,999"
        );
    }

    private void styleCardHeaders() {
        passwordTitleLbl.setText("Password & Security");
        for (JLabel title : new JLabel[]{personalTitleLbl, emailTitleLbl, passwordTitleLbl}) {
            title.setFont(Theme.HEADING);
            title.setForeground(Theme.TEXT);
        }
        Color dividerColor = PaymentThemeHelper.borderColor();
        personalDivider.setForeground(dividerColor);
        emailDivider.setForeground(dividerColor);
        passwordDivider.setForeground(dividerColor);
    }

    private void styleFieldLabels() {
        for (JLabel label : new JLabel[]{
                firstNameLbl, lastNameLbl, birthdateLbl,
                newEmailLbl, oldPassLbl, newPassLbl, confirmPassLbl
        }) {
            label.setFont(Theme.SMALL.deriveFont(Font.BOLD, 12f));
            label.setForeground(Theme.TEXT);
        }
        Border rowGap = BorderFactory.createEmptyBorder(6, 0, 0, 0);
        birthdateLbl.setBorder(rowGap);
        newPassLbl.setBorder(rowGap);
        confirmPassLbl.setBorder(rowGap);

        birthdateHintLbl.setFont(Theme.SMALL);
        birthdateHintLbl.setForeground(Theme.MUTED);
    }

    private void styleInputs() {
        PaymentThemeHelper.styleInput(firstNameField, "Enter first name");
        PaymentThemeHelper.styleInput(lastNameField, "Enter last name");
        PaymentThemeHelper.styleInput(newEmailField, "you@example.com");
        PaymentThemeHelper.styleInput(oldPassField, "Enter current password");
        PaymentThemeHelper.styleInput(newPassField, "At least 8 characters");
        PaymentThemeHelper.styleInput(confirmPassField, "Re-enter new password");

        PaymentThemeHelper.styleInput(birthdateReadOnlyField, "");
        birthdateReadOnlyField.setEditable(false);
        birthdateReadOnlyField.setFocusable(false);
        birthdateReadOnlyField.setBackground(Theme.BACKGROUND);
        birthdateReadOnlyField.setForeground(Theme.MUTED);
        birthdateReadOnlyField.putClientProperty(
                FlatClientProperties.TEXT_FIELD_TRAILING_ICON,
                createLockIcon(Theme.MUTED)
        );

        for (JComboBox<String> combo : List.of(monthCombo, dayCombo, yearCombo)) {
            PaymentThemeHelper.styleInput(combo, null);
        }
    }

    private void styleButtons() {
        Insets compactMargin = new Insets(5, 14, 5, 14);
        Insets actionMargin = new Insets(6, 16, 6, 16);

        for (JButton editBtn : new JButton[]{editProfileBtn, editEmailBtn, editPassBtn}) {
            PaymentThemeHelper.styleSecondaryButton(editBtn);
            editBtn.setMargin(compactMargin);
        }
        for (JButton cancelBtn : new JButton[]{
                cancelProfileBtn, cancelEmailBtn, cancelPassBtn
        }) {
            PaymentThemeHelper.styleSecondaryButton(cancelBtn);
            cancelBtn.setMargin(actionMargin);
        }
        for (JButton saveBtn : new JButton[]{saveProfileBtn, saveEmailBtn, savePassBtn}) {
            PaymentThemeHelper.stylePrimaryButton(saveBtn);
            saveBtn.setMargin(actionMargin);
        }
    }

    private void configureScrollViewport() {
        viewportContentPanel = new CustomerUiHelper.ViewportContentPanel();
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

    private void updateHorizontalMargins() {
        int viewportWidth = pageScroll.getViewport().getWidth();
        if (viewportWidth <= 0) {
            return;
        }
        int totalWidth = mainPanel.getWidth() > 0 ? mainPanel.getWidth() : viewportWidth;
        int contentWidth = Math.max(320, Math.min(totalWidth - MIN_SIDE_MARGIN * 2, MAX_CONTENT_WIDTH));
        int sideMargin = Math.max(MIN_SIDE_MARGIN, (totalWidth - contentWidth) / 2);

        JScrollBar vBar = pageScroll.getVerticalScrollBar();
        int barWidth = (vBar != null && vBar.isVisible()) ? vBar.getWidth() : 0;
        int rightMargin = Math.max(4, sideMargin - barWidth);

        if (sideMargin != lastLeftMargin || rightMargin != lastRightMargin) {
            applyMargins(sideMargin, rightMargin);
        }
    }

    private void applyMargins(int leftMargin, int rightMargin) {
        lastLeftMargin = leftMargin;
        lastRightMargin = rightMargin;
        viewportContentPanel.setBorder(BorderFactory.createEmptyBorder(
                16, leftMargin, 24, rightMargin
        ));
        refreshLayout();
    }

    private void setProfileEditing(boolean editing) {
        styleEditableField(firstNameField, editing);
        styleEditableField(lastNameField, editing);
        refreshBirthdateSection(editing);
        editProfileBtn.setVisible(!editing);
        profileActionsPanel.setVisible(editing);
        refreshLayout();
    }

    private void setEmailEditing(boolean editing) {
        styleEditableField(newEmailField, editing);
        editEmailBtn.setVisible(!editing);
        emailActionsPanel.setVisible(editing);
        refreshLayout();
    }

    private void setPasswordEditing(boolean editing) {
        for (JPasswordField field : new JPasswordField[]{
                oldPassField, newPassField, confirmPassField
        }) {
            field.setEnabled(editing);
            field.setEditable(editing);
            field.setBackground(editing ? Theme.CARD : Theme.BACKGROUND);
            field.putClientProperty(
                    FlatClientProperties.STYLE,
                    editing ? "arc: 10; showRevealButton: true" : "arc: 10; showRevealButton: false"
            );
        }
        editPassBtn.setVisible(!editing);
        passwordActionsPanel.setVisible(editing);
        refreshLayout();
    }

    private void styleEditableField(JTextField field, boolean editing) {
        field.setEditable(editing);
        field.setFocusable(editing);
        field.setBackground(editing ? Theme.CARD : Theme.BACKGROUND);
        field.setForeground(Theme.TEXT);
    }

    private void refreshBirthdateSection(boolean editing) {
        boolean hasBirthdate = savedBirthdate != null;
        birthdateReadOnlyField.setVisible(hasBirthdate);
        birthdatePickerPanel.setVisible(!hasBirthdate);

        if (hasBirthdate) {
            birthdateReadOnlyField.setText(formatBirthdateWithAge(savedBirthdate));
            birthdateHintLbl.setText(
                    "Locked for R-18 age verification. "
                            + "Contact admin@cinema.com if a correction is needed."
            );
        } else {
            monthCombo.setEnabled(editing);
            dayCombo.setEnabled(editing);
            yearCombo.setEnabled(editing);
            birthdateHintLbl.setText(
                    "Set your birthdate once for R-18 verification. "
                            + "Contact admin@cinema.com for later changes."
            );
        }
    }

    private void refreshLayout() {
        scrollContentPanel.revalidate();
        scrollContentPanel.repaint();
        if (viewportContentPanel != null) {
            viewportContentPanel.revalidate();
            viewportContentPanel.repaint();
        }
    }

    private void initCombos() {
        monthCombo.addItem("Month");
        for (Month month : Month.values()) {
            monthCombo.addItem(month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
        }
        yearCombo.addItem("Year");
        for (int year = LocalDate.now().getYear(); year >= 1920; year--) {
            yearCombo.addItem(String.valueOf(year));
        }
        refreshDays();
        monthCombo.addActionListener(e -> refreshDays());
        yearCombo.addActionListener(e -> refreshDays());
    }

    private void refreshDays() {
        String prevDay = dayCombo.getSelectedItem() != null
                ? dayCombo.getSelectedItem().toString()
                : "Day";
        int maxDays = 31;
        if (monthCombo.getSelectedIndex() > 0) {
            int year = yearCombo.getSelectedIndex() > 0
                    ? Integer.parseInt(yearCombo.getSelectedItem().toString())
                    : 2000;
            maxDays = YearMonth.of(year, monthCombo.getSelectedIndex()).lengthOfMonth();
        }
        dayCombo.removeAllItems();
        dayCombo.addItem("Day");
        for (int day = 1; day <= maxDays; day++) {
            dayCombo.addItem(String.valueOf(day));
        }
        if (!"Day".equals(prevDay) && Integer.parseInt(prevDay) <= maxDays) {
            dayCombo.setSelectedItem(prevDay);
        }
    }

    private void setDateCombos(LocalDate date) {
        if (date == null) {
            monthCombo.setSelectedIndex(0);
            yearCombo.setSelectedIndex(0);
            dayCombo.setSelectedIndex(0);
            return;
        }
        monthCombo.setSelectedIndex(date.getMonthValue());
        yearCombo.setSelectedItem(String.valueOf(date.getYear()));
        refreshDays();
        dayCombo.setSelectedItem(String.valueOf(date.getDayOfMonth()));
    }

    private LocalDate getDateFromCombos() {
        int month = monthCombo.getSelectedIndex();
        int day = dayCombo.getSelectedIndex();
        int year = yearCombo.getSelectedIndex();
        if (month <= 0 && day <= 0 && year <= 0) {
            return null;
        }
        if (month <= 0 || day <= 0 || year <= 0) {
            throw new IllegalArgumentException("Select Month, Day, and Year.");
        }
        int parsedYear = Integer.parseInt(yearCombo.getSelectedItem().toString());
        int parsedDay = Integer.parseInt(dayCombo.getSelectedItem().toString());
        return LocalDate.of(parsedYear, month, parsedDay);
    }

    private User currentUserRecord(List<User> users) {
        String id = resolveUserId();
        if (id == null) {
            return null;
        }
        return users.stream()
                .filter(u -> id.equals(u.getUserId()))
                .findFirst()
                .orElse(null);
    }

    private String resolveUserId() {
        if (context != null
                && context.getCustomerId() != null
                && !context.getCustomerId().isBlank()) {
            return context.getCustomerId().trim();
        }
        User current = AuthService.getCurrentUser();
        return current != null ? current.getUserId() : null;
    }

    private void loadUserData() {
        User user = currentUserRecord(AuthService.loadUsers());
        String userId;
        if (user != null) {
            savedFirstName = safeTrim(user.getFirstName());
            savedLastName = safeTrim(user.getLastName());
            savedEmail = safeTrim(user.getEmail());
            savedBirthdate = user.getBirthdate();
            userId = user.getUserId();
        } else if (context != null) {
            String[] parts = safeTrim(context.getCustomerName()).split("\\s+", 2);
            savedFirstName = parts.length > 0 ? parts[0] : "";
            savedLastName = parts.length > 1 ? parts[1] : "";
            savedEmail = safeTrim(context.getEmail());
            savedBirthdate = context.getBirthdate();
            userId = context.getCustomerId();
        } else {
            return;
        }

        String fullName = buildFullName(savedFirstName, savedLastName);
        firstNameField.setText(savedFirstName);
        lastNameField.setText(savedLastName);
        newEmailField.setText(savedEmail);
        setDateCombos(savedBirthdate);
        updateProfileHeader(fullName, savedEmail, userId, savedBirthdate);
        refreshBirthdateSection(false);

        if (context != null) {
            context.setCustomerName(fullName);
            context.setEmail(savedEmail);
            context.setBirthdate(savedBirthdate);
        }
    }

    private void updateProfileHeader(
            String fullName,
            String email,
            String userId,
            LocalDate birthdate
    ) {
        String displayName = fullName.isEmpty() ? "Customer" : fullName;
        nameLbl.setText(displayName);
        avatarLbl.setIcon(createAvatarIcon(extractInitials(displayName)));

        headerEmailLbl.setText(email);
        headerEmailLbl.setVisible(!email.isEmpty());

        String safeId = safeTrim(userId);
        customerIdBadgeLbl.setText(safeId.isEmpty() ? "Customer" : "ID: " + safeId);
        roleBadgeLbl.setText(context != null ? context.getRole() : "Customer");
        birthSummaryLbl.setText(
                birthdate == null
                        ? "Birthdate not set"
                        : "Born " + birthdate.format(BIRTHDATE_FORMAT)
                        + " · Age " + calculateAge(birthdate)
        );
    }

    private void bindEvents() {
        editProfileBtn.addActionListener(e -> {
            setProfileEditing(true);
            firstNameField.requestFocusInWindow();
        });
        cancelProfileBtn.addActionListener(e -> {
            firstNameField.setText(savedFirstName);
            lastNameField.setText(savedLastName);
            setDateCombos(savedBirthdate);
            setProfileEditing(false);
        });
        saveProfileBtn.addActionListener(e -> handleSaveProfile());

        editEmailBtn.addActionListener(e -> {
            setEmailEditing(true);
            newEmailField.requestFocusInWindow();
        });
        cancelEmailBtn.addActionListener(e -> {
            newEmailField.setText(savedEmail);
            setEmailEditing(false);
        });
        saveEmailBtn.addActionListener(e -> handleSaveEmail());

        editPassBtn.addActionListener(e -> {
            setPasswordEditing(true);
            oldPassField.requestFocusInWindow();
        });
        cancelPassBtn.addActionListener(e -> {
            clearPasswordFields();
            setPasswordEditing(false);
        });
        savePassBtn.addActionListener(e -> handleSavePassword());
    }

    private void handleSaveProfile() {
        String first = firstNameField.getText().trim();
        String last = lastNameField.getText().trim();
        if (first.isEmpty() || last.isEmpty()) {
            showDialog("First name and last name are required.", "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate finalBirthdate = savedBirthdate;
        if (finalBirthdate == null) {
            try {
                finalBirthdate = getDateFromCombos();
            } catch (IllegalArgumentException ex) {
                showDialog(ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (finalBirthdate != null && finalBirthdate.isAfter(LocalDate.now())) {
                showDialog("Birthdate cannot be in the future.", "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        List<User> users = AuthService.loadUsers();
        User user = currentUserRecord(users);
        if (user == null) {
            showDialog("User not found in users.txt.", "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        user.setFirstName(first);
        user.setLastName(last);
        user.setBirthdate(finalBirthdate);
        AuthService.saveUsers(users);
        AuthService.refreshCurrentUser(user);

        savedFirstName = first;
        savedLastName = last;
        savedBirthdate = finalBirthdate;
        String fullName = buildFullName(first, last);

        if (context != null) {
            context.setCustomerName(fullName);
            context.setBirthdate(finalBirthdate);
        }

        updateProfileHeader(fullName, savedEmail, user.getUserId(), savedBirthdate);
        setProfileEditing(false);
        notifyProfileUpdated();
        showDialog("Profile updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleSaveEmail() {
        String email = newEmailField.getText().trim();
        if (email.isEmpty() || !email.contains("@") || !email.contains(".")) {
            showDialog("Enter a valid email address.", "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<User> users = AuthService.loadUsers();
        User user = currentUserRecord(users);
        if (user == null) {
            showDialog("User not found in users.txt.", "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean emailInUse = users.stream().anyMatch(existing ->
                existing != null
                        && !Objects.equals(existing.getUserId(), user.getUserId())
                        && existing.getEmail() != null
                        && existing.getEmail().trim().equalsIgnoreCase(email)
        );
        if (emailInUse) {
            showDialog("An account with this email already exists.", "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        user.setEmail(email);
        AuthService.saveUsers(users);
        AuthService.refreshCurrentUser(user);

        savedEmail = email;
        if (context != null) {
            context.setEmail(email);
        }

        updateProfileHeader(
                buildFullName(savedFirstName, savedLastName),
                savedEmail,
                user.getUserId(),
                savedBirthdate
        );
        setEmailEditing(false);
        notifyProfileUpdated();
        showDialog("Email updated to " + email + ".", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleSavePassword() {
        String currentPassword = new String(oldPassField.getPassword());
        String newPassword = new String(newPassField.getPassword());
        String confirmPassword = new String(confirmPassField.getPassword());

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showDialog("All password fields are required.", "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (newPassword.length() < AuthService.MIN_PASSWORD_LENGTH) {
            showDialog(
                    "New password must be at least "
                            + AuthService.MIN_PASSWORD_LENGTH
                            + " characters.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            showDialog("New password and confirmation do not match.", "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<User> users = AuthService.loadUsers();
        User user = currentUserRecord(users);
        if (user == null) {
            showDialog("User not found in users.txt.", "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!AuthService.hashPassword(currentPassword).equals(user.getPasswordHash())) {
            showDialog("Current password is incorrect.", "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        user.setPasswordHash(AuthService.hashPassword(newPassword));
        AuthService.saveUsers(users);
        AuthService.refreshCurrentUser(user);

        clearPasswordFields();
        setPasswordEditing(false);
        showDialog("Password updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearPasswordFields() {
        oldPassField.setText("");
        newPassField.setText("");
        confirmPassField.setText("");
    }

    private String formatBirthdateWithAge(LocalDate birthdate) {
        return birthdate == null
                ? "Not set"
                : birthdate.format(BIRTHDATE_FORMAT) + " (Age " + calculateAge(birthdate) + ")";
    }

    private int calculateAge(LocalDate birthdate) {
        return birthdate == null
                ? 0
                : Math.max(0, Period.between(birthdate, LocalDate.now()).getYears());
    }

    private String buildFullName(String first, String last) {
        return (safeTrim(first) + " " + safeTrim(last)).trim();
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    private String extractInitials(String fullName) {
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

    private Icon createAvatarIcon(String initials) {
        int ringPad = 3;
        int totalSize = AVATAR_SIZE + ringPad * 2;
        BufferedImage img = new BufferedImage(totalSize, totalSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        g2.setColor(PaymentThemeHelper.tint(Theme.PRIMARY, 0.84));
        g2.fill(new Ellipse2D.Double(0.5, 0.5, totalSize - 1.0, totalSize - 1.0));

        g2.setColor(Theme.PRIMARY);
        g2.fill(new Ellipse2D.Double(ringPad, ringPad, AVATAR_SIZE, AVATAR_SIZE));

        g2.setFont(Theme.HEADING.deriveFont(Font.BOLD, 18f));
        g2.setColor(Theme.CARD);
        FontMetrics fm = g2.getFontMetrics();
        int textX = (totalSize - fm.stringWidth(initials)) / 2;
        int textY = (totalSize - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(initials, textX, textY);

        g2.dispose();
        return new ImageIcon(img);
    }

    private Icon createLockIcon(Color color) {
        int size = 16;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(4.5, 2.2, 7.0, 7.5, 0.0, 180.0, Arc2D.OPEN));
        g2.draw(new RoundRectangle2D.Double(3.0, 7.2, 10.0, 6.8, 2.5, 2.5));
        g2.dispose();
        return new ImageIcon(img);
    }

    private void showDialog(String message, String title, int type) {
        JOptionPane.showMessageDialog(mainPanel, message, title, type);
    }

    private void notifyProfileUpdated() {
        if (onProfileUpdated != null) {
            onProfileUpdated.run();
        }
    }
}
