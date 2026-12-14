package com.assessment.waitlist;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Dependency-free automated test suite; run with ./run-tests.sh. */
public final class CourseEnrollmentServiceTest {
    private static int passed;
    public static void main(String[] args) throws Exception {
        run("available capacity", CourseEnrollmentServiceTest::availableCapacity);
        run("full capacity and FIFO promotion", CourseEnrollmentServiceTest::fifoPromotion);
        run("duplicate enrollment and waitlist requests", CourseEnrollmentServiceTest::duplicates);
        run("prerequisite failure", CourseEnrollmentServiceTest::prerequisiteFailure);
        run("ineligible queue head is skipped", CourseEnrollmentServiceTest::skipIneligible);
        run("invalid and repeated drops", CourseEnrollmentServiceTest::invalidAndRepeatedDrops);
        run("concurrent enrollments respect capacity", CourseEnrollmentServiceTest::concurrentCapacity);
        System.out.println("\nPassed: " + passed + "/7 tests");
    }

    private static void availableCapacity() {
        var s = new CourseEnrollmentService("C1", 2);
        eq(EnrollmentResult.Status.ENROLLED, s.enroll(new Learner("A", true)).status());
        eq(EnrollmentResult.Status.ENROLLED, s.enroll(new Learner("B", true)).status());
        eq(0, s.availableSeats()); eq(2, s.enrolledLearnerIds().size());
    }
    private static void fifoPromotion() {
        var s = new CourseEnrollmentService("C1", 1);
        s.enroll(new Learner("A", true));
        eq(EnrollmentResult.Status.WAITLISTED, s.enroll(new Learner("B", true)).status());
        eq(EnrollmentResult.Status.WAITLISTED, s.enroll(new Learner("C", true)).status());
        s.drop("A");
        eq("B", s.enrolledLearnerIds().get(0)); eq(java.util.List.of("C"), s.waitlistedLearnerIds());
    }
    private static void duplicates() {
        var s = new CourseEnrollmentService("C1", 1);
        var a = new Learner("A", true); var b = new Learner("B", true);
        s.enroll(a);
        eq(EnrollmentResult.Status.ALREADY_ENROLLED, s.enroll(a).status());
        s.enroll(b);
        eq(EnrollmentResult.Status.ALREADY_WAITLISTED, s.enroll(b).status());
        eq(1, s.enrolledLearnerIds().size()); eq(1, s.waitlistedLearnerIds().size());
    }
    private static void prerequisiteFailure() {
        var s = new CourseEnrollmentService("C1", 1);
        eq(EnrollmentResult.Status.INELIGIBLE, s.enroll(new Learner("X", false)).status());
        eq(0, s.enrolledLearnerIds().size()); eq(0, s.waitlistedLearnerIds().size());
    }
    private static void skipIneligible() {
        var s = new CourseEnrollmentService("C1", 1);
        s.enroll(new Learner("A", true));
        var b = new Learner("B", true); s.enroll(b);
        s.enroll(new Learner("C", true));
        s.updatePrerequisiteStatus("B", false);
        s.drop("A");
        eq("C", s.enrolledLearnerIds().get(0));
        eq(0, s.waitlistedLearnerIds().size());
    }
    private static void invalidAndRepeatedDrops() {
        var s = new CourseEnrollmentService("C1", 1);
        eq(EnrollmentResult.Status.INVALID_REQUEST, s.drop(" ").status());
        eq(EnrollmentResult.Status.NOT_ENROLLED, s.drop("A").status());
        s.enroll(new Learner("A", true));
        eq(EnrollmentResult.Status.DROPPED, s.drop("A").status());
        eq(EnrollmentResult.Status.NOT_ENROLLED, s.drop("A").status());
        eq(1, s.availableSeats());
    }
    private static void concurrentCapacity() throws Exception {
        var s = new CourseEnrollmentService("C1", 5);
        int count = 50; var pool = Executors.newFixedThreadPool(count); var ready = new CountDownLatch(count);
        var start = new CountDownLatch(1); var enrolled = new AtomicInteger();
        for (int i = 0; i < count; i++) {
            final int n = i;
            pool.submit(() -> { ready.countDown(); try { start.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                if (s.enroll(new Learner("L" + n, true)).status() == EnrollmentResult.Status.ENROLLED) enrolled.incrementAndGet(); });
        }
        ready.await(); start.countDown(); pool.shutdown();
        if (!pool.awaitTermination(10, TimeUnit.SECONDS)) throw new AssertionError("Executor timed out");
        eq(5, enrolled.get()); eq(5, s.enrolledLearnerIds().size()); eq(45, s.waitlistedLearnerIds().size());
    }
    private static void run(String name, ThrowingRunnable test) throws Exception {
        try { test.run(); passed++; System.out.println("[PASS] " + name); }
        catch (Throwable t) { System.err.println("[FAIL] " + name + ": " + t); throw t; }
    }
    private static void eq(Object expected, Object actual) {
        if (!java.util.Objects.equals(expected, actual)) throw new AssertionError("expected=" + expected + ", actual=" + actual);
    }
    @FunctionalInterface private interface ThrowingRunnable { void run() throws Exception; }
}
