package ui.payment;

import exception.InvalidPaymentException;
import service.payment.QrPaymentStrategy;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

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

    private final double totalAmount;
    private final String referenceCode;
    private QrPaymentStrategy confirmedStrategy;
    private boolean verifying;
    private Timer verifyTimer;
    private Timer closeTimer;

    public QrPaymentDialog() {
        this(null, 0.0);
    }

    public QrPaymentDialog(Window owner, double totalAmount) {
        super(owner, "QR Pay (InstaPay / QR Ph)", ModalityType.APPLICATION_MODAL);
        this.totalAmount = totalAmount;
        this.referenceCode = QrPaymentStrategy.generateReferenceCode();

        setContentPane(contentPane);
        setResizable(false);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        applyStyles();
        populateData();
        wireActions();

        pack();
        setLocationRelativeTo(owner);
    }

    private void applyStyles() {
        contentPane.setBackground(Theme.BACKGROUND);
        PaymentThemeHelper.styleCardPanel(qrCardPanel);

        qrTitleLabel.setFont(Theme.HEADING);
        qrTitleLabel.setForeground(Theme.TEXT);

        qrSubtitleLabel.setFont(Theme.SMALL);
        qrSubtitleLabel.setForeground(Theme.MUTED);

        qrBoxPanel.setBackground(Theme.CARD);
        qrBoxPanel.putClientProperty("FlatLaf.style",
                "arc: 12; border: 1,1,1,1," + PaymentThemeHelper.toHex(PaymentThemeHelper.borderColor()) + ",1,12");

        amountLabel.setFont(Theme.TITLE);
        amountLabel.setForeground(Theme.PRIMARY);

        referenceLabel.setFont(new Font("Consolas", Font.BOLD, 12));
        referenceLabel.setForeground(Theme.MUTED);

        statusLabel.setFont(Theme.SMALL.deriveFont(Font.BOLD));
        statusLabel.setForeground(Theme.MUTED);

        verifyingProgressBar.setIndeterminate(true);
        verifyingProgressBar.setForeground(Theme.PRIMARY);
        verifyingProgressBar.setVisible(false);

        PaymentThemeHelper.styleSecondaryButton(backBtn);
        backBtn.setFocusable(false);
    }

    private void populateData() {
        qrImageLabel.setText("");
        qrImageLabel.setIcon(PaymentThemeHelper.createQrIcon(referenceCode + "|" + totalAmount, 176));
        amountLabel.setText(PaymentThemeHelper.formatPeso(totalAmount));
        referenceLabel.setText("Ref: " + referenceCode);
        statusLabel.setText("Waiting for payment...");
    }

    private void wireActions() {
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
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        contentPane.registerKeyboardAction(
                e -> triggerVerification(),
                KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void triggerVerification() {
        if (verifying) {
            return;
        }
        verifying = true;
        backBtn.setEnabled(false);
        statusLabel.setText("Payment detected! Verifying...");
        statusLabel.setForeground(Theme.PRIMARY);
        verifyingProgressBar.setVisible(true);
        pack();

        verifyTimer = new Timer(1600, e -> {
            verifyingProgressBar.setIndeterminate(false);
            verifyingProgressBar.setValue(100);
            verifyingProgressBar.setForeground(Theme.SUCCESS);
            statusLabel.setText("Payment verified!");
            statusLabel.setForeground(Theme.SUCCESS);

            closeTimer = new Timer(550, ev -> {
                QrPaymentStrategy strategy = new QrPaymentStrategy(referenceCode, true);
                try {
                    strategy.validate();
                    confirmedStrategy = strategy;
                    dispose();
                } catch (InvalidPaymentException ex) {
                    verifying = false;
                    backBtn.setEnabled(true);
                    verifyingProgressBar.setVisible(false);
                    statusLabel.setText(ex.getMessage());
                    statusLabel.setForeground(Theme.DANGER);
                    pack();
                }
            });
            closeTimer.setRepeats(false);
            closeTimer.start();
        });
        verifyTimer.setRepeats(false);
        verifyTimer.start();
    }

    private void handleCancel() {
        if (verifying) {
            return;
        }
        stopTimers();
        confirmedStrategy = null;
        dispose();
    }

    private void stopTimers() {
        if (verifyTimer != null) {
            verifyTimer.stop();
        }
        if (closeTimer != null) {
            closeTimer.stop();
        }
    }

    public QrPaymentStrategy getConfirmedStrategy() {
        return confirmedStrategy;
    }

    public JPanel getMainPanel() {
        return contentPane;
    }
}
