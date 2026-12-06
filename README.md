# ConsentHub

ConsentHub is an academic consent and disclosure-control prototype built with React, Spring Boot, MongoDB and Keycloak. The frontend is in `frontend/`, the Java services are in `backend/`, and the Keycloak realm configuration is in `infrastructure/keycloak/`.

UniVault remains the source of the synthetic academic record. ConsentHub stores requests, grants, access decisions and audit metadata; it does not store academic values. Authorization checks identity, requested fields, purpose, grant status, expiry, remaining uses and application status in the backend. Usage is consumed atomically, and authorization outcomes, including policy denials and replays, are audited without academic values.

The frontend is a Vite development app. The backend runs in hub, provider and consumer modes and needs MongoDB configured as a replica set for transactions, plus Keycloak using the supplied realm. Start each service with its environment variables from `.env.example` (copy it to `.env` and provide local credentials). The previous Docker-based setup has been removed; provision MongoDB and Keycloak separately.

This project covers selected syllabus topics that fit the consent prototype, not the complete syllabus. See [SYLLABUS_MAP.md](SYLLABUS_MAP.md) for source-level mapping and intentional gaps.
