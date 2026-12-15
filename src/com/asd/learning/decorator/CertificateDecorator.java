package com.asd.learning.decorator;

import com.asd.learning.model.CourseItem;

// ConcreteDecorator: adds a completion certificate.
public class CertificateDecorator extends CourseDecorator {
    private static final double PRICE = 30.0;

    public CertificateDecorator(CourseItem wrapped) { super(wrapped); }

    @Override
    public String getDescription() { return wrapped.getDescription() + " + Certificate"; }

    @Override
    public double getCost() { return wrapped.getCost() + PRICE; }
}
