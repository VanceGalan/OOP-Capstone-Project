package ui.payment;

import javax.swing.*;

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

    public CardPaymentDialog() {
        setContentPane(contentPane);
        setModal(true);
    }

    public JPanel getMainPanel() {
        return contentPane;
    }
}
