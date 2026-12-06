# ConsentHub

ConsentHub lets a student approve a limited disclosure from UniVault to TalentPortal. The demo uses one fictional academic record and a software engineering internship. TalentPortal can receive a yes or no answer to “Is the student's CGPA at least 8.0?” without receiving the exact CGPA.

## Run the local demo

Install Docker with Compose, Make, Bash, OpenSSL and curl. Run:

```sh
make demo
```

Open http://localhost:5173. The setup command generates private credentials in `.env`. Start with `recruiter` in TalentPortal and `student` in ConsentHub. The guide has the full sequence, including approval, access denial, audit history and revocation. [Faculty demo guide](docs/DEMO.md)

| Service | Local entry point |
| --- | --- |
| ConsentHub | http://localhost:5173 |
| UniVault | http://localhost:5173/univault |
| TalentPortal | http://localhost:5173/talentportal |
| Keycloak | http://localhost:8081 |
| ConsentHub API | http://localhost:8080 |
| UniVault API | http://localhost:8082 |
| TalentPortal API | http://localhost:8083 |

`make stop` stops the stack and preserves the demo volumes. Keep `.env` with the volumes because Keycloak imports its realm only on first startup.

## Verify

- `make test` runs the Spring tests, including MongoDB Testcontainers. It requires JDK 17+, Maven 3.9+, and Docker.
- `make build` installs locked frontend dependencies and builds React. It requires Node.js 22.
- After running `npm ci` and `npm exec playwright install chromium` in `frontend/`, run `make test-e2e` against the running stack.
- `make benchmark` runs the provider concurrency check and prints timing and throughput.
- `make seed-demo` creates indexes. The synthetic identity, application registrations and record are seeded automatically at startup.

The local Compose uses isolated databases without DB authentication and Keycloak in development mode. Keep it on localhost and use fictional records. The [architecture](docs/ARCHITECTURE.md), [threat model](docs/THREAT_MODEL.md), [API contract](frontend/public/openapi.json) and local [Swagger UI](http://localhost:5173/api-docs.html), [syllabus map](SYLLABUS_MAP.md), [benchmark](docs/BENCHMARK.md), and [roadmap](ROADMAP.md) describe the implementation and its limits.
