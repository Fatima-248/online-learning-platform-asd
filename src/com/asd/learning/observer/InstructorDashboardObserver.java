package com.asd.learning.observer;

import com.asd.learning.model.EnrollmentStatus;

import java.util.HashMap;
import java.util.Map;

// ConcreteObserver: keeps its own state (a counter) independent of the other observers.
public class InstructorDashboardObserver implements Observer {
    // Counted per course, because one dashboard watches every course.
    private final Map<String, Integer> activeStudents = new HashMap<>();

    @Override
    public void update(StatusChangeEvent e) {
        int change = 0;
        if (e.getNewStatus() == EnrollmentStatus.ACTIVE) change = 1;
        if (e.getOldStatus() == EnrollmentStatus.ACTIVE) change = -1;
        int count = activeStudents.merge(e.getCourseTitle(), change, Integer::sum);
        System.out.println("[DASHBOARD] " + e.getCourseTitle() + " active students: " + count);
    }
}
