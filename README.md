# plm-change-request-workflow

A small Spring Boot service that models engineering change requests. It is a
personal project I use to learn how change management works in PLM systems like
Dassault Systemes ENOVIA, but built with plain Java tooling instead.

Right now (stage 1) it only does basic CRUD on change requests. The lifecycle
states, transition hooks and audit trail come in later stages. This README will
be rewritten properly once there is more to describe.

## Running it

You need Java 17 and Docker.

Start Postgres:

    docker compose up -d

Run the app:

    ./mvnw spring-boot:run

The API lives under `/api/change-requests`. There is a Swagger UI at
`/swagger-ui.html` once the app is up.

## Tests

    ./mvnw test

Tests use an in-memory H2 database, so Postgres does not need to be running for them.
