package com.assessment.waitlist;

import java.util.*;

/** In-memory state for one course offering. All mutation is owned by CourseEnrollmentService. */
final class CourseOffering {
    final String courseId;
    final int capacity;
    final LinkedHashMap<String, Learner> enrolled = new LinkedHashMap<>();
    final LinkedHashMap<String, Learner> waitlisted = new LinkedHashMap<>();
    final ArrayDeque<String> waitlistOrder = new ArrayDeque<>();

    CourseOffering(String courseId, int capacity) {
        if (courseId == null || courseId.isBlank()) throw new IllegalArgumentException("Course id must not be blank");
        if (capacity < 1) throw new IllegalArgumentException("Capacity must be at least 1");
        this.courseId = courseId;
        this.capacity = capacity;
    }
}
