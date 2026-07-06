# plm-change-request-workflow

This is a small Spring Boot service that models engineering change requests. I
built it to understand how change management works in PLM tools like Dassault
Systemes ENOVIA, without needing a licence for any of them. The domain is the
interesting part here; the stack itself is deliberately boring.

A change request in this project is close to what ENOVIA calls an ECR. It has a
number, a description, a priority, the item it affects, and a state. It moves
through a lifecycle, and code runs on each move. That last part is the reason I
started the project, because it is the same shape as a JPO trigger firing on a
lifecycle promote or demote.

## Lifecycle

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> IN_REVIEW
    DRAFT --> CANCELLED
    IN_REVIEW --> APPROVED
    IN_REVIEW --> REJECTED
    IN_REVIEW --> CANCELLED
    APPROVED --> RELEASED
    RELEASED --> [*]
    REJECTED --> [*]
    CANCELLED --> [*]
```

The moves are not free-form. Each state knows which states it may move to, and
the service refuses anything else with a 409. On top of the map there are a few
business rules: a request needs a description and an affected item before it can
go to review, and it needs an assignee who is not the original requester before
it can be approved. Those rules live in a validation hook, which returns 422 when
they are not met.

## How it maps to ENOVIA

I am not claiming this is how ENOVIA is built inside. This is how I understand the
concepts from the outside, written in Java I can actually run and debug.

| This project                     | ENOVIA / 3DEXPERIENCE            |
|----------------------------------|----------------------------------|
| `ChangeRequest`                  | Engineering Change Request (ECR) |
| `ChangeState` + the allowed map  | lifecycle policy and its states  |
| transition endpoint              | promote / demote                 |
| `TransitionHook` beans           | JPO triggers on promote/demote   |
| `AuditEntry`                     | change history record            |

## Running it

You need Java 17 and Docker.

Start Postgres:

    docker compose up -d

Run the app:

    ./mvnw spring-boot:run

There is a Swagger UI at http://localhost:8080/swagger-ui.html.

### A few calls

Create one. The `X-User` header is whoever the audit trail should blame:

    curl -s -X POST http://localhost:8080/api/change-requests \
      -H 'Content-Type: application/json' -H 'X-User: alice' \
      -d '{"title":"tighten bracket","description":"holes off by 2mm",
           "requester":"alice","affectedItem":"bracket-A","priority":"HIGH"}'

Assign someone and send it to review:

    curl -s -X PUT http://localhost:8080/api/change-requests/1 \
      -H 'Content-Type: application/json' -H 'X-User: alice' \
      -d '{"title":"tighten bracket","description":"holes off by 2mm",
           "assignee":"bob","priority":"HIGH"}'

    curl -s -X POST http://localhost:8080/api/change-requests/1/transitions \
      -H 'Content-Type: application/json' -H 'X-User: alice' \
      -d '{"targetState":"IN_REVIEW"}'

List with optional filters, and read the history:

    curl -s 'http://localhost:8080/api/change-requests?state=IN_REVIEW&priority=HIGH'
    curl -s http://localhost:8080/api/change-requests/1/audit

## Tests

    ./mvnw test

Tests run on an in-memory H2 database, so Postgres does not need to be up for
them. Coverage is not even, on purpose. The lifecycle map and the transition
rules are tested properly because that is where the logic is; the plain CRUD is
barely touched, because there is not much there to get wrong.

## Status, and what is missing

Things I know are not done, roughly in the order I would tackle them:

- Authentication. The actor on every change comes from an `X-User` header that
  anyone can set. It is a stand-in until I wire up real auth.
- Pagination. The list endpoint returns everything. That is fine for a handful of
  rows and wrong for anything real.
- Affected items are free text. They should be proper references to parts, but
  that is a larger model than I wanted to take on here.
- One reviewer only. There is no concept of multiple approvals or roles yet.
- The schema is managed by Hibernate `ddl-auto`. Before this saw real data I would
  move to Flyway migrations.
- A rejected request is a dead end. In practice you would send it back to draft
  for rework, which the lifecycle map does not allow today.
