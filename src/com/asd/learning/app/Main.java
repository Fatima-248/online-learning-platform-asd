package com.asd.learning.app;

import com.asd.learning.decorator.*;
import com.asd.learning.facade.EnrollmentFacade;
import com.asd.learning.model.*;
import com.asd.learning.observer.*;
import com.asd.learning.payment.*;
import com.asd.learning.payment.external.LegacyBankGateway;
import com.asd.learning.strategy.*;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

// Console menu: the student makes every choice at runtime; the Facade runs the workflow.
public class Main {
    private static final Scanner IN = new Scanner(System.in);

    private final List<Course> catalogue = buildCatalogue();
    private final List<Enrollment> enrollments = new ArrayList<>();
    private final Observer email = new EmailNotificationObserver();
    private final EnrollmentFacade facade = new EnrollmentFacade(List.of(
            email, new InAppNotificationObserver(), new InstructorDashboardObserver()));
    // One wallet for the whole session, so its balance really goes down.
    private final PaymentProcessor wallet = new WalletPaymentProcessor(150.0);
    private final PaymentProcessor bank = new BankGatewayAdapter(new LegacyBankGateway());

    public static void main(String[] args) {
        try {
            new Main().run();
        } catch (NoSuchElementException endOfInput) {
            System.out.println("\nGoodbye.");
        }
    }

    private void run() {
        String name = "";
        while (name.isEmpty()) name = ask("Your name");
        Student student = new Student("S1", name, ask("Your email"));

        while (true) {
            System.out.println("\n1 Catalogue  2 Enroll  3 My enrollments  4 Change discount  5 Pay");
            System.out.println("6 Start learning  7 Finish course  8 Stop email notifications  0 Exit");
            switch (ask("Choice")) {
                case "1" -> showCatalogue();
                case "2" -> enroll(student);
                case "3" -> showEnrollments();
                case "4" -> withEnrollment(this::changeDiscount);
                case "5" -> withEnrollment(this::pay);
                case "6" -> withEnrollment(facade::startLearning);
                case "7" -> withEnrollment(facade::finish);
                case "8" -> withEnrollment(e -> {
                    e.removeObserver(email);
                    System.out.println("Email notifications stopped for this course.");
                });
                case "0" -> { return; }
                default -> System.out.println("Unknown choice.");
            }
        }
    }

    private void showCatalogue() {
        for (int i = 0; i < catalogue.size(); i++) {
            Course c = catalogue.get(i);
            System.out.println((i + 1) + ". " + c.getTitle() + " - " + c.getCost());
            for (CourseModule m : c.getModules()) {
                System.out.println("   Module: " + m.getTitle());
                for (Lesson l : m.getLessons()) System.out.println("     - " + l.getTitle());
            }
        }
    }

    private void enroll(Student student) {
        for (int i = 0; i < catalogue.size(); i++) {
            System.out.println((i + 1) + ". " + catalogue.get(i).getTitle());
        }
        Course course = pick(catalogue, "Course number");
        if (course == null) return;

        // Each "yes" wraps one more decorator around the course.
        CourseItem item = course;
        if (yes("Add certificate (+30)")) item = new CertificateDecorator(item);
        if (yes("Add live support (+50)")) item = new LiveSupportDecorator(item);
        if (yes("Add extra materials (+20)")) item = new ExtraMaterialsDecorator(item);

        Enrollment enrollment = facade.enroll(student, item, chooseDiscount());
        enrollments.add(enrollment);
        System.out.println("Enrolled: " + describe(enrollment));
    }

    private DiscountStrategy chooseDiscount() {
        while (true) {
            switch (ask("Discount: 1 None, 2 Student, 3 Coupon")) {
                case "1" -> { return new NoDiscount(); }
                case "2" -> { return new StudentDiscount(); }
                case "3" -> {
                    if (ask("Coupon code").equalsIgnoreCase("WELCOME50")) {
                        return new CouponDiscount("WELCOME50", 50);
                    }
                    System.out.println("Unknown coupon.");
                }
                default -> System.out.println("Unknown choice.");
            }
        }
    }

    private void changeDiscount(Enrollment e) {
        if (e.getStatus() != EnrollmentStatus.PENDING) {
            System.out.println("The discount can only be changed before payment.");
            return;
        }
        e.setDiscountStrategy(chooseDiscount());
        System.out.println(describe(e));
    }

    private void pay(Enrollment e) {
        String method = ask("Pay with 1 Wallet, 2 Bank");
        if (method.equals("1")) facade.pay(e, wallet);
        else if (method.equals("2")) facade.pay(e, bank);
        else System.out.println("Unknown choice.");
    }

    private void showEnrollments() {
        if (enrollments.isEmpty()) System.out.println("No enrollments yet.");
        for (int i = 0; i < enrollments.size(); i++) {
            System.out.println((i + 1) + ". " + describe(enrollments.get(i)));
        }
    }

    private void withEnrollment(java.util.function.Consumer<Enrollment> action) {
        showEnrollments();
        if (enrollments.isEmpty()) return;
        Enrollment e = pick(enrollments, "Enrollment number");
        if (e == null) return;
        try {
            action.accept(e);
        } catch (IllegalStateException ex) {
            System.out.println("Not allowed: " + ex.getMessage());
        }
    }

    private static String describe(Enrollment e) {
        return e.getCourse().getDescription() + " | " + e.getDiscountStrategy().getName()
                + " | price " + e.getFinalPrice() + " | " + e.getStatus();
    }

    private static <T> T pick(List<T> list, String prompt) {
        try {
            return list.get(Integer.parseInt(ask(prompt)) - 1);
        } catch (NumberFormatException | IndexOutOfBoundsException ex) {
            System.out.println("Invalid number.");
            return null;
        }
    }

    private static boolean yes(String question) {
        return ask(question + "? (y/n)").equalsIgnoreCase("y");
    }

    private static String ask(String prompt) {
        System.out.print(prompt + ": ");
        return IN.nextLine().trim();
    }

    private static List<Course> buildCatalogue() {
        return List.of(
                course("C1", "Java Basics", 100.0, "Getting Started", "Installing the JDK", "Hello World"),
                course("C2", "Design Patterns", 150.0, "Behavioural Patterns", "Strategy", "Observer"),
                course("C3", "Databases", 120.0, "Relational Model", "Tables and Keys", "Basic SQL"));
    }

    private static Course course(String id, String title, double price, String moduleTitle, String... lessons) {
        CourseModule module = new CourseModule(moduleTitle);
        for (String lesson : lessons) module.addLesson(new Lesson(lesson));
        Course course = new Course(id, title, price);
        course.addModule(module);
        return course;
    }
}
