package ui.payment;

import javax.swing.*;

public class QrPaymentDialog extends JDialog {
    private JPanel contentPane;
    private JPanel qrCardPanel;
    private JLabel qrTitleLabel;
    private JLabel qrSubtitleLabel;
    private JPanel qrBoxPanel;
    private JLabel qrImageLabel;
    private JLabel amountLabel;
    private JLabel referenceLabel;
    private JLabel statusLabel;
    private JProgressBar verifyingProgressBar;
    private JPanel qrActionsPanel;
    private JButton backBtn;

    public QrPaymentDialog() {
        setContentPane(contentPane);
        setModal(true);
    }

    public JPanel getMainPanel() {
        return contentPane;
    }
}
