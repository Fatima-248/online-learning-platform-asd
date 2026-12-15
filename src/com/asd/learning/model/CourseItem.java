package com.asd.learning.model;

/**
 * Decorator pattern: Component.
 * Anything a student can enroll in (a plain course or a course wrapped with add-ons)
 * is seen through this interface, so Enrollment never knows which one it holds.
 */
public interface CourseItem {
    String getTitle();

    String getDescription();

    double getCost();
}
