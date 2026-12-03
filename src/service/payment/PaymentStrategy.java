package service.payment;

import exception.InvalidPaymentException;

public interface PaymentStrategy {
    String getMethodName();

    void validate() throws InvalidPaymentException;

    boolean pay(double amount) throws InvalidPaymentException;
}
