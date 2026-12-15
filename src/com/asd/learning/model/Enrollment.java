package com.asd.learning.model;

import com.asd.learning.observer.Observer;
import com.asd.learning.observer.StatusChangeEvent;
import com.asd.learning.observer.Subject;
import com.asd.learning.strategy.DiscountStrategy;
import com.asd.learning.strategy.NoDiscount;

import java.util.ArrayList;
import java.util.List;

// Observer: ConcreteSubject. Strategy: Context. It depends on CourseItem (an abstraction),
// so it works the same for a plain course or one wrapped by decorators.
public class Enrollment implements Subject {
    private final Student student;
    private final CourseItem course;
    private EnrollmentStatus status = EnrollmentStatus.PENDING;
    private DiscountStrategy discountStrategy = new NoDiscount();
    private final List<Observer> observers = new ArrayList<>();

    public Enrollment(Student student, CourseItem course) {
        this.student = student;
        this.course = course;
    }

    public Student getStudent() { return student; }
    public CourseItem getCourse() { return course; }
    public EnrollmentStatus getStatus() { return status; }

    public void setStatus(EnrollmentStatus newStatus) {
        if (newStatus == this.status) return; // nothing changed, nobody needs to know
        EnrollmentStatus old = this.status;
        this.status = newStatus;
        notifyObservers(new StatusChangeEvent(student.getName(), student.getEmail(),
                course.getTitle(), old, newStatus));
    }

    public void setDiscountStrategy(DiscountStrategy discountStrategy) {
        this.discountStrategy = discountStrategy;
    }

    public DiscountStrategy getDiscountStrategy() { return discountStrategy; }

    // The discount is applied to the full price of the wrapper chain.
    public double getFinalPrice() {
        return discountStrategy.apply(course.getCost());
    }

    @Override
    public void registerObserver(Observer observer) { observers.add(observer); }

    @Override
    public void removeObserver(Observer observer) { observers.remove(observer); }

    @Override
    public void notifyObservers(StatusChangeEvent event) {
        // Iterate over a copy so an observer can unsubscribe while being notified.
        for (Observer o : new ArrayList<>(observers)) {
            o.update(event);
        }
    }
}
