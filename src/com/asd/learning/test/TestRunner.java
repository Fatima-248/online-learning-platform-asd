package com.asd.learning.test;

import com.asd.learning.decorator.*;
import com.asd.learning.facade.EnrollmentFacade;
import com.asd.learning.model.*;
import com.asd.learning.observer.*;
import com.asd.learning.payment.*;
import com.asd.learning.payment.external.LegacyBankGateway;
import com.asd.learning.strategy.*;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Minimal test runner with no external libraries, so the project compiles anywhere.
 * Run: java -cp out com.asd.learning.test.TestRunner
 */
public class TestRunner {
    private interface TestBody { void run() throws Exception; }

    private static int passed = 0;
    private static int failed = 0;
    private static final PrintStream REAL_OUT = System.out;

    public static void main(String[] args) {
        // Silence the application's own console output so the test report stays readable.
        System.setOut(new PrintStream(new OutputStream() {
            @Override public void write(int b) { }
        }));

        System.out.println();
        REAL_OUT.println("=== Strategy ===");
        strategyTests();
        REAL_OUT.println("=== Decorator ===");
        decoratorTests();
        REAL_OUT.println("=== Observer ===");
        observerTests();
        REAL_OUT.println("=== Adapter ===");
        adapterTests();
        REAL_OUT.println("=== Facade ===");
        facadeTests();
        REAL_OUT.println("=== Integration ===");
        integrationTests();

        REAL_OUT.println("\nResult: " + passed + " passed, " + failed + " failed, "
                + (passed + failed) + " total");
        if (failed > 0) System.exit(1);
    }

    // ---------- Strategy ----------
    private static void strategyTests() {
        test("NoDiscount keeps the price", () ->
                assertEquals(100.0, new NoDiscount().apply(100.0)));
        test("StudentDiscount takes 20%", () ->
                assertEquals(80.0, new StudentDiscount().apply(100.0)));
        test("CouponDiscount applies its own percent", () ->
                assertEquals(75.0, new CouponDiscount("C25", 25).apply(100.0)));
        test("CouponDiscount rejects percent above 100", () ->
                assertThrows(() -> new CouponDiscount("BAD", 150)));
        test("CouponDiscount rejects negative percent", () ->
                assertThrows(() -> new CouponDiscount("BAD", -5)));
        test("Strategy can be swapped at runtime", () -> {
            Enrollment e = newEnrollment(new Course("C1", "Java", 100.0));
            assertEquals(100.0, e.getFinalPrice());
            e.setDiscountStrategy(new StudentDiscount());
            assertEquals(80.0, e.getFinalPrice());
            e.setDiscountStrategy(new CouponDiscount("HALF", 50));
            assertEquals(50.0, e.getFinalPrice());
        });
    }

    // ---------- Decorator ----------
    private static void decoratorTests() {
        Course base = new Course("C1", "Java", 100.0);
        test("One decorator adds its price", () ->
                assertEquals(130.0, new CertificateDecorator(base).getCost()));
        test("Three decorators stack their prices", () -> {
            CourseItem item = new ExtraMaterialsDecorator(
                    new LiveSupportDecorator(new CertificateDecorator(base)));
            assertEquals(200.0, item.getCost());
        });
        test("Description is built through the wrapper chain", () -> {
            CourseItem item = new LiveSupportDecorator(new CertificateDecorator(base));
            assertEquals("Java + Certificate + Live Support", item.getDescription());
        });
        test("Order of wrapping does not change the total", () -> {
            double a = new CertificateDecorator(new LiveSupportDecorator(base)).getCost();
            double b = new LiveSupportDecorator(new CertificateDecorator(base)).getCost();
            assertEquals(a, b);
        });
        test("Title stays the same after wrapping", () ->
                assertEquals("Java", new CertificateDecorator(base).getTitle()));
        test("Wrapping does not change the original course", () -> {
            new CertificateDecorator(base);
            assertEquals(100.0, base.getCost());
        });
    }

    // ---------- Observer ----------
    private static class RecordingObserver implements Observer {
        final List<StatusChangeEvent> events = new ArrayList<>();
        @Override public void update(StatusChangeEvent event) { events.add(event); }
    }

    private static void observerTests() {
        test("All registered observers are notified", () -> {
            Enrollment e = newEnrollment(new Course("C1", "Java", 100.0));
            RecordingObserver a = new RecordingObserver();
            RecordingObserver b = new RecordingObserver();
            e.registerObserver(a);
            e.registerObserver(b);
            e.setStatus(EnrollmentStatus.PAID);
            assertEquals(1, a.events.size());
            assertEquals(1, b.events.size());
        });
        test("Event carries old and new status", () -> {
            Enrollment e = newEnrollment(new Course("C1", "Java", 100.0));
            RecordingObserver a = new RecordingObserver();
            e.registerObserver(a);
            e.setStatus(EnrollmentStatus.PAID);
            assertEquals(EnrollmentStatus.PENDING, a.events.get(0).getOldStatus());
            assertEquals(EnrollmentStatus.PAID, a.events.get(0).getNewStatus());
        });
        test("No notification when the status does not change", () -> {
            Enrollment e = newEnrollment(new Course("C1", "Java", 100.0));
            RecordingObserver a = new RecordingObserver();
            e.registerObserver(a);
            e.setStatus(EnrollmentStatus.PENDING);
            assertEquals(0, a.events.size());
        });
        test("Removed observer is not notified", () -> {
            Enrollment e = newEnrollment(new Course("C1", "Java", 100.0));
            RecordingObserver a = new RecordingObserver();
            e.registerObserver(a);
            e.removeObserver(a);
            e.setStatus(EnrollmentStatus.PAID);
            assertEquals(0, a.events.size());
        });
        test("Observer can unsubscribe while being notified", () -> {
            Enrollment e = newEnrollment(new Course("C1", "Java", 100.0));
            RecordingObserver survivor = new RecordingObserver();
            Observer oneShot = new Observer() {
                @Override public void update(StatusChangeEvent event) { e.removeObserver(this); }
            };
            e.registerObserver(oneShot);
            e.registerObserver(survivor);
            e.setStatus(EnrollmentStatus.PAID);
            assertEquals(1, survivor.events.size());
        });
        test("Dashboard observer counts active students", () -> {
            Enrollment e = newEnrollment(new Course("C1", "Java", 100.0));
            // It prints to the (silenced) console; we only check that it does not fail.
            e.registerObserver(new InstructorDashboardObserver());
            e.setStatus(EnrollmentStatus.PAID);
            e.setStatus(EnrollmentStatus.ACTIVE);
            e.setStatus(EnrollmentStatus.COMPLETED);
        });
    }

    // ---------- Adapter ----------
    private static void adapterTests() {
        PaymentProcessor bank = new BankGatewayAdapter(new LegacyBankGateway());
        test("Adapter approves a normal payment", () ->
                assertTrue(bank.pay("Fatima", 100.0).isSuccess()));
        test("Adapter converts dollars to cents correctly (19.99)", () ->
                assertTrue(bank.pay("Fatima", 19.99).isSuccess()));
        test("Adapter reports a decline above the gateway limit", () -> {
            PaymentResult r = bank.pay("Fatima", 6000.0);
            assertTrue(!r.isSuccess());
            assertTrue(r.getMessage().contains("Declined"));
        });
        test("Adapter reports an invalid request (blank payer)", () ->
                assertTrue(!bank.pay("  ", 100.0).isSuccess()));
        test("Adapter rejects a zero amount", () ->
                assertTrue(!bank.pay("Fatima", 0.0).isSuccess()));
        test("Wallet fails when the balance is not enough", () ->
                assertTrue(!new WalletPaymentProcessor(50.0).pay("Fatima", 100.0).isSuccess()));
        test("Wallet balance goes down after a payment", () -> {
            PaymentProcessor w = new WalletPaymentProcessor(100.0);
            assertTrue(w.pay("Fatima", 60.0).isSuccess());
            assertTrue(!w.pay("Fatima", 60.0).isSuccess());
        });
    }

    // ---------- Facade ----------
    private static EnrollmentFacade newFacade() { return new EnrollmentFacade(List.of()); }

    private static void facadeTests() {
        Student s = new Student("S1", "Fatima", "f@example.com");
        Course c = new Course("C1", "Java", 100.0);
        test("Full workflow reaches COMPLETED", () -> {
            EnrollmentFacade f = newFacade();
            Enrollment e = f.enroll(s, c, new NoDiscount());
            assertTrue(f.pay(e, new BankGatewayAdapter(new LegacyBankGateway())).isSuccess());
            f.startLearning(e);
            f.finish(e);
            assertEquals(EnrollmentStatus.COMPLETED, e.getStatus());
        });
        test("Failed payment keeps the status PENDING", () -> {
            EnrollmentFacade f = newFacade();
            Enrollment e = f.enroll(s, c, new NoDiscount());
            assertTrue(!f.pay(e, new WalletPaymentProcessor(1.0)).isSuccess());
            assertEquals(EnrollmentStatus.PENDING, e.getStatus());
        });
        test("Retry with another processor after a failure", () -> {
            EnrollmentFacade f = newFacade();
            Enrollment e = f.enroll(s, c, new NoDiscount());
            f.pay(e, new WalletPaymentProcessor(1.0));
            assertTrue(f.pay(e, new BankGatewayAdapter(new LegacyBankGateway())).isSuccess());
            assertEquals(EnrollmentStatus.PAID, e.getStatus());
        });
        test("Cannot start learning before paying", () -> {
            EnrollmentFacade f = newFacade();
            Enrollment e = f.enroll(s, c, new NoDiscount());
            assertThrows(() -> f.startLearning(e));
        });
        test("Cannot pay twice", () -> {
            EnrollmentFacade f = newFacade();
            Enrollment e = f.enroll(s, c, new NoDiscount());
            f.pay(e, new BankGatewayAdapter(new LegacyBankGateway()));
            assertThrows(() -> f.pay(e, new BankGatewayAdapter(new LegacyBankGateway())));
        });
        test("Cannot finish before the course is active", () -> {
            EnrollmentFacade f = newFacade();
            Enrollment e = f.enroll(s, c, new NoDiscount());
            assertThrows(() -> f.finish(e));
        });
        test("Facade registers its default observers", () -> {
            RecordingObserver a = new RecordingObserver();
            EnrollmentFacade f = new EnrollmentFacade(List.of(a));
            Enrollment e = f.enroll(s, c, new NoDiscount());
            f.pay(e, new BankGatewayAdapter(new LegacyBankGateway()));
            assertEquals(1, a.events.size());
        });
    }

    // ---------- Integration (patterns working together) ----------
    private static void integrationTests() {
        test("Student discount is charged on the decorated price", () -> {
            Course base = new Course("C1", "Java", 100.0);
            CourseItem full = new ExtraMaterialsDecorator(
                    new LiveSupportDecorator(new CertificateDecorator(base)));
            EnrollmentFacade f = newFacade();
            Enrollment e = f.enroll(new Student("S1", "Fatima", "f@example.com"),
                    full, new StudentDiscount());
            assertEquals(160.0, e.getFinalPrice());
            assertTrue(f.pay(e, new BankGatewayAdapter(new LegacyBankGateway())).isSuccess());
        });
        test("A payment too big for the gateway leaves the enrollment PENDING", () -> {
            Course expensive = new Course("C9", "Expensive", 6000.0);
            EnrollmentFacade f = newFacade();
            Enrollment e = f.enroll(new Student("S1", "Fatima", "f@example.com"),
                    expensive, new NoDiscount());
            assertTrue(!f.pay(e, new BankGatewayAdapter(new LegacyBankGateway())).isSuccess());
            assertEquals(EnrollmentStatus.PENDING, e.getStatus());
        });
    }

    // ---------- helpers ----------
    private static Enrollment newEnrollment(CourseItem course) {
        return new Enrollment(new Student("S1", "Fatima", "f@example.com"), course);
    }

    private static void test(String name, TestBody body) {
        try {
            body.run();
            passed++;
            REAL_OUT.println("  PASS  " + name);
        } catch (Throwable t) {
            failed++;
            REAL_OUT.println("  FAIL  " + name + " -> " + t);
        }
    }

    private static void assertTrue(boolean condition) {
        if (!condition) throw new AssertionError("condition is false");
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static void assertEquals(double expected, double actual) {
        if (Math.abs(expected - actual) > 0.0001) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static void assertEquals(int expected, int actual) {
        if (expected != actual) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static void assertThrows(TestBody body) {
        try {
            body.run();
        } catch (Exception expected) {
            return;
        }
        throw new AssertionError("expected an exception but none was thrown");
    }
}
