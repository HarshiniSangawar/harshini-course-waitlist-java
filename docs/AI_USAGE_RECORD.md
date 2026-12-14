# AI Prompt and Use Record

## Engineering activity supported by AI

AI was used to help decompose the assessment, propose a small Java service design, identify state invariants and edge cases, draft focused test scenarios, and prepare design/setup documentation.

## Prompts used (representative record)

1. "Review this Course Waitlist assessment. Propose a minimal Java implementation for one course offering with enrollment, dropping, FIFO promotion, prerequisite eligibility, explicit assumptions, and no frontend or unnecessary infrastructure."
2. "Identify invariants and edge cases for an in-memory course enrollment and waitlist service, including duplicate requests, invalid drops, prerequisite changes while waiting, and concurrency."
3. "Create focused automated tests and a concise design specification for the implementation, and include runnable setup instructions."

## Relevant AI suggestions and disposition

| Suggestion | Disposition | Implementation / review |
|---|---|---|
| Use a small service boundary around one offering | Accepted | Implemented in `CourseEnrollmentService` and `CourseOffering`. |
| Use a FIFO queue plus membership map | Accepted | `ArrayDeque` preserves order; `LinkedHashMap` tracks membership and blocks duplicate waitlist entries. |
| Reject learners who fail prerequisites at initial enrollment | Accepted | `enroll` returns `INELIGIBLE` without changing state. |
| Define behavior if eligibility changes while waiting | Edited / made explicit | The assessment requires a consistent policy. This implementation skips and removes a now-ineligible queue head, then considers the next learner. |
| Protect state transitions from concurrent calls | Accepted with scope limitation | Synchronized service methods protect one service instance in one JVM; this is not a distributed locking solution. |
| Use a database and production API | Rejected for this submission | The assessment permits an in-memory fallback and explicitly limits scope. Production persistence is documented as follow-up work. |

## Verification evidence

The implementation includes `run-tests.sh`, which compiles main and test sources with `javac --release 17` and runs the dependency-free automated test harness. A first concurrency-test run exposed a test-harness latch setup issue (more tasks than worker threads were waiting before the start signal); the harness was corrected to provision one worker per submitted task before the final successful run. The tests assert capacity boundaries, FIFO order, duplicate handling, prerequisite rejection, skipping an ineligible waitlisted learner, invalid/repeated drops, and concurrent capacity protection. The recorded test results should be refreshed by running the script in the submission environment; do not treat this record as evidence of an external reviewer or production validation.

## Files informed

- `src/main/java/com/assessment/waitlist/CourseEnrollmentService.java`
- `src/main/java/com/assessment/waitlist/CourseOffering.java`
- `src/main/java/com/assessment/waitlist/Learner.java`
- `src/main/java/com/assessment/waitlist/EnrollmentResult.java`
- `src/test/java/com/assessment/waitlist/CourseEnrollmentServiceTest.java`
- `docs/DESIGN_SPECIFICATION.md`
- `README.md`

No credentials, secrets, or unnecessary personal data are included.
