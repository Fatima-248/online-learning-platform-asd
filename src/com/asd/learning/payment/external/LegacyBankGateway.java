package com.asd.learning.payment.external;

/**
 * Adapter pattern: Adaptee.
 * Simulates a third-party/legacy library that we cannot (and should not) modify.
 * Its method name, parameters (cents + currency) and result (int code) do not match our interface.
 */
public class LegacyBankGateway {
    public static final int APPROVED = 0;
    public static final int INVALID_REQUEST = 1;
    public static final int DECLINED = 2;

    private static final long LIMIT_IN_CENTS = 500_000;

    public int makeTransaction(String cardHolderName, long amountInCents, String currencyCode) {
        if (cardHolderName == null || cardHolderName.isBlank() || amountInCents <= 0) {
            return INVALID_REQUEST;
        }
        if (amountInCents > LIMIT_IN_CENTS) {
            return DECLINED;
        }
        return APPROVED;
    }
}
