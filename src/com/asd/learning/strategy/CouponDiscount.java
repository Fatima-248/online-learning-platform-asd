package com.asd.learning.strategy;

// ConcreteStrategy: the rate comes from the coupon, so one class covers many coupons.
public class CouponDiscount implements DiscountStrategy {
    private final String code;
    private final double percent;

    public CouponDiscount(String code, double percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Coupon percent must be between 0 and 100");
        }
        this.code = code;
        this.percent = percent;
    }

    @Override
    public double apply(double price) { return price * (1 - percent / 100.0); }

    @Override
    public String getName() { return "Coupon " + code + " (" + percent + "%)"; }
}
