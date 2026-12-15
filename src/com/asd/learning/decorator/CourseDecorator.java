package com.asd.learning.decorator;

import com.asd.learning.model.CourseItem;

/**
 * Decorator: is-a CourseItem (so it can be wrapped again) and has-a CourseItem
 * (the object it wraps). Composition is used instead of subclassing every combination.
 */
public abstract class CourseDecorator implements CourseItem {
    protected final CourseItem wrapped;

    protected CourseDecorator(CourseItem wrapped) {
        this.wrapped = wrapped;
    }

    // The title never changes: observers and receipts still refer to the same course.
    @Override
    public String getTitle() { return wrapped.getTitle(); }
}
