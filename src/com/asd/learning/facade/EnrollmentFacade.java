package com.asd.learning.facade;

import com.asd.learning.model.CourseItem;
import com.asd.learning.model.Enrollment;
import com.asd.learning.model.EnrollmentStatus;
import com.asd.learning.model.Student;
import com.asd.learning.observer.Observer;
import com.asd.learning.payment.PaymentProcessor;
import com.asd.learning.payment.PaymentResult;
import com.asd.learning.strategy.DiscountStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * Facade pattern: Facade.
 * One simple entry point for the enrollment workflow. The caller does not need to know
 * how pricing (Strategy), payment (Adapter), status rules and notifications (Observer)
 * fit together.
 */
public class EnrollmentFacade {
    private final List<Observer> defaultObservers;

    public EnrollmentFacade(List<Observer> defaultObservers) {
        this.defaultObservers = new ArrayList<>(defaultObservers);
    }

    // Creates the enrollment, applies the discount and wires the notifiers.
    public Enrollment enroll(Student student, CourseItem course, DiscountStrategy discount) {
        Enrollment enrollment = new Enrollment(student, course);
        enrollment.setDiscountStrategy(discount);
        for (Observer o : defaultObservers) {
            enrollment.registerObserver(o);
        }
        return enrollment;
    }

    // Charges the final price; the status changes only if the payment succeeded.
    public PaymentResult pay(Enrollment enrollment, PaymentProcessor processor) {
        requireStatus(enrollment, EnrollmentStatus.PENDING);
        double amount = enrollment.getFinalPrice();
        PaymentResult result = processor.pay(enrollment.getStudent().getName(), amount);
        System.out.println(processor.getName() + " (" + amount + "): "
                + (result.isSuccess() ? "OK" : "FAILED") + " - " + result.getMessage());
        if (result.isSuccess()) {
            enrollment.setStatus(EnrollmentStatus.PAID);
        }
        return result;
    }

    public void startLearning(Enrollment enrollment) {
        requireStatus(enrollment, EnrollmentStatus.PAID);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
    }

    public void finish(Enrollment enrollment) {
        requireStatus(enrollment, EnrollmentStatus.ACTIVE);
        enrollment.setStatus(EnrollmentStatus.COMPLETED);
    }

    // The workflow rules live here, so callers cannot skip a step (for example learn without paying).
    private void requireStatus(Enrollment enrollment, EnrollmentStatus expected) {
        if (enrollment.getStatus() != expected) {
            throw new IllegalStateException("Expected status " + expected
                    + " but enrollment is " + enrollment.getStatus());
        }
    }
}
