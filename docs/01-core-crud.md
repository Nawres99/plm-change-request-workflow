# 01 - core CRUD

Goal: get a change request into a database and back out again over REST, with
sensible validation and error responses. No lifecycle yet, everything starts and
stays in DRAFT.

Decisions:
- The readable number (`ECR-000123`) is derived from the primary key. Simple and
  unique, but not how a real tool numbers things. Left a TODO.
- `affectedItem` and `requester` are set once at creation. The update endpoint
  only touches title, description, assignee and priority.
- Kept a hard delete for now. A real change process would cancel instead.

API:
- `POST /api/change-requests`
- `GET /api/change-requests/{id}`
- `GET /api/change-requests` with optional `state` and `priority` filters
- `PUT /api/change-requests/{id}`
- `DELETE /api/change-requests/{id}`
