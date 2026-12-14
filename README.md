# Course Waitlist — Java 17

A bounded implementation of the assessment's one-offering enrollment, drop, and FIFO waitlist promotion workflow.

## Requirements

- JDK 17 or newer
- No external libraries or build tool required

## Run automated tests

From the repository root:

```sh
sh run-tests.sh
```

The script compiles production and test code with `javac --release 17`, then runs the automated test suite. It does not require Maven or network access.

## Run the demonstration

```sh
sh run-demo.sh
```

## Assumptions

- Learners must satisfy the prerequisite when requesting enrollment.
- Initially ineligible learners are rejected and are not waitlisted.
- Eligibility is checked again at promotion time. An ineligible learner at the queue head is skipped and removed; the next eligible learner is promoted.
- Duplicate enrollment and waitlist requests are rejected with explicit result statuses.
- All operations are synchronized within one JVM.

See `docs/DESIGN_SPECIFICATION.md` for design, invariants, concurrency, tradeoffs, and limitations. See `docs/AI_USAGE_RECORD.md` for the prompt/use record and verification approach.
