package com.asd.learning.observer;

// ConcreteObserver: simulates a push notification inside the platform app.
public class InAppNotificationObserver implements Observer {
    @Override
    public void update(StatusChangeEvent e) {
        System.out.println("[APP -> " + e.getStudentName() + "] " + e.getOldStatus()
                + " -> " + e.getNewStatus());
    }
}
