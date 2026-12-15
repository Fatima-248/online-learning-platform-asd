package com.asd.learning.decorator;

import com.asd.learning.model.CourseItem;

// ConcreteDecorator: adds live Q&A sessions with the instructor.
public class LiveSupportDecorator extends CourseDecorator {
    private static final double PRICE = 50.0;

    public LiveSupportDecorator(CourseItem wrapped) { super(wrapped); }

    @Override
    public String getDescription() { return wrapped.getDescription() + " + Live Support"; }

    @Override
    public double getCost() { return wrapped.getCost() + PRICE; }
}
