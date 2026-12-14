package com.assessment.waitlist;

import java.util.*;

/** Atomic enrollment, drop and FIFO promotion operations for a single offering. */
public final class CourseEnrollmentService {
    private final CourseOffering offering;

    public CourseEnrollmentService(String courseId, int capacity) {
        this.offering = new CourseOffering(courseId, capacity);
    }

    public synchronized EnrollmentResult enroll(Learner learner) {
        if (learner == null) return EnrollmentResult.of(EnrollmentResult.Status.INVALID_REQUEST, "Learner is required.");
        String id = learner.id();
        if (offering.enrolled.containsKey(id))
            return EnrollmentResult.of(EnrollmentResult.Status.ALREADY_ENROLLED, "Learner is already enrolled.");
        if (offering.waitlisted.containsKey(id))
            return EnrollmentResult.of(EnrollmentResult.Status.ALREADY_WAITLISTED, "Learner is already on the waitlist.");
        if (!learner.prerequisiteSatisfied())
            return EnrollmentResult.of(EnrollmentResult.Status.INELIGIBLE, "Prerequisite is not satisfied.");

        if (offering.enrolled.size() < offering.capacity) {
            offering.enrolled.put(id, learner);
            verifyInvariants();
            return EnrollmentResult.of(EnrollmentResult.Status.ENROLLED, "Enrollment successful.");
        }
        offering.waitlisted.put(id, learner);
        offering.waitlistOrder.addLast(id);
        verifyInvariants();
        return EnrollmentResult.of(EnrollmentResult.Status.WAITLISTED, "Course is full; learner added to the waitlist.");
    }

    public synchronized EnrollmentResult drop(String learnerId) {
        if (learnerId == null || learnerId.isBlank())
            return EnrollmentResult.of(EnrollmentResult.Status.INVALID_REQUEST, "Learner id is required.");
        Learner removed = offering.enrolled.remove(learnerId);
        if (removed == null)
            return EnrollmentResult.of(EnrollmentResult.Status.NOT_ENROLLED, "Learner is not currently enrolled.");
        boolean promoted = promoteNextEligible();
        verifyInvariants();
        return EnrollmentResult.of(EnrollmentResult.Status.DROPPED, promoted
                ? "Enrollment dropped; the earliest eligible waitlisted learner was promoted."
                : "Enrollment dropped; no eligible waitlisted learner was available to promote.");
    }

    /** Updates eligibility for a learner already known to this offering, useful for prerequisite changes. */
    public synchronized EnrollmentResult updatePrerequisiteStatus(String learnerId, boolean satisfied) {
        if (learnerId == null || learnerId.isBlank())
            return EnrollmentResult.of(EnrollmentResult.Status.INVALID_REQUEST, "Learner id is required.");
        Learner learner = offering.waitlisted.get(learnerId);
        if (learner == null)
            return EnrollmentResult.of(EnrollmentResult.Status.INVALID_REQUEST, "Learner is not currently waitlisted.");
        learner.setPrerequisiteSatisfied(satisfied);
        return EnrollmentResult.of(EnrollmentResult.Status.ENROLLED, "Prerequisite status updated.");
    }

    private boolean promoteNextEligible() {
        while (offering.enrolled.size() < offering.capacity && !offering.waitlistOrder.isEmpty()) {
            String nextId = offering.waitlistOrder.removeFirst();
            Learner candidate = offering.waitlisted.remove(nextId);
            if (candidate != null && candidate.prerequisiteSatisfied()) {
                offering.enrolled.put(nextId, candidate);
                return true; // exactly one seat was opened by this drop
            }
            // An ineligible learner is skipped and permanently removed from this queue.
        }
        return false;
    }

    public synchronized List<String> enrolledLearnerIds() {
        return List.copyOf(offering.enrolled.keySet());
    }
    public synchronized List<String> waitlistedLearnerIds() {
        return List.copyOf(offering.waitlistOrder);
    }
    public synchronized int availableSeats() { return offering.capacity - offering.enrolled.size(); }
    public synchronized int capacity() { return offering.capacity; }

    private void verifyInvariants() {
        if (offering.enrolled.size() > offering.capacity)
            throw new IllegalStateException("Invariant violated: enrollment exceeds capacity");
        Set<String> enrolledIds = offering.enrolled.keySet();
        Set<String> queuedIds = new HashSet<>(offering.waitlistOrder);
        if (queuedIds.size() != offering.waitlistOrder.size())
            throw new IllegalStateException("Invariant violated: duplicate waitlist entry");
        if (!queuedIds.equals(offering.waitlisted.keySet()))
            throw new IllegalStateException("Invariant violated: waitlist order and membership differ");
        if (!Collections.disjoint(enrolledIds, queuedIds))
            throw new IllegalStateException("Invariant violated: learner is enrolled and waitlisted");
    }
}
