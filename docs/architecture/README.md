# Architecture notes

## Current state

The first iteration is a modular monolith deployed as one Jakarta EE application. Docker Compose also runs PostgreSQL and Keycloak as supporting services.

## Planned evolution

1. Establish clear modules and boundaries inside the monolith.
2. Implement the core relational domain in PostgreSQL.
3. Add Keycloak OIDC authentication and resource-level authorization.
4. Add MicroProfile GraphQL for selected frontend queries.
5. Build real-time collaboration with Jakarta WebSocket.
6. Persist chat history in Cassandra.
7. Extract the collaboration/chat module into an independently deployable service.
8. Introduce RabbitMQ for asynchronous domain events when there are multiple services.

## Architecture decision records

Architecture decisions will be recorded in this directory as numbered ADR files, for example `0001-modular-monolith-first.md`.
