# Syllabus map

| Unit | Concept | Actual implementation |
| --- | --- | --- |
| I | HTML document and responsive CSS | [HTML](frontend/index.html), [CSS](frontend/src/style.css) |
| II | Asynchronous programming and error handling | [React entry](frontend/src/main.tsx) |
| III | Spring Boot, configuration and security | [application](backend/src/main/java/com/consenthub/ConsentHubApplication.java), [configuration](backend/src/main/resources/application.yml), [security](backend/src/main/java/com/consenthub/security/SecurityConfig.java) |
| III | Policy abstraction | [AccessPolicy](backend/src/main/java/com/consenthub/policy/AccessPolicy.java), [PolicyEngine](backend/src/main/java/com/consenthub/policy/PolicyEngine.java), [tests](backend/src/test/java/com/consenthub/policy/PolicyEngineTest.java) |
| III/V | Atomic conditional MongoDB update | [counter](backend/src/main/java/com/consenthub/authorization/AtomicUsageCounter.java), [concurrency tests](backend/src/test/java/com/consenthub/authorization/AtomicUsageCounterTest.java) |
| III | Consent lifecycle and validation | [lifecycle](backend/src/main/java/com/consenthub/consent/ConsentLifecycle.java), [tests](backend/src/test/java/com/consenthub/consent/ConsentLifecycleTest.java) |
| III/V | Transactional consent approval | [approval service](backend/src/main/java/com/consenthub/consent/ConsentApprovalService.java), [integration tests](backend/src/test/java/com/consenthub/consent/ConsentApprovalIntegrationTest.java) |
| IV | React components, hooks and rendering | [React entry](frontend/src/main.tsx) |
| V | MongoDB connection configuration | [configuration](backend/src/main/resources/application.yml), [Compose](compose.yaml); persistence and queries planned |

XML/DTD and Node.js notification service are optional and remain planned. Bootstrap is included in the frontend. This map will grow as features are implemented.
