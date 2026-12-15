package com.asd.learning.strategy;

// ConcreteStrategy: fixed percentage for verified students.
public class StudentDiscount implements DiscountStrategy {
    private static final double RATE = 0.20;

    @Override
    public double apply(double price) { return price * (1 - RATE); }

    @Override
    public String getName() { return "Student discount (20%)"; }
}
