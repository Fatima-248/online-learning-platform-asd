package com.asd.learning.observer;

// Observer: the Subject calls us, we never poll it (Hollywood Principle).
public interface Observer {
    void update(StatusChangeEvent event);
}
