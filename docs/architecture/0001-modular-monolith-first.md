# ADR 0001: Start with a modular monolith

- Status: Accepted
- Date: 2026-12-22

## Context

The project is intended to teach Jakarta EE fundamentals and later demonstrate a distributed system. Starting with multiple services immediately would add network, deployment, and data-consistency concerns before the domain boundaries are understood.

## Decision

Start with one Jakarta EE deployment organized into explicit business modules. Keep module APIs and persistence ownership explicit so that selected modules can be extracted later.

## Consequences

- The initial system is easier to run and debug.
- Business boundaries can be tested before they become network contracts.
- Extraction will still require deliberate work on data ownership, contracts, security, and distributed failure handling; it will not be a mechanical file move.
