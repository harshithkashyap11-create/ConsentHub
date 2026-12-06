# ConsentHub

An academic prototype for fine-grained consent between a student, an independent data provider (UniVault), and a consumer (TalentPortal). The provider keeps the original records and must enforce every authorization decision. Only fictional records are intended.

The [project specification](docs/PROJECT_SPECIFICATION.md) describes the intended system. See [roadmap](ROADMAP.md) for actual implementation status and [threat model](docs/THREAT_MODEL.md) for limits. Do not treat planned behavior as implemented or use the prototype with real personal data.

## Current state

This is an early foundation, not a working consent platform. The React screen displays backend health and cannot grant permissions. The backend has a policy evaluator and requires JWT authentication on non-health routes, but consent, identity provisioning, atomic authorization, provider enforcement and auditing are not yet implemented. The evaluator is a preview and must not be used to authorize disclosure. See [roadmap](ROADMAP.md).

## Local foundation

Install Docker and Compose, copy `.env.example` to `.env`, and choose local Keycloak administrator credentials. Run `make start`, then visit http://localhost:5173. Use `make stop` to stop services; persisted development volumes are retained. The Compose configuration is for local development only: MongoDB has no authentication, the identity provider uses development mode, and it must not be exposed publicly. Keycloak has no configured ConsentHub realm or users yet. The backend's MongoDB-aware health endpoint may initially report unavailable while the replica set elects a primary.

For local backend tests use Java 17+ and Maven 3.9+: `cd backend && mvn test`. For the UI build use Node 22+: `cd frontend && npm ci && npm run build`. Tests currently do not prove the real MongoDB or Keycloak integration.

The MongoDB-backed `AtomicUsageCounter` is an isolated primitive, tested against a real database for concurrent consumption and several denial cases. It is not exposed as an authorization API: replay protection, transactionally coupled decisions/audit, authenticated application status and provider integration are still required. The Maven tests use Testcontainers and therefore require a running Docker daemon.

The isolated consent lifecycle logic checks ownership, pending status, approved field subsets, expiration and usage bounds. It produces a request transition and a grant together. A MongoDB transaction persists both, and integration tests cover concurrent approval and rollback on insert failure. This service is not accessible through an API and requires an authenticated caller and trusted request-creation flow before use.
