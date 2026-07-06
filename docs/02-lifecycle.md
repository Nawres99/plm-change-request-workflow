# 02 - lifecycle

Goal: stop treating state as just another editable field. State changes go
through their own endpoint and follow a fixed set of allowed moves.

Decisions:
- The allowed moves live in the `ChangeState` enum as a map. It felt right to keep
  the rules next to the states they belong to.
- Two kinds of failure, two status codes. A move that is not on the map is a 409
  (the caller asked for something impossible). A move that is allowed but not yet
  earned, like review without a description, is a 422.
- Release can only come from approved. The map already enforces that, so there is
  no separate check for it.

API:
- `POST /api/change-requests/{id}/transitions` with `{"targetState": "IN_REVIEW"}`
