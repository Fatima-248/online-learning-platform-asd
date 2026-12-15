package com.asd.learning.observer;

import com.asd.learning.model.EnrollmentStatus;

/**
 * Immutable message pushed to observers.
 * It carries flat data on purpose: observers should not walk through
 * enrollment.getStudent().getEmail() (Principle of Least Knowledge).
 */
public class StatusChangeEvent {
    private final String studentName;
    private final String studentEmail;
    private final String courseTitle;
    private final EnrollmentStatus oldStatus;
    private final EnrollmentStatus newStatus;

    public StatusChangeEvent(String studentName, String studentEmail, String courseTitle,
                             EnrollmentStatus oldStatus, EnrollmentStatus newStatus) {
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.courseTitle = courseTitle;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
    }

    public String getStudentName() { return studentName; }
    public String getStudentEmail() { return studentEmail; }
    public String getCourseTitle() { return courseTitle; }
    public EnrollmentStatus getOldStatus() { return oldStatus; }
    public EnrollmentStatus getNewStatus() { return newStatus; }
}
