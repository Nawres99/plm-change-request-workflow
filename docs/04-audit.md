# 04 - audit trail

Goal: keep a history of what happened to each change request and who did it.

Decisions:
- `AuditEntry` rows are append-only. Create and update write their own entries;
  transitions write theirs through the audit hook from stage 3, which now saves a
  row instead of only logging.
- The actor comes from an `X-User` header. There is no auth yet, so this is a
  placeholder and the code says so. Missing header falls back to "anonymous".
- The hook runs inside the transition's transaction, so a state change and its
  audit row commit together or not at all.
- Hard delete also clears the history. In a real system the trail would outlive
  the request, but the data here is throwaway.

API:
- `GET /api/change-requests/{id}/audit`, newest first
