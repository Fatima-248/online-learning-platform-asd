package com.asd.learning.observer;

// ConcreteObserver: simulates sending an email (no real mail server needed).
public class EmailNotificationObserver implements Observer {
    @Override
    public void update(StatusChangeEvent e) {
        System.out.println("[EMAIL to " + e.getStudentEmail() + "] Your enrollment in '"
                + e.getCourseTitle() + "' is now " + e.getNewStatus());
    }
}
