package com.asd.learning.payment;

// A second, native implementation: shows why the PaymentProcessor interface is useful.
public class WalletPaymentProcessor implements PaymentProcessor {
    private double balance;

    public WalletPaymentProcessor(double balance) { this.balance = balance; }

    @Override
    public PaymentResult pay(String payerName, double amount) {
        if (amount > balance) {
            return new PaymentResult(false, "Insufficient wallet balance (" + balance + ")");
        }
        balance -= amount;
        return new PaymentResult(true, "Paid from wallet, remaining " + balance);
    }

    @Override
    public String getName() { return "Wallet"; }
}
