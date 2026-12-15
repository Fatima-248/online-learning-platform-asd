package com.asd.learning.strategy;

/**
 * Strategy: the part that varies (how a discount is calculated)
 * is hidden behind one interface so Enrollment never needs to know the rule.
 */
public interface DiscountStrategy {
    double apply(double price);

    String getName();
}
