package com.asd.learning.payment;

/**
 * Adapter pattern: Target.
 * The only payment contract the platform knows. New ways of paying are added by
 * implementing this interface, without touching the code that needs a payment.
 */
public interface PaymentProcessor {
    PaymentResult pay(String payerName, double amount);

    String getName();
}
