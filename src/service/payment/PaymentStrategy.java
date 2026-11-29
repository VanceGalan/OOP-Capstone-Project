package service.payment;

public interface PaymentStrategy {
    String getMethodName();

    void validate();

    boolean pay(double amount);
}
