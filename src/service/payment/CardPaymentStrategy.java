package service.payment;

import exception.InvalidPaymentException;

import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;

public class CardPaymentStrategy implements PaymentStrategy {
    private final String cardType;
    private final String cardNumber;
    private final int expMonth;
    private final int expYear;
    private final String cvv;
    private final String firstName;
    private final String lastName;
    private final String city;
    private final String phone;

    public CardPaymentStrategy(
            String cardType,
            String cardNumber,
            int expMonth,
            int expYear,
            String cvv,
            String firstName,
            String lastName,
            String city,
            String phone
    ) {
        this.cardType = cardType == null ? "" : cardType.trim();
        this.cardNumber = cardNumber == null ? "" : cardNumber.replaceAll("[\\s-]", "");
        this.expMonth = expMonth;
        this.expYear = expYear;
        this.cvv = cvv == null ? "" : cvv.trim();
        this.firstName = firstName == null ? "" : firstName.trim();
        this.lastName = lastName == null ? "" : lastName.trim();
        this.city = city == null ? "" : city.trim();
        this.phone = phone == null ? "" : phone.trim();
    }

    @Override
    public String getMethodName() {
        String last4 = cardNumber.length() >= 4
                ? cardNumber.substring(cardNumber.length() - 4)
                : "0000";
        return "Card - " + cardType + " ****" + last4;
    }

    public Map<String, String> validateFields() {
        Map<String, String> errors = new LinkedHashMap<>();

        if (cardType.isEmpty()) {
            errors.put("cardType", "Please select a payment method.");
        }
        if (!cardNumber.matches("\\d{16}")) {
            errors.put("cardNumber", "Please enter a valid 16-digit card number.");
        }
        if (expMonth < 1 || expMonth > 12 || expYear < 2000
                || YearMonth.of(expYear, expMonth).isBefore(YearMonth.now())) {
            errors.put("expiry", "Please enter a valid expiration date.");
        }
        if (!cvv.matches("\\d{3}")) {
            errors.put("cvv", "Please enter your 3-digit card security code.");
        }
        if (firstName.isEmpty()) {
            errors.put("firstName", "Please enter a first name for your billing information.");
        }
        if (lastName.isEmpty()) {
            errors.put("lastName", "Please enter a last name for your billing information.");
        }
        if (city.isEmpty()) {
            errors.put("city", "Please enter your billing city.");
        }
        String phoneDigits = phone.replaceAll("\\D", "");
        if (phoneDigits.length() < 7) {
            errors.put("phone", "Please enter your billing phone number.");
        }

        return errors;
    }

    public static String formatErrorSummary(Map<String, String> errors) {
        if (errors.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (String msg : errors.values()) {
            if (count < 2) {
                if (count > 0) sb.append("\n");
                sb.append(msg);
            }
            count++;
        }
        if (errors.size() >= 3) {
            sb.append("\nAnd find more errors highlighted above.");
        }
        return sb.toString();
    }

    @Override
    public void validate() throws InvalidPaymentException {
        Map<String, String> errors = validateFields();
        if (!errors.isEmpty()) {
            throw new InvalidPaymentException(formatErrorSummary(errors));
        }
    }

    @Override
    public boolean pay(double amount) throws InvalidPaymentException {
        validate();
        if (amount <= 0) {
            throw new InvalidPaymentException("Payment amount must be greater than zero.");
        }
        return true;
    }

    public String getCardType() { return cardType; }
    public String getCardNumber() { return cardNumber; }
    public int getExpMonth() { return expMonth; }
    public int getExpYear() { return expYear; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getCity() { return city; }
    public String getPhone() { return phone; }
}