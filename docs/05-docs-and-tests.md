# 05 - docs and tests

Goal: write down what the project is and cover the parts that actually have logic.

Decisions:
- Rewrote the README for a reader who is not me: what it is, the lifecycle as a
  diagram, how it maps to ENOVIA, how to run it, and an honest list of what is
  missing.
- Tests focus on the lifecycle. Unit tests for the state map and the validation
  rules, and MockMvc tests for the happy path (draft to released), one move that
  is not allowed, and one that is blocked by a business rule.
- Did not chase full coverage. The CRUD glue is left mostly untested on purpose;
  there is little there worth a test.

Notes:
- Tests use H2 so they run without Postgres.
