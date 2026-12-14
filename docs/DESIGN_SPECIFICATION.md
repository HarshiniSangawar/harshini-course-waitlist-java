# Course Waitlist — Design Specification

## 1. Scope and service boundary

This implementation covers one course offering only: enroll a learner, drop an enrolled learner, and promote a waitlisted learner after a seat opens. It intentionally excludes UI, catalog, payments, identity integrations, multi-term registration, deployment, and external databases, as required by the assessment.

`CourseEnrollmentService` is the service boundary. `CourseOffering` owns capacity and collection state; `Learner` carries an identifier and current prerequisite status; `EnrollmentResult` returns explicit outcomes. `Main` is a small executable demonstration.

## 2. Assumptions and policy

- A learner ID uniquely identifies a learner within this offering.
- A learner must satisfy the prerequisite at the time of the enrollment request.
- An ineligible learner is rejected and is not placed on the waitlist.
- Prerequisite status can change after waitlisting. When a seat opens, the service checks the current status at the head of the queue.
- If the head learner is now ineligible, that learner is skipped and permanently removed from the queue; the next eligible learner is considered. This is a skip-and-remove policy, not a hold-in-place policy.
- A learner may be enrolled or waitlisted, never both. Repeated requests do not create additional records.
- A drop only succeeds for a currently enrolled learner. A successful drop promotes at most one eligible learner because exactly one seat was opened.

## 3. Data and API design

The service is constructed with `courseId` and positive `capacity`.

- `enroll(Learner)`: returns `ENROLLED`, `WAITLISTED`, a duplicate status, `INELIGIBLE`, or `INVALID_REQUEST`.
- `drop(learnerId)`: returns `DROPPED`, `NOT_ENROLLED`, or `INVALID_REQUEST`; promotes the earliest eligible learner if one exists.
- `updatePrerequisiteStatus(learnerId, satisfied)`: models an eligibility change for a learner currently waitlisted, so promotion-time eligibility can be re-evaluated.
- `enrolledLearnerIds()`, `waitlistedLearnerIds()`, `availableSeats()`, `capacity()`: read-only snapshots/values for inspection.

The implementation uses a `LinkedHashMap` for enrolled and waitlisted membership and an `ArrayDeque` for FIFO order. The map prevents duplicate membership; the deque preserves arrival order.

## 4. Invariants

1. `0 <= enrolledCount <= capacity`.
2. No learner ID appears more than once in the waitlist queue.
3. Waitlist queue membership equals waitlisted-map membership.
4. Enrolled and waitlisted IDs are disjoint.
5. Available seats equal `capacity - enrolledCount`.
6. Only a currently eligible learner can be enrolled or promoted.

The service checks structural invariants after successful enrollment and drop operations. All public operations are synchronized on the service instance so a concurrent enroll/drop/update cannot interleave its state transition.

## 5. Enrollment and promotion flow

Enrollment validates the learner, checks duplicate membership, checks prerequisite status, then either inserts into enrollment if a seat is available or appends to the FIFO waitlist. Drop validates the ID, removes the enrolled learner, then scans the queue from the front until it finds the first currently eligible learner or the queue becomes empty. Ineligible entries encountered during this scan are removed from both waitlist structures.

## 6. Concurrency and persistence

This bounded prototype uses in-process synchronization. It is safe for concurrent calls through the same service instance in one JVM, but it is not durable and does not coordinate multiple JVMs or service replicas. A production implementation would use a database transaction with row-level locking or optimistic concurrency/version checks, unique constraints on `(offering_id, learner_id)`, and an ordered waitlist sequence. Promotion and seat release would occur in one transaction.

## 7. Verification

Run `./run-tests.sh`. The dependency-free Java test harness covers available capacity, full capacity, duplicate enrollment and waitlist requests, FIFO promotion, prerequisite failure, a prerequisite becoming false while queued, invalid/repeated drops, and concurrent enrollment attempts. Run `./run-demo.sh` for a short end-to-end console demonstration.

## 8. Tradeoffs and limitations

- State is in memory and resets on process exit.
- One service object represents one offering; there is no multi-offering repository.
- Learner eligibility is represented by a boolean rather than a prerequisite graph or external academic record.
- The chosen skip-and-remove rule is explicit and deterministic but may not match every institution's policy.
- Synchronization serializes all calls for this offering and does not scale across processes.
- There is no authentication/authorization, audit log, persistence recovery, or API transport layer.
