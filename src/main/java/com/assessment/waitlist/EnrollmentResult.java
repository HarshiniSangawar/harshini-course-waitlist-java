package com.assessment.waitlist;

/** Stable outcomes returned by enrollment and drop operations. */
public record EnrollmentResult(Status status, String message) {
    public enum Status {
        ENROLLED, WAITLISTED, ALREADY_ENROLLED, ALREADY_WAITLISTED,
        INELIGIBLE, INVALID_REQUEST, NOT_ENROLLED, DROPPED
    }

    public static EnrollmentResult of(Status status, String message) {
        return new EnrollmentResult(status, message);
    }
}
