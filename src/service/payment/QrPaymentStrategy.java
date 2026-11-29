package service.payment;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public class QrPaymentStrategy implements PaymentStrategy {
    private final String referenceCode;
    private final boolean verified;

    public QrPaymentStrategy(String referenceCode, boolean verified) {
        this.referenceCode = referenceCode == null ? "" : referenceCode.trim();
        this.verified = verified;
    }

    public static String generateReferenceCode() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        int randomNum = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "QR-" + datePart + "-" + randomNum;
    }

    @Override
    public String getMethodName() {
        return "QR Pay (InstaPay) - " + referenceCode;
    }

    @Override
    public void validate() {
        if (referenceCode.isEmpty()) {
            throw new IllegalArgumentException("Missing QR payment reference code.");
        }
        if (!verified) {
            throw new IllegalArgumentException("QR payment has not been verified yet.");
        }
    }

    @Override
    public boolean pay(double amount) {
        validate();
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        return true;
    }

    public String getReferenceCode() {
        return referenceCode;
    }
}