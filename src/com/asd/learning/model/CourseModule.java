package com.asd.learning.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CourseModule {
    private final String title;
    private final List<Lesson> lessons = new ArrayList<>();

    public CourseModule(String title) { this.title = title; }

    public void addLesson(Lesson lesson) { lessons.add(lesson); }

    public String getTitle() { return title; }

    // Read-only view: outside code must not modify our internal list.
    public List<Lesson> getLessons() { return Collections.unmodifiableList(lessons); }
}
