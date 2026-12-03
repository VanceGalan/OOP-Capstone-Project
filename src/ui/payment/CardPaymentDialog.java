package ui.payment;

import exception.InvalidPaymentException;
import model.User;
import service.payment.CardPaymentStrategy;
import service.payment.SavedCardStore;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.Map;

public class CardPaymentDialog extends JDialog {
    private JPanel contentPane;
    private JPanel cardFormPanel;
    private JLabel dialogTitleLabel;
    private JLabel amountSummaryLabel;
    private JLabel cardTypeLabel;
    private JComboBox<String> cardTypeCombo;
    private JLabel cardNumberLabel;
    private JTextField cardNumberField;
    private JPanel expiryCvvPanel;
    private JLabel expiryLabel;
    private JLabel cvvLabel;
    private JComboBox<String> expMonthCombo;
    private JComboBox<String> expYearCombo;
    private JPasswordField cvvPassField;
    private JSeparator billingDivider;
    private JLabel billingTitleLabel;
    private JPanel nameGridPanel;
    private JLabel firstNameLabel;
    private JLabel lastNameLabel;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JPanel contactGridPanel;
    private JLabel cityLabel;
    private JLabel phoneLabel;
    private JTextField billingCityField;
    private JTextField phoneField;
    private JCheckBox saveCardCheckBox;
    private JLabel errorLabel;
    private JPanel dialogActionsPanel;
    private JButton backBtn;
    private JButton continueBtn;

    private final User customer;
    private final double totalAmount;
    private CardPaymentStrategy confirmedStrategy;

    public CardPaymentDialog() {
        this(null, null, 0.0);
    }

    public CardPaymentDialog(Window owner, User customer, double totalAmount) {
        super(owner, "Debit / Credit Card Payment", ModalityType.APPLICATION_MODAL);
        this.customer = customer;
        this.totalAmount = totalAmount;

        setContentPane(contentPane);
        setResizable(false);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        applyStyles();
        populateDropdowns();
        prefillValues();
        wireActions();

        pack();
        setLocationRelativeTo(owner);
    }

    private void applyStyles() {
        contentPane.setBackground(Theme.BACKGROUND);
        PaymentThemeHelper.styleCardPanel(cardFormPanel);

        dialogTitleLabel.setFont(Theme.HEADING);
        dialogTitleLabel.setForeground(Theme.TEXT);

        amountSummaryLabel.setFont(Theme.BODY.deriveFont(Font.BOLD));
        amountSummaryLabel.setForeground(Theme.PRIMARY);
        amountSummaryLabel.setText("Total to pay: " + PaymentThemeHelper.formatPeso(totalAmount));

        for (JLabel label : new JLabel[]{
                cardTypeLabel, cardNumberLabel, expiryLabel, cvvLabel,
                firstNameLabel, lastNameLabel, cityLabel, phoneLabel
        }) {
            label.setFont(Theme.BODY);
            label.setForeground(Theme.TEXT);
        }

        billingTitleLabel.setFont(Theme.BODY.deriveFont(Font.BOLD));
        billingTitleLabel.setForeground(Theme.TEXT);

        PaymentThemeHelper.styleInput(cardTypeCombo, null);
        PaymentThemeHelper.styleInput(cardNumberField, "1234 5678 9012 3456");
        PaymentThemeHelper.styleInput(expMonthCombo, null);
        PaymentThemeHelper.styleInput(expYearCombo, null);
        PaymentThemeHelper.styleInput(cvvPassField, "123");
        PaymentThemeHelper.styleInput(firstNameField, "First name");
        PaymentThemeHelper.styleInput(lastNameField, "Last name");
        PaymentThemeHelper.styleInput(billingCityField, "e.g., Cebu City");
        PaymentThemeHelper.styleInput(phoneField, "e.g., 0917 123 4567");

        saveCardCheckBox.setFont(Theme.SMALL);
        saveCardCheckBox.setForeground(Theme.MUTED);
        saveCardCheckBox.setOpaque(false);
        saveCardCheckBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        PaymentThemeHelper.styleErrorBox(errorLabel);
        errorLabel.setVisible(false);

        PaymentThemeHelper.styleSecondaryButton(backBtn);
        PaymentThemeHelper.stylePrimaryButton(continueBtn);
    }

    private void populateDropdowns() {
        cardTypeCombo.removeAllItems();
        cardTypeCombo.addItem("Visa");
        cardTypeCombo.addItem("Mastercard");
        cardTypeCombo.addItem("JCB");

        expMonthCombo.removeAllItems();
        expMonthCombo.addItem("MM");
        for (int m = 1; m <= 12; m++) {
            expMonthCombo.addItem(String.format("%02d", m));
        }

        expYearCombo.removeAllItems();
        expYearCombo.addItem("YYYY");
        int currentYear = LocalDate.now().getYear();
        for (int y = currentYear; y <= currentYear + 10; y++) {
            expYearCombo.addItem(String.valueOf(y));
        }
    }

    private void prefillValues() {
        if (customer == null) {
            return;
        }
        if (customer.getFirstName() != null) {
            firstNameField.setText(customer.getFirstName());
        }
        if (customer.getLastName() != null) {
            lastNameField.setText(customer.getLastName());
        }

        SavedCardStore.SavedCard saved = SavedCardStore.loadForUser(customer.getUserId());
        if (saved != null) {
            cardTypeCombo.setSelectedItem(saved.cardType());
            cardNumberField.setText(formatCardNumber(saved.cardNumber()));
            expMonthCombo.setSelectedItem(String.format("%02d", saved.expMonth()));
            expYearCombo.setSelectedItem(String.valueOf(saved.expYear()));
            firstNameField.setText(saved.firstName());
            lastNameField.setText(saved.lastName());
            billingCityField.setText(saved.city());
            phoneField.setText(saved.phone());
            saveCardCheckBox.setSelected(true);
            cvvPassField.setText("");
        }
    }

    private void wireActions() {
        getRootPane().setDefaultButton(continueBtn);
        continueBtn.addActionListener(e -> handleContinue());
        backBtn.addActionListener(e -> handleCancel());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleCancel();
            }
        });

        contentPane.registerKeyboardAction(
                e -> handleCancel(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT
        );
    }

    private void handleContinue() {
        String cardType = cardTypeCombo.getSelectedItem() == null ? "" : cardTypeCombo.getSelectedItem().toString();
        String cardNumber = cardNumberField.getText();
        int expMonth = parseComboInt(expMonthCombo);
        int expYear = parseComboInt(expYearCombo);
        String cvv = new String(cvvPassField.getPassword());
        String firstName = firstNameField.getText();
        String lastName = lastNameField.getText();
        String city = billingCityField.getText();
        String phone = phoneField.getText();

        CardPaymentStrategy strategy = new CardPaymentStrategy(
                cardType, cardNumber, expMonth, expYear, cvv, firstName, lastName, city, phone
        );

        clearFieldOutlines();
        try {
            strategy.validate();
        } catch (InvalidPaymentException ex) {
            Map<String, String> errors = strategy.validateFields();
            applyFieldOutlines(errors);
            String summary = ex.getMessage();
            errorLabel.setText(
                    "<html>"
                            + PaymentThemeHelper.escapeHtml(summary).replace("\n", "<br>")
                            + "</html>"
            );
            errorLabel.setVisible(true);
            pack();
            return;
        }

        errorLabel.setVisible(false);
        if (customer != null) {
            if (saveCardCheckBox.isSelected()) {
                SavedCardStore.saveForUser(customer.getUserId(), strategy);
            } else {
                SavedCardStore.deleteForUser(customer.getUserId());
            }
        }

        confirmedStrategy = strategy;
        dispose();
    }

    private void handleCancel() {
        confirmedStrategy = null;
        dispose();
    }

    private void clearFieldOutlines() {
        JComponent[] inputs = {
                cardTypeCombo, cardNumberField, expMonthCombo, expYearCombo,
                cvvPassField, firstNameField, lastNameField, billingCityField, phoneField
        };
        for (JComponent input : inputs) {
            input.putClientProperty("JComponent.outline", null);
        }
    }

    private void applyFieldOutlines(Map<String, String> errors) {
        if (errors.containsKey("cardType")) {
            cardTypeCombo.putClientProperty("JComponent.outline", "error");
        }
        if (errors.containsKey("cardNumber")) {
            cardNumberField.putClientProperty("JComponent.outline", "error");
        }
        if (errors.containsKey("expiry")) {
            expMonthCombo.putClientProperty("JComponent.outline", "error");
            expYearCombo.putClientProperty("JComponent.outline", "error");
        }
        if (errors.containsKey("cvv")) {
            cvvPassField.putClientProperty("JComponent.outline", "error");
        }
        if (errors.containsKey("firstName")) {
            firstNameField.putClientProperty("JComponent.outline", "error");
        }
        if (errors.containsKey("lastName")) {
            lastNameField.putClientProperty("JComponent.outline", "error");
        }
        if (errors.containsKey("city")) {
            billingCityField.putClientProperty("JComponent.outline", "error");
        }
        if (errors.containsKey("phone")) {
            phoneField.putClientProperty("JComponent.outline", "error");
        }
    }

    private int parseComboInt(JComboBox<String> combo) {
        Object selected = combo.getSelectedItem();
        if (selected == null) {
            return -1;
        }
        try {
            return Integer.parseInt(selected.toString().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private String formatCardNumber(String digits) {
        if (digits == null) {
            return "";
        }
        String clean = digits.replaceAll("\\D", "");
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < clean.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                formatted.append(' ');
            }
            formatted.append(clean.charAt(i));
        }
        return formatted.toString();
    }

    public CardPaymentStrategy getConfirmedStrategy() {
        return confirmedStrategy;
    }

    public JPanel getMainPanel() {
        return contentPane;
    }
}
