package com.asd.learning.observer;

// Subject: knows only the Observer interface, never the concrete notifiers.
public interface Subject {
    void registerObserver(Observer observer);

    void removeObserver(Observer observer);

    void notifyObservers(StatusChangeEvent event);
}
