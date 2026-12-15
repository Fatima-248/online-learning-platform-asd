package com.asd.learning.strategy;

// ConcreteStrategy: default rule, so Enrollment never has to check for null.
public class NoDiscount implements DiscountStrategy {
    @Override
    public double apply(double price) { return price; }

    @Override
    public String getName() { return "No discount"; }
}
