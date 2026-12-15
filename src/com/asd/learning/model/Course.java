package com.asd.learning.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Decorator pattern: ConcreteComponent (the object that gets wrapped).
public class Course implements CourseItem {
    private final String id;
    private final String title;
    private final double basePrice;
    private final List<CourseModule> modules = new ArrayList<>();

    public Course(String id, String title, double basePrice) {
        this.id = id;
        this.title = title;
        this.basePrice = basePrice;
    }

    public void addModule(CourseModule module) { modules.add(module); }

    public String getId() { return id; }
    public List<CourseModule> getModules() { return Collections.unmodifiableList(modules); }

    @Override
    public String getTitle() { return title; }

    @Override
    public String getDescription() { return title; }

    @Override
    public double getCost() { return basePrice; }
}
