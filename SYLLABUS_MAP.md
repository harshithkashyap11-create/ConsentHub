# Selected syllabus map

ConsentHub demonstrates selected topics that support its consent and disclosure-control use case. It is not intended to implement every topic in the R-25 syllabus.

| Syllabus area | Existing implementation |
| --- | --- |
| Unit I: HTML and CSS | `frontend/index.html`, `frontend/src/main.tsx`, and `frontend/src/style.css` provide the page shell, navigation and responsive styling; forms are in the page components. |
| Unit II: JavaScript forms, events and asynchronous requests | The React/TypeScript pages use form submission, event handlers, component state and asynchronous API calls in `frontend/src/pages/StudentWorkspace.tsx`, `frontend/src/pages/IntegrationWorkspace.tsx`, and `frontend/src/services/apiClient.ts`. TypeScript is used instead of plain JavaScript. |
| Unit II: XML and DTD | Not used in this prototype. |
| Unit III: Bootstrap | Bootstrap CSS is loaded in `frontend/src/main.tsx`; project-specific styling is in `frontend/src/style.css`. |
| Unit III: Spring Boot, dependency injection and database connectivity | `backend/src/main/java/com/consenthub/ConsentHubApplication.java`, `backend/src/main/java/com/consenthub/consent/HubConfiguration.java`, and the consent, authorization and integration packages use Spring Boot and Spring Data MongoDB. |
| Unit IV: React SPA, JSX, components, state, events and forms | `frontend/src/main.tsx` and the page components in `frontend/src/pages/` implement the single-page interface and its interactive workflows. |
| Unit V: MongoDB | MongoDB is used by the Spring Boot services through Spring Data, for example in `backend/src/main/java/com/consenthub/consent/ConsentService.java` and `backend/src/main/java/com/consenthub/authorization/AuthorizationTransaction.java`. |
| Unit V: Node.js application accessing MongoDB | Not implemented as a server. Node.js/npm are used as frontend build and development tools; database access is performed by Java services. |

## Additional project technologies

Keycloak/OIDC, Spring Security, REST service-to-service calls, policy evaluation, atomic use limits and audit logging are included to demonstrate server-enforced consent controls. These go beyond the listed syllabus topics. Replacing the Spring Boot services with Node.js would cover the Unit V server technology but remove the Spring Boot application and dependency-injection work from Unit III. Replacing OIDC with a simplified local sign-in would reduce setup work but lose service-identity and role-based access checks. Neither replacement is required for this project's current scope.
