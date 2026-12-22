# CollabSpace

A collaborative project-management and real-time communication platform built with React, Java, Jakarta EE, and MicroProfile.

## Current milestone

Milestone 0 establishes a reproducible local development environment with Docker Compose:

- React + Vite frontend
- Jakarta EE 11 backend on Open Liberty (Java 21)
- PostgreSQL for application data
- Keycloak backed by a separate PostgreSQL database

The application is intentionally a modular monolith at this stage. Chat will be extracted into a separate service later, after its module boundaries and persistence requirements are understood.

## Prerequisites

- Docker Desktop with the WSL 2 backend enabled (Windows)
- Git
- A code editor / IDE

Java and Node.js are used inside containers; they do not need to be installed on the host for this milestone.

## Run locally

1. Copy the example environment file:

   ```powershell
   Copy-Item .env.example .env
   ```

2. Review `.env` and change the local development passwords if desired.
3. Start the environment:

   ```powershell
   docker compose up --build
   ```

4. Open the services:

   - Frontend: <http://localhost:5173>
   - Backend health endpoint: <http://localhost:9080/api/health>
   - Keycloak admin console: <http://localhost:8081>
   - Application PostgreSQL: `localhost:5432`

   Keycloak's admin username and password are the values in `.env`.

5. Stop the containers:

   ```powershell
   docker compose down
   ```

   To delete local database volumes as well (this permanently deletes the local database data):

   ```powershell
   docker compose down -v
   ```

## Repository structure

```text
collab-space/
├── backend/          # Jakarta EE application
├── frontend/         # React application
├── infra/            # Local infrastructure configuration
├── docs/             # Architecture notes and decisions
├── .github/          # GitHub Actions workflows
├── compose.yaml
└── .env.example
```

## Development notes

- `start-dev` is used for Keycloak only in the local development environment. Do not use Keycloak development mode in production.
- `.env` contains local secrets and must never be committed.
- The Docker image tags in this starter are suitable for development. Before a production release, pin images to reviewed patch versions or immutable digests and provide production-grade secrets, TLS, backups, and network controls.
- Open Liberty starts with Jakarta EE 11 enabled. MicroProfile GraphQL and other MicroProfile features will be enabled when we reach those implementation phases.
