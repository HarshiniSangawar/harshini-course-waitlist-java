package com.assessment.waitlist;

import java.util.Objects;

/** A learner and their current prerequisite eligibility. */
public final class Learner {
    private final String id;
    private boolean prerequisiteSatisfied;

    public Learner(String id, boolean prerequisiteSatisfied) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Learner id must not be blank");
        this.id = id;
        this.prerequisiteSatisfied = prerequisiteSatisfied;
    }

    public String id() { return id; }
    public boolean prerequisiteSatisfied() { return prerequisiteSatisfied; }
    void setPrerequisiteSatisfied(boolean value) { this.prerequisiteSatisfied = value; }

    @Override public boolean equals(Object other) {
        return other instanceof Learner learner && id.equals(learner.id);
    }
    @Override public int hashCode() { return Objects.hash(id); }
}
