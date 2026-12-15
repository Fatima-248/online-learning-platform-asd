package com.asd.learning.decorator;

import com.asd.learning.model.CourseItem;

// ConcreteDecorator: adds downloadable materials and extra exercises.
public class ExtraMaterialsDecorator extends CourseDecorator {
    private static final double PRICE = 20.0;

    public ExtraMaterialsDecorator(CourseItem wrapped) { super(wrapped); }

    @Override
    public String getDescription() { return wrapped.getDescription() + " + Extra Materials"; }

    @Override
    public double getCost() { return wrapped.getCost() + PRICE; }
}
