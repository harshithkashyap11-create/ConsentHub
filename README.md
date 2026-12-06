# ConsentHub

ConsentHub is an academic consent and disclosure-control prototype built with React, Spring Boot, MongoDB and Keycloak. The frontend is in `frontend/`, the Java services are in `backend/`, and the Keycloak realm configuration is in `infrastructure/keycloak/`.

UniVault remains the source of the synthetic academic record. ConsentHub stores requests, grants, access decisions and audit metadata; it does not store academic values. Authorization checks identity, requested fields, purpose, grant status, expiry, remaining uses and application status in the backend. Usage is consumed atomically, and authorization outcomes, including policy denials and replays, are audited without academic values.

The frontend is a Vite development app. The backend runs in hub, provider and consumer modes and needs MongoDB configured as a replica set for transactions, plus Keycloak using the supplied realm. Start each service with its environment variables from `.env.example` (copy it to `.env` and provide local credentials). The previous Docker-based setup has been removed; provision MongoDB and Keycloak separately.

The sign-in page also allows registration of student accounts. Each new account has its own identity and student role; the example internship and UniVault record remain linked to the seeded demo student, so new accounts start without those demo requests or records. Existing Keycloak realms must enable registration and add `student` to the realm's default role, because realm import does not update an existing realm.

The management demo account combines the developer and administrator roles. It can register organisations and applications, approve organisations, and enable or disable applications. Existing realms need the developer role assigned to the administrator account; sign out and back in after role changes.

This project covers selected syllabus topics that fit the consent prototype, not the complete syllabus. See [SYLLABUS_MAP.md](SYLLABUS_MAP.md) for source-level mapping and intentional gaps.
