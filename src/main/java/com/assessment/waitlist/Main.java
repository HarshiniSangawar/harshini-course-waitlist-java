package com.assessment.waitlist;

/** Small runnable demonstration of the service slice. */
public final class Main {
    private Main() {}
    public static void main(String[] args) {
        CourseEnrollmentService service = new CourseEnrollmentService("JAVA-101", 2);
        Learner a = new Learner("L-001", true);
        Learner b = new Learner("L-002", true);
        Learner c = new Learner("L-003", true);

        System.out.println("Enroll L-001: " + service.enroll(a));
        System.out.println("Enroll L-002: " + service.enroll(b));
        System.out.println("Enroll L-003: " + service.enroll(c));
        System.out.println("Drop L-001: " + service.drop("L-001"));
        System.out.println("Enrolled: " + service.enrolledLearnerIds());
        System.out.println("Waitlist: " + service.waitlistedLearnerIds());
    }
}
