package com.asd.learning.payment;

import com.asd.learning.payment.external.LegacyBankGateway;

/**
 * Adapter pattern: Adapter (object adapter, built with composition).
 * It translates our call (amount in dollars, PaymentResult) into the legacy call
 * (amount in cents + currency, int code) and back.
 */
public class BankGatewayAdapter implements PaymentProcessor {
    private static final String CURRENCY = "USD";
    private final LegacyBankGateway gateway;

    public BankGatewayAdapter(LegacyBankGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public PaymentResult pay(String payerName, double amount) {
        long cents = Math.round(amount * 100);
        int code = gateway.makeTransaction(payerName, cents, CURRENCY);
        switch (code) {
            case LegacyBankGateway.APPROVED:
                return new PaymentResult(true, "Approved by bank gateway");
            case LegacyBankGateway.DECLINED:
                return new PaymentResult(false, "Declined by bank gateway");
            default:
                return new PaymentResult(false, "Invalid request (code " + code + ")");
        }
    }

    @Override
    public String getName() { return "Bank gateway"; }
}
