# ConsentHub

Academic consent-management prototype using React, Spring Boot, MongoDB and Keycloak. The frontend is in `frontend/`, the Java services in `backend/`, and the Keycloak realm configuration in `infrastructure/keycloak/`. The provider uses fictional academic records.

The previous Docker-based setup has been removed. To run the application, provision MongoDB (including a replica set for transactions) and Keycloak separately, configure the service environment variables, then run the backend in hub, provider and consumer modes and the frontend with Vite. The existing source and build configuration describe the required settings; an automated non-Docker setup is not yet provided.
