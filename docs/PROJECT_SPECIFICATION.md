# **ConsentHub**

### **Final project specification, repository structure and implementation roadmap**

**Subject:** Full Stack Development\
**Product category:** Privacy infrastructure and cross-application authorisation\
**Tagline:** Share permission, not unnecessary information.

This will be our final architectural blueprint for ConsentHub, incorporating the weaknesses identified during the faculty review.

We will prioritise a working, secure consent-management engine over unnecessary features. The repository will be organised so that you can immediately locate the implementation of any syllabus concept during your viva.

# **1. Project overview**

## **1.1 Problem statement**

Whenever users apply for internships, scholarships or other services, they are frequently asked to submit documents containing more personal information than the receiving organisation actually needs.

For example, a recruiter may only need to verify whether a student has a CGPA of at least 8.0. Instead, the student might be asked to upload an entire marksheet.

Once shared, the student has limited control over subsequent access to that document.

ConsentHub provides an infrastructure through which independent applications can request specific information, and users can approve, restrict, monitor and revoke future access to that information.

## **1.2 Our proposed solution**

We will build three independent applications.

# **ConsentHub**

Main product

Manages permissions, consent requests, access policies, revocation and audit history.

# **UniVault**

Reference data provider

Stores fictional university records and enforces access permissions.

# **TalentPortal**

Reference data consumer

Allows recruiters to request and verify authorised academic information.

UniVault and TalentPortal are demonstration applications. ConsentHub is the actual product that we intend other developers to integrate into their software.

## **1.3 Target users**

| User                        | What they need                                            |
| --------------------------- | --------------------------------------------------------- |
| Students                    | Control which applications can access their records       |
| Recruiters                  | Verify eligibility without collecting complete marksheets |
| Universities                | Share selected academic information securely              |
| Scholarship organisations   | Verify eligibility requirements                           |
| Application developers      | Integrate reusable consent-management APIs                |
| Organisation administrators | Manage registered applications and access policies        |

Our initial market is education and recruitment. We will not attempt to support banking, medical or government data in version 1.

# **2. What makes ConsentHub different?**

ConsentHub is not a replacement for OAuth, OpenID Connect or Keycloak.

Those technologies will provide established identity and authorisation infrastructure. We will implement the application-specific consent-policy logic on top of them.

| Capability                       | Our implementation                           |
| -------------------------------- | -------------------------------------------- |
| Authentication                   | Established identity provider                |
| Application identity             | OAuth client registration and authentication |
| Field-level permissions          | Our consent-policy engine                    |
| Fixed eligibility verification   | Our disclosure-minimisation module           |
| Time-limited consent             | Our expiration policy                        |
| Single-use permissions           | Our atomic usage-limit enforcement           |
| Consent revocation               | Our consent lifecycle management             |
| Access history                   | Our audit-event system                       |
| External application integration | Our API contracts and provider enforcement   |

The principal contribution is a **reusable, fine-grained consent and disclosure-control layer for independently operated applications**.

We will not claim that these capabilities are individually unprecedented.

# **3. Complete user journey**

### **Example: Applying for a software internship**

1. **Student registration**

   The student signs into ConsentHub and links their verified UniVault identity.
2. **Internship application**

   The student applies for a position through TalentPortal.
3. **Consent request**

   TalentPortal requests verification of the student's academic eligibility.
4. **User approval**

   The student reviews the requested information, purpose, duration and usage limit.
5. **Protected API request**

   TalentPortal sends an authenticated verification request to UniVault.
6. **Policy evaluation**

   UniVault contacts ConsentHub to verify whether the request is authorised.
7. **Minimum disclosure**

   UniVault returns the authorised eligibility result rather than the entire academic record.
8. **Audit and revocation**

   The student can inspect access history and revoke future access.

## **3.1 Signature product feature**

## **Permission request**

TalentPortal · Internship eligibility verification

Full name

Branch

Graduation year

Exact CGPA

CGPA eligibility (8.0 or above)

Complete marksheet

Permission validity

1 hour

24 hours

7 days

Maximum permitted accesses

One time

Five times

Unlimited

Approve selected permissionsInteractive UI concept. This demonstration does not grant real data permissions or execute backend security checks.

The most important feature is the ability to verify a predefined eligibility condition without revealing the original value.

For example:

```
{
  "verification": "cgpa_at_least_8",
  "eligible": true
}
```

Instead of:

```
{
  "cgpa": 8.72,
  "semester_marks": [],
  "academic_history": []
}
```

This is data minimisation, not zero-knowledge cryptography. We will use fixed, approved predicates to limit the risk of applications inferring exact values through repeated queries.

# **4. Technology stack**

| Layer               | Technology          | Reason                                                |
| ------------------- | ------------------- | ----------------------------------------------------- |
| Frontend            | React               | Component-based UI                                    |
| Styling             | CSS, Bootstrap      | Responsive design                                     |
| Frontend language   | TypeScript          | Better type safety                                    |
| Backend             | Java Spring Boot    | REST APIs and dependency injection                    |
| Backend security    | Spring Security     | Authentication and authorisation integration          |
| Identity provider   | Keycloak            | Established OAuth/OIDC implementation                 |
| Database            | MongoDB             | Flexible consent and application permission documents |
| Notifications       | Node.js, optional   | Event-driven notification service                     |
| XML                 | XML and DTD         | Optional permission-manifest exchange                 |
| API documentation   | OpenAPI and Swagger | Developer integration                                 |
| Unit testing        | JUnit, Vitest       | Backend and frontend correctness                      |
| Integration testing | Testcontainers      | Real database and service tests                       |
| End-to-end testing  | Playwright          | Complete user journeys                                |
| Deployment          | Docker Compose      | Reproducible local environment                        |
| Version control     | Git and GitHub      | Source management and CI                              |

### **Architectural decisions**

We will initially use a **modular monolithic Spring Boot backend**, not dozens of microservices.

UniVault and TalentPortal will run separately, with their own data and application identities.

MongoDB is selected partly for your Full Stack syllabus. PostgreSQL would also be a reasonable alternative, particularly if complex relational constraints become central. MongoDB must therefore be justified through its actual document model and tested atomic update operations, not the usual claim that NoSQL is automatically faster.

Node.js and XML will remain optional unless your faculty requires those syllabus units to be demonstrated.

# **5. Complete system architecture**

ConsentHub stores permission metadata. UniVault retains the original academic information and independently enforces access decisions.

## **5.1 Backend responsibilities**

| Module        | Responsibility                                         |
| ------------- | ------------------------------------------------------ |
| Identity      | Identify authenticated users and applications          |
| Organisation  | Manage registered organisations                        |
| Application   | Register trusted providers and consumers               |
| Consent       | Manage requests and permission lifecycle               |
| Policy        | Evaluate field, purpose, expiry and usage restrictions |
| Authorisation | Validate and atomically consume access permissions     |
| Audit         | Record authorised and rejected access attempts         |
| Notification  | Inform users about consent activity                    |
| Integration   | Expose documented APIs for external applications       |

## **5.2 User roles**

| Permission                  | Student | Developer | Administrator |
| --------------------------- | ------- | --------- | ------------- |
| Approve own consent         | ✓       |           |               |
| Revoke own consent          | ✓       |           |               |
| View own access history     | ✓       |           |               |
| Register applications       |         | ✓         |               |
| Manage own application      |         | ✓         |               |
| Test authorised API access  |         | ✓         |               |
| Approve organisations       |         |           | ✓             |
| Disable an application      |         |           | ✓             |
| View platform-level metrics |         |           | ✓             |

External service identities are distinct from human user accounts. Administrators do not automatically receive permission to inspect students' original academic records.

# **6. Final complete repository structure**

This structure is intentionally cleaner than our earlier version. Important features have dedicated implementation files, while small related functions stay together.

The entire project will be maintained in a single Git repository containing three independently deployable applications.

```
ConsentHub/
│
├── frontend/
│   ├── index.html
│   ├── package.json
│   ├── vite.config.ts
│   ├── tsconfig.json
│   ├── public/
│   │   └── favicon.svg
│   │
│   └── src/
│       ├── main.tsx
│       ├── App.tsx
│       │
│       ├── assets/
│       │   ├── images/
│       │   └── icons/
│       │
│       ├── styles/
│       │   ├── global.css
│       │   ├── theme.css
│       │   └── responsive.css
│       │
│       ├── components/
│       │   ├── Navbar.tsx
│       │   ├── Sidebar.tsx
│       │   ├── ConsentCard.tsx
│       │   ├── PermissionCheckbox.tsx
│       │   ├── StatusBadge.tsx
│       │   ├── AuditTable.tsx
│       │   ├── LoadingSpinner.tsx
│       │   └── ErrorMessage.tsx
│       │
│       ├── layouts/
│       │   ├── UserLayout.tsx
│       │   ├── DeveloperLayout.tsx
│       │   └── AdminLayout.tsx
│       │
│       ├── pages/
│       │   ├── auth/
│       │   │   ├── Login.tsx
│       │   │   └── AuthCallback.tsx
│       │   │
│       │   ├── user/
│       │   │   ├── Dashboard.tsx
│       │   │   ├── ConsentRequests.tsx
│       │   │   ├── ConsentDetails.tsx
│       │   │   ├── ActivePermissions.tsx
│       │   │   ├── AccessHistory.tsx
│       │   │   └── Notifications.tsx
│       │   │
│       │   ├── developer/
│       │   │   ├── DeveloperDashboard.tsx
│       │   │   ├── RegisterApplication.tsx
│       │   │   ├── ApplicationDetails.tsx
│       │   │   ├── ApiPlayground.tsx
│       │   │   └── ApiAnalytics.tsx
│       │   │
│       │   └── admin/
│       │       ├── AdminDashboard.tsx
│       │       ├── Organisations.tsx
│       │       └── ApplicationManagement.tsx
│       │
│       ├── routing/
│       │   ├── AppRoutes.tsx
│       │   └── ProtectedRoute.tsx
│       │
│       ├── hooks/
│       │   ├── useAuth.ts
│       │   ├── useConsent.ts
│       │   └── useNotifications.ts
│       │
│       ├── context/
│       │   └── AuthContext.tsx
│       │
│       ├── services/
│       │   ├── apiClient.ts
│       │   ├── consentApi.ts
│       │   ├── applicationApi.ts
│       │   └── auditApi.ts
│       │
│       ├── types/
│       │   ├── consent.ts
│       │   ├── application.ts
│       │   └── audit.ts
│       │
│       ├── utils/
│       │   ├── formValidation.ts
│       │   └── dateFormatting.ts
│       │
│       └── tests/
│           ├── ConsentCard.test.tsx
│           ├── PermissionCheckbox.test.tsx
│           └── formValidation.test.ts
│
├── backend/
│   ├── pom.xml
│   ├── Dockerfile
│   │
│   └── src/
│       ├── main/
│       │   ├── java/com/consenthub/
│       │   │   ├── ConsentHubApplication.java
│       │   │   │
│       │   │   ├── config/
│       │   │   │   ├── MongoConfig.java
│       │   │   │   └── OpenApiConfig.java
│       │   │   │
│       │   │   ├── security/
│       │   │   │   ├── SecurityConfig.java
│       │   │   │   ├── IdentityResolver.java
│       │   │   │   ├── RoleAuthorization.java
│       │   │   │   └── OrganisationAuthorization.java
│       │   │   │
│       │   │   ├── identity/
│       │   │   │   ├── UserProfile.java
│       │   │   │   ├── IdentityService.java
│       │   │   │   └── IdentityRepository.java
│       │   │   │
│       │   │   ├── organisation/
│       │   │   │   ├── Organisation.java
│       │   │   │   ├── OrganisationController.java
│       │   │   │   ├── OrganisationService.java
│       │   │   │   └── OrganisationRepository.java
│       │   │   │
│       │   │   ├── application/
│       │   │   │   ├── RegisteredApplication.java
│       │   │   │   ├── ApplicationController.java
│       │   │   │   ├── ApplicationService.java
│       │   │   │   └── ApplicationRepository.java
│       │   │   │
│       │   │   ├── consent/
│       │   │   │   ├── Consent.java
│       │   │   │   ├── ConsentRequest.java
│       │   │   │   ├── ConsentStatus.java
│       │   │   │   ├── ConsentController.java
│       │   │   │   ├── ConsentService.java
│       │   │   │   ├── ConsentLifecycle.java
│       │   │   │   ├── RevocationService.java
│       │   │   │   ├── ConsentRepository.java
│       │   │   │   └── ConsentRequestRepository.java
│       │   │   │
│       │   │   ├── policy/
│       │   │   │   ├── AccessPolicy.java
│       │   │   │   ├── PolicyContext.java
│       │   │   │   ├── PolicyDecision.java
│       │   │   │   ├── PolicyEngine.java
│       │   │   │   │
│       │   │   │   └── rules/
│       │   │   │       ├── IdentityPolicy.java
│       │   │   │       ├── FieldAccessPolicy.java
│       │   │   │       ├── PurposePolicy.java
│       │   │   │       ├── ExpirationPolicy.java
│       │   │   │       ├── UsageLimitPolicy.java
│       │   │   │       └── RevocationPolicy.java
│       │   │   │
│       │   │   ├── authorization/
│       │   │   │   ├── AccessController.java
│       │   │   │   ├── AccessService.java
│       │   │   │   ├── AtomicUsageCounter.java
│       │   │   │   └── AccessDecisionRepository.java
│       │   │   │
│       │   │   ├── audit/
│       │   │   │   ├── AuditEvent.java
│       │   │   │   ├── AuditController.java
│       │   │   │   ├── AuditService.java
│       │   │   │   └── AuditRepository.java
│       │   │   │
│       │   │   ├── notification/
│       │   │   │   ├── Notification.java
│       │   │   │   ├── NotificationController.java
│       │   │   │   └── NotificationService.java
│       │   │   │
│       │   │   ├── exceptions/
│       │   │   │   ├── ConsentException.java
│       │   │   │   ├── PolicyDeniedException.java
│       │   │   │   └── GlobalExceptionHandler.java
│       │   │   │
│       │   │   └── dto/
│       │   │       ├── CreateConsentRequest.java
│       │   │       ├── ApproveConsentRequest.java
│       │   │       ├── EvaluateAccessRequest.java
│       │   │       └── AccessResponse.java
│       │   │
│       │   └── resources/
│       │       ├── application.yml
│       │       └── application-test.yml
│       │
│       └── test/java/com/consenthub/
│           ├── consent/
│           │   ├── ConsentServiceTest.java
│           │   └── ConsentLifecycleTest.java
│           ├── policy/
│           │   └── PolicyEngineTest.java
│           ├── authorization/
│           │   ├── AtomicUsageCounterTest.java
│           │   └── ConcurrentAccessTest.java
│           ├── security/
│           │   ├── AuthorizationTest.java
│           │   └── OrganisationIsolationTest.java
│           └── integration/
│               └── ConsentWorkflowTest.java
│
├── integrations/
│   │
│   ├── univault/
│   │   ├── frontend/
│   │   │   ├── src/
│   │   │   │   ├── StudentRecords.tsx
│   │   │   │   └── App.tsx
│   │   │   └── package.json
│   │   │
│   │   ├── backend/
│   │   │   ├── src/main/java/com/univault/
│   │   │   │   ├── UniVaultApplication.java
│   │   │   │   ├── StudentRecord.java
│   │   │   │   ├── StudentRecordRepository.java
│   │   │   │   ├── StudentIdentityMapping.java
│   │   │   │   ├── ProtectedRecordController.java
│   │   │   │   ├── ConsentHubClient.java
│   │   │   │   ├── ProviderEnforcementService.java
│   │   │   │   ├── FieldProjectionService.java
│   │   │   │   ├── EligibilityVerification.java
│   │   │   │   └── SecurityConfig.java
│   │   │   ├── src/main/resources/
│   │   │   ├── src/test/
│   │   │   └── pom.xml
│   │   │
│   │   ├── database/
│   │   │   └── seed_students.js
│   │   └── README.md
│   │
│   └── talentportal/
│       ├── frontend/
│       │   ├── src/
│       │   │   ├── InternshipListings.tsx
│       │   │   ├── ApplyForInternship.tsx
│       │   │   ├── VerificationStatus.tsx
│       │   │   └── App.tsx
│       │   └── package.json
│       │
│       ├── backend/
│       │   ├── src/main/java/com/talentportal/
│       │   │   ├── TalentPortalApplication.java
│       │   │   ├── InternshipApplication.java
│       │   │   ├── InternshipController.java
│       │   │   ├── InternshipService.java
│       │   │   ├── InternshipRepository.java
│       │   │   ├── ConsentRequestClient.java
│       │   │   ├── UniVaultClient.java
│       │   │   ├── VerificationService.java
│       │   │   └── SecurityConfig.java
│       │   ├── src/main/resources/
│       │   ├── src/test/
│       │   └── pom.xml
│       │
│       ├── database/
│       │   └── seed_internships.js
│       └── README.md
│
├── notification-service/        # Phase 9, optional
│   ├── src/
│   │   ├── server.js
│   │   ├── eventEmitter.js
│   │   ├── notificationHandler.js
│   │   └── eventStream.js
│   ├── tests/
│   └── package.json
│
├── database/
│   └── mongodb/
│       ├── collections.js
│       ├── validators.js
│       ├── indexes.js
│       ├── aggregation_queries.js
│       ├── seed.js
│       └── init_replica_set.js
│
├── xml/                         # Phase 9, optional
│   ├── consent_manifest.dtd
│   ├── sample_manifest.xml
│   └── manifest_importer/
│
├── protocol/
│   ├── openapi.yaml
│   └── schemas/
│       ├── consent_request.json
│       ├── access_request.json
│       └── policy_decision.json
│
├── tests/
│   ├── end_to_end/
│   │   ├── consent_workflow.spec.ts
│   │   ├── revocation.spec.ts
│   │   └── developer_workflow.spec.ts
│   ├── security/
│   │   ├── unauthorized_access/
│   │   ├── identity_spoofing/
│   │   ├── token_replay/
│   │   └── concurrent_requests/
│   └── integration/
│
├── benchmarks/
│   ├── policy_latency/
│   ├── concurrent_access/
│   ├── data_disclosure/
│   └── results/
│
├── infrastructure/
│   ├── keycloak/
│   │   └── realm-config.json
│   ├── docker/
│   └── deployment/
│
├── demo/
│   ├── setup_demo.sh
│   ├── run_demo.sh
│   └── DEMO_GUIDE.md
│
├── docs/
│   ├── PRODUCT.md
│   ├── REQUIREMENTS.md
│   ├── EXISTING_SOLUTIONS.md
│   ├── ARCHITECTURE.md
│   ├── DATA_MODEL.md
│   ├── API_GUIDE.md
│   ├── POLICY_ENGINE.md
│   ├── CONSENT_LIFECYCLE.md
│   ├── THREAT_MODEL.md
│   ├── TEST_PLAN.md
│   ├── BENCHMARK_REPORT.md
│   ├── USER_GUIDE.md
│   ├── LIMITATIONS.md
│   └── VIVA_QUESTIONS.md
│
├── tasks/
│   ├── phase-01/
│   ├── phase-02/
│   └── ...
│
├── scripts/
│   ├── setup.sh
│   ├── seed-demo.sh
│   ├── run-tests.sh
│   └── reset-demo.sh
│
├── .github/workflows/
│   ├── frontend-ci.yml
│   ├── backend-ci.yml
│   └── integration-ci.yml
│
├── .gitignore
├── .env.example
├── compose.yaml
├── Makefile
├── AGENTS.md
├── SYLLABUS_MAP.md
├── ROADMAP.md
├── CONTRIBUTING.md
├── CHANGELOG.md
├── LICENSE
└── README.md
```

## **6.1 Why this structure?**

The backend follows a **package-by-feature architecture**.

For example, everything related to consent management is grouped inside `consent/`, rather than scattered across enormous global controller, service and model directories.

If your faculty asks about consent revocation, you open `RevocationService.java`. If they ask about interfaces, you open `AccessPolicy.java` and its implementations. If they ask about concurrency, you open `AtomicUsageCounter.java` and `ConcurrentAccessTest.java`.

Clean, traceable and maintainable. We are not creating 300 empty files to give the illusion that work has happened.

# **7. Database design**

ConsentHub will own its own MongoDB database. UniVault and TalentPortal will have separate databases and credentials.

## **7.1 Main collections**

| Collection         | Responsibility                                   |
| ------------------ | ------------------------------------------------ |
| `users`            | User profiles linked to authenticated identities |
| `organisations`    | Registered universities and employers            |
| `applications`     | Approved provider and consumer applications      |
| `consent_requests` | Pending and resolved permission requests         |
| `consents`         | Approved permissions and restrictions            |
| `access_decisions` | Unique access-request identifiers and decisions  |
| `audit_events`     | Access and consent activity                      |
| `notifications`    | User notifications                               |

## **7.2 Consent document**

```
{
  "consentId": "CONSENT-001",
  "subjectId": "student-101",
  "providerId": "univault",
  "consumerId": "talentportal",
  "approvedFields": [
    "fullName",
    "branch",
    "graduationYear",
    "cgpa_at_least_8"
  ],
  "purpose": "INTERNSHIP_ELIGIBILITY",
  "status": "ACTIVE",
  "usageLimit": 1,
  "remainingUses": 1,
  "createdAt": "2027-01-01T10:00:00Z",
  "expiresAt": "2027-01-02T10:00:00Z",
  "version": 1
}
```

This is an illustrative document. Actual identifiers and timestamps will be generated by the system.

The consent document stores permission metadata, not the student's original marks.

## **7.3 Consent lifecycle**

Expiration must be enforced during every access evaluation. It cannot depend entirely on a background job or a delayed database cleanup process.

# **8. The heart of our project: Policy Engine**

This is the module that will distinguish ConsentHub from an ordinary CRUD application.

Every requested disclosure must satisfy all relevant policies.

Authenticated access request

IdentityPolicy.java

Is the authenticated consumer, provider and subject correct?

FieldAccessPolicy.java

Are all requested fields explicitly authorised?

PurposePolicy.java

Does the declared purpose match the grant?

ExpirationPolicy.java

Is the permission still valid?

RevocationPolicy.java

Has the permission been revoked?

UsageLimitPolicy.java

Are permitted accesses remaining?

**Atomic authorisation**

Revalidate permission and consume usage allowance

&#x20;**ALLOW**

&#x20;**DENY**

Any failed mandatory policy causes denial. UniVault releases data only after successful authorisation.

## **8.1 Java OOP implementation**

Each policy will implement a shared Java interface.

```
public interface AccessPolicy {

    PolicyDecision evaluate(PolicyContext context);

}
```

For example:

```
public class ExpirationPolicy implements AccessPolicy {

    @Override
    public PolicyDecision evaluate(PolicyContext context) {

        if (!context.currentTime()
                .isBefore(context.expiresAt())) {

            return PolicyDecision.deny(
                "CONSENT_EXPIRED"
            );
        }

        return PolicyDecision.allow();
    }
}
```

The `PolicyEngine` evaluates all the registered policies through their common interface.

This provides a genuine application of:

- Interfaces and abstraction.
- Encapsulation.
- Runtime polymorphism.
- Modular programming.
- Spring Boot dependency injection.

## **8.2 Concurrent request handling**

Imagine the user allows exactly one access, and two requests arrive simultaneously.

Both requests might pass an initial policy check. Therefore, the policy check alone cannot guarantee correctness.

`AtomicUsageCounter.java` must perform a conditional database operation that only succeeds while the grant remains active, unexpired, unchanged in version and has sufficient remaining usage.

### **Single-use consent concurrency**

Expected behaviour after atomic enforcement

**Request A**

Access granted

**Request B**

Access denied

Remaining accesses

# **0**

Either request may win. At most one can consume the last permission.

Successful access decisions and associated audit records will be persisted together using a MongoDB transaction where multiple documents are involved. Our development database will therefore use a replica-set configuration.

For version 1, the usage counter represents authorisations granted, not proof that the receiving application successfully downloaded the response. A network failure can consume a permission without delivering the information. This is a deliberate conservative security decision.

# **9. API design**

## **9.1 Consent management**

| Method | Endpoint                        | Purpose                      |
| ------ | ------------------------------- | ---------------------------- |
| POST   | `/api/v1/consent-requests`      | Create permission request    |
| GET    | `/api/v1/consent-requests`      | Retrieve accessible requests |
| GET    | `/api/v1/consents`              | Retrieve granted permissions |
| GET    | `/api/v1/consents/{id}`         | View permission details      |
| POST   | `/api/v1/requests/{id}/approve` | Approve request              |
| POST   | `/api/v1/requests/{id}/reject`  | Reject request               |
| POST   | `/api/v1/consents/{id}/revoke`  | Revoke permission            |

## **9.2 Access authorisation**

| Method | Endpoint                   | Purpose                                        |
| ------ | -------------------------- | ---------------------------------------------- |
| POST   | `/api/v1/access/preview`   | Preview whether a request meets current policy |
| POST   | `/api/v1/access/authorize` | Atomically authorise a protected disclosure    |
| GET    | `/api/v1/audit-events`     | Retrieve permitted audit history               |

Preview does not consume usage allowance and does not itself authorise data disclosure.

The final authorisation request is made by the trusted data provider after it authenticates the requesting consumer. Consumer identity must be derived from verified credentials, not blindly accepted from a JSON request.

## **9.3 Developer and administrator APIs**

| Method | Endpoint                                   | Purpose                  |
| ------ | ------------------------------------------ | ------------------------ |
| POST   | `/api/v1/organisations`                    | Register an organisation |
| POST   | `/api/v1/applications`                     | Register an application  |
| GET    | `/api/v1/applications`                     | View owned applications  |
| GET    | `/api/v1/applications/{id}`                | View application details |
| POST   | `/api/v1/admin/organisations/{id}/approve` | Approve organisation     |
| POST   | `/api/v1/admin/applications/{id}/disable`  | Disable application      |

Initial application credential provisioning can be administrator-managed. Fully automated identity-provider client provisioning is an enhancement.

# **10. UI design and pages**

## **ConsentHub**

Illustrative student dashboard

# **Your privacy, your control.**

# **4**

Active permissions

# **2**

Pending requests

# **18**

Data accesses

# **3**

Revoked permissions

**Registered applications**

**TalentPortal**

Internship eligibility

Active

**ScholarshipPortal**

Academic verification

Pending

**CareerConnect**

Profile verification

Revoked

Home

Permissions

History

Settings

The visual design should be clean, professional and privacy-focused. Green and neutral colours will work well, with dark-mode support added after the essential workflows.

## **Page inventory**

| Portal        | Screens                                                                     |
| ------------- | --------------------------------------------------------------------------- |
| Student       | Dashboard, requests, permission details, active permissions, access history |
| Developer     | Application registry, application details, API playground, analytics        |
| Administrator | Organisation approvals, application management, platform dashboard          |
| UniVault      | Student records and identity linking                                        |
| TalentPortal  | Internship listings, application form, verification status                  |

# **11. Implementation phases**

We will use a milestone-based development approach. Every phase must produce something working and testable before we proceed to the next.

### **15-week development roadmap**

Proposed academic development schedule. Actual submission dates and team availability have not been established.

## **Phase 0 — Research and requirements**

Week 1

### **Objective**

Establish the exact problem, project boundaries and security requirements before writing application code.

### **Implementation tasks**

- Study OAuth, OIDC, consent management and existing privacy platforms.
- Define student, provider, consumer, developer and administrator roles.
- Establish supported academic fields and fixed verification predicates.
- Prepare use-case diagrams and application architecture.
- Define the consent state machine and threat model.
- Confirm mandatory syllabus requirements with faculty.

### **Files to prepare**

```
README.md
AGENTS.md
SYLLABUS_MAP.md
ROADMAP.md
docs/PRODUCT.md
docs/REQUIREMENTS.md
docs/EXISTING_SOLUTIONS.md
docs/ARCHITECTURE.md
docs/THREAT_MODEL.md
```

**Completion condition:** A clearly defined MVP with agreed requirements and explicit limitations.

## **Phase 1 — Project foundation**

Week 2

### **Objective**

Create the development environment and connect the frontend, backend and database.

### **Tasks**

- Initialise the Git repository.
- Scaffold React using Vite.
- Initialise Spring Boot.
- Configure MongoDB and its development replica set.
- Create Docker Compose configuration.
- Configure environment variables.
- Implement a basic backend health endpoint.
- Connect React to that endpoint.
- Configure initial GitHub Actions workflows.

### **Important files**

```
frontend/package.json
frontend/src/App.tsx
frontend/src/services/apiClient.ts
backend/pom.xml
backend/src/main/resources/application.yml
database/mongodb/init_replica_set.js
compose.yaml
.env.example
Makefile
```

**Completion condition:** React can communicate with Spring Boot, and Spring Boot can communicate with MongoDB.

## **Phase 2 — Authentication and identity**

Week 3

### **Objective**

Authenticate human users and distinguish trusted external applications.

### **Tasks**

Configure Keycloak, create the required roles, implement browser authentication using Authorization Code with PKCE, register service identities and protect backend endpoints.

Implement ownership checks so that one student cannot inspect another student's consent records merely by changing an identifier in a URL.

### **Important files**

```
infrastructure/keycloak/realm-config.json

backend/.../security/
├── SecurityConfig.java
├── IdentityResolver.java
├── RoleAuthorization.java
└── OrganisationAuthorization.java

frontend/src/
├── context/AuthContext.tsx
├── hooks/useAuth.ts
└── routing/ProtectedRoute.tsx
```

**Completion condition:** Student, developer and administrator accounts have appropriately restricted access, and invalid or unauthorised API requests are rejected by the backend.

## **Phase 3 — Consent management**

Weeks 4–5

### **Objective**

Implement the complete permission-request lifecycle.

### **Tasks**

Create organisation and application registration, consent requests, approval of selected fields, rejection, expiration and revocation.

The approval endpoint must not allow users or consumers to silently expand permissions beyond the original request and supported application scopes.

### **Important files**

```
backend/.../consent/
├── Consent.java
├── ConsentRequest.java
├── ConsentStatus.java
├── ConsentController.java
├── ConsentService.java
├── ConsentLifecycle.java
├── RevocationService.java
└── ConsentRepository.java

frontend/src/pages/user/
├── ConsentRequests.tsx
├── ConsentDetails.tsx
└── ActivePermissions.tsx
```

**Completion condition:** An authenticated application can request access, a student can approve or reject it, and the resulting permission is stored correctly.

## **Phase 4 — Policy engine and atomic authorisation**

Weeks 6–7

### **Objective**

Implement the most technically important part of ConsentHub.

### **Tasks**

- Implement individual access policies.
- Combine them using `PolicyEngine`.
- Reject requests containing unauthorised fields.
- Enforce declared purpose and expiration.
- Implement usage limits.
- Prevent concurrent consumption of a single-use permission.
- Revalidate grant state at the point of authorisation.
- Persist authorisation decisions and audit events.
- Add denial reason codes.

### **Important files**

```
backend/.../policy/
├── AccessPolicy.java
├── PolicyContext.java
├── PolicyDecision.java
├── PolicyEngine.java
└── rules/

backend/.../authorization/
├── AccessService.java
├── AtomicUsageCounter.java
└── AccessDecisionRepository.java

backend/src/test/.../
├── PolicyEngineTest.java
└── ConcurrentAccessTest.java
```

### **Mandatory concurrency test**

Send 100 simultaneous requests against a consent grant with only one permitted use.

Expected result:

Successful authorisations

# **1**

Rejected requests

# **99**

These are acceptance criteria, not measured results.

**Completion condition:** Every policy is independently tested and the access engine passes concurrent-request tests against a real database.

This is our first major academic evaluation milestone.

## **Phase 5 — Independent application integration**

Weeks 8–9

### **Objective**

Prove that ConsentHub works between separate applications.

### **UniVault implementation**

Create fictional student records, establish trusted identity mappings, implement protected resource endpoints and contact ConsentHub for access authorisation.

### **TalentPortal implementation**

Create internship listings, implement applications, request consent and access the protected academic API.

### **Important files**

```
integrations/univault/backend/.../
├── ProtectedRecordController.java
├── ConsentHubClient.java
├── ProviderEnforcementService.java
└── StudentIdentityMapping.java

integrations/talentportal/backend/.../
├── InternshipController.java
├── ConsentRequestClient.java
└── UniVaultClient.java
```

**Completion condition:** TalentPortal can retrieve approved information from UniVault, but cannot directly access its database or bypass provider-side policy enforcement.

## **Phase 6 — Minimum disclosure engine**

Week 10

### **Objective**

Implement ConsentHub's signature privacy feature.

### **Tasks**

Support fixed verification predicates such as:

| Verification            | Permitted result |
| ----------------------- | ---------------- |
| CGPA at least 8.0       | True or false    |
| No pending subjects     | True or false    |
| Branch is IT or CSE     | True or false    |
| Graduation year is 2029 | True or false    |

The predicates execute inside UniVault, where the original records are stored.

### **Important files**

```
integrations/univault/backend/.../
├── EligibilityVerification.java
├── FieldProjectionService.java
└── ProviderEnforcementService.java

integrations/talentportal/backend/.../
└── VerificationService.java
```

**Completion condition:** TalentPortal can verify eligibility without receiving the original underlying values when the grant authorises only verification.

Arbitrary repeated threshold queries will not be allowed in the MVP.

## **Phase 7 — Audit history and notifications**

Week 11

### **Objective**

Make application access transparent to the user.

### **Tasks**

Record access requests, approval events, denied requests, revocations and consumption of permission allowances. Implement the user's access-history dashboard and basic notifications.

Audit events must avoid storing raw marksheets, access tokens or unnecessary sensitive information.

### **Important files**

```
backend/.../audit/
├── AuditEvent.java
├── AuditService.java
├── AuditController.java
└── AuditRepository.java

frontend/src/pages/user/
├── AccessHistory.tsx
└── Notifications.tsx

database/mongodb/aggregation_queries.js
```

**Completion condition:** Users can inspect who requested information, which permission was evaluated, the recorded outcome and when it happened.

## **Phase 8 — Developer console and administration**

Week 11, alongside Phase 7 if capacity permits

### **Objective**

Make ConsentHub usable by developers and administrators.

Implement application registration screens, an API playground using synthetic data, organisation approvals, application disabling and basic access analytics.

### **Important files**

```
frontend/src/pages/developer/
├── DeveloperDashboard.tsx
├── RegisterApplication.tsx
├── ApplicationDetails.tsx
└── ApiPlayground.tsx

frontend/src/pages/admin/
├── Organisations.tsx
└── ApplicationManagement.tsx

protocol/openapi.yaml
docs/API_GUIDE.md
```

**Completion condition:** A developer can register a demonstration application and understand how to integrate with the platform using the documented API.

Advanced analytics and self-service identity-provider provisioning can be postponed.

## **Phase 9 — Additional syllabus integration**

Week 12

### **Objective**

Demonstrate additional full-stack syllabus concepts where academically required.

| Feature                      | Syllabus application                                          |
| ---------------------------- | ------------------------------------------------------------- |
| Node.js notification service | Event emitters, listeners, callbacks, asynchronous processing |
| XML permission manifests     | XML structure, elements, attributes and DTD validation        |
| Responsive dashboard         | Bootstrap, CSS, responsive layouts                            |
| React forms and routing      | Events, state, props, conditional rendering                   |

The notification service should receive only necessary event metadata. The XML importer should validate against a controlled local DTD and prohibit external entity resolution and untrusted external DTD fetching.

**Completion condition:** Any additional feature is actually integrated and demonstrable, not merely a standalone file created for marks.

If time is limited and these components are not mandatory, prioritise testing instead.

## **Phase 10 — Security testing and benchmarking**

Weeks 13–14

### **Objective**

Attempt to break our own application before faculty does it for us.

### **Test scenarios**

| Scenario                                   | Expected result                                                                               |
| ------------------------------------------ | --------------------------------------------------------------------------------------------- |
| Missing authentication                     | Denied                                                                                        |
| Invalid token                              | Denied                                                                                        |
| Wrong application identity                 | Denied                                                                                        |
| Different student's consent ID             | Denied                                                                                        |
| Expired permission                         | Denied                                                                                        |
| Revoked permission                         | Denied                                                                                        |
| Unapproved field requested                 | Denied                                                                                        |
| Incorrect declared purpose                 | Denied                                                                                        |
| Single-use consent, concurrent requests    | Only one authorisation                                                                        |
| Direct request to UniVault without consent | Denied                                                                                        |
| Application disabled                       | Future authorisations denied                                                                  |
| Duplicate authorisation request            | Must not create additional usage allowance or disclosure permission                           |
| ConsentHub unavailable                     | Provider fails closed                                                                         |
| Revocation during access                   | No authorisation may succeed after the revocation has taken effect in the authorisation store |

The last scenario requires careful interpretation. A disclosure already authorised before revocation may still complete. We cannot guarantee that previously released information disappears.

### **Performance metrics**

| Metric                       | What we measure                                     |
| ---------------------------- | --------------------------------------------------- |
| Authorisation latency        | Time required to evaluate an access request         |
| Concurrent throughput        | Requests processed per second                       |
| Revocation enforcement delay | Time until subsequent access is rejected            |
| Disclosure reduction         | Amount of unnecessary information avoided           |
| Policy correctness           | Percentage of expected test outcomes                |
| Database overhead            | Storage and query cost of consent and audit records |

### **Benchmark report concept**

Hypothetical authorisation latency under different concurrent loads

0 ms35 ms70 ms105 ms140 ms1102550100

Illustrative values only. The final report will contain actual measured results, hardware details and test methodology.

## **Phase 11 — Release and faculty demonstration**

Week 15

### **Deliverables**

A working product, installation guide, independent demonstration applications, tested policy engine, API documentation, benchmark report, syllabus mapping, demonstration video and versioned GitHub release.

Proposed commands:

```
make setup
make start
make seed-demo
make test
make test-security
make benchmark
make demo
make stop
```

We will implement these commands as the corresponding development tasks are completed.

# **12. Complete Full Stack syllabus mapping**

This is the section I would place inside `SYLLABUS_MAP.md`, with clickable relative links to the real source files.

## **Unit I — Web fundamentals, HTML and CSS**

| Concept                     | File to show              |
| --------------------------- | ------------------------- |
| HTML document structure     | `frontend/index.html`     |
| HTML forms                  | `RegisterApplication.tsx` |
| CSS styling                 | `styles/global.css`       |
| CSS layouts                 | `layouts/UserLayout.tsx`  |
| Responsive design           | `styles/responsive.css`   |
| Client-server communication | `services/apiClient.ts`   |
| HTTP methods and responses  | `ConsentController.java`  |

## **Unit II — JavaScript and XML**

| Concept                  | File to show               |
| ------------------------ | -------------------------- |
| Variables and operators  | `utils/formValidation.ts`  |
| Control statements       | `utils/formValidation.ts`  |
| Functions                | `services/consentApi.ts`   |
| Form validation          | `RegisterApplication.tsx`  |
| Event handling           | `PermissionCheckbox.tsx`   |
| Asynchronous programming | `services/apiClient.ts`    |
| Promises and async/await | `services/consentApi.ts`   |
| XML syntax               | `xml/sample_manifest.xml`  |
| DTD                      | `xml/consent_manifest.dtd` |

XML coverage depends on completing the optional manifest-import feature.

## **Unit III — Bootstrap and Spring Boot**

| Concept                   | File to show                                  |
| ------------------------- | --------------------------------------------- |
| Bootstrap                 | `frontend/src/main.tsx` and styled components |
| Spring Boot application   | `ConsentHubApplication.java`                  |
| Dependency injection      | `PolicyEngine.java`                           |
| REST controllers          | `ConsentController.java`                      |
| Business logic            | `ConsentService.java`                         |
| Database connectivity     | `ConsentRepository.java`                      |
| Exception handling        | `GlobalExceptionHandler.java`                 |
| Application configuration | `application.yml`                             |

## **Unit IV — React**

| Concept                                 | File to show                |
| --------------------------------------- | --------------------------- |
| JSX                                     | `ConsentCard.tsx`           |
| Components                              | `components/`               |
| Props                                   | `PermissionCheckbox.tsx`    |
| State                                   | `ConsentDetails.tsx`        |
| Hooks                                   | `hooks/useConsent.ts`       |
| Effects and lifecycle-related behaviour | `hooks/useNotifications.ts` |
| Event handling                          | `ConsentRequests.tsx`       |
| Conditional rendering                   | `ActivePermissions.tsx`     |
| Lists and keys                          | `AuditTable.tsx`            |
| Controlled forms                        | `RegisterApplication.tsx`   |
| Single-page application                 | `routing/AppRoutes.tsx`     |
| Context                                 | `context/AuthContext.tsx`   |

## **Unit V — Node.js and MongoDB**

| Concept             | File to show                                        |
| ------------------- | --------------------------------------------------- |
| Node.js application | `notification-service/src/server.js`                |
| Event emitters      | `eventEmitter.js`                                   |
| Event listeners     | `notificationHandler.js`                            |
| Callbacks           | `notificationHandler.js`                            |
| Timers              | `eventStream.js`, if used for connection heartbeats |
| MongoDB collections | `database/mongodb/collections.js`                   |
| Document validation | `validators.js`                                     |
| MongoDB CRUD        | `ConsentRepository.java`                            |
| Indexing            | `indexes.js`                                        |
| Aggregation         | `aggregation_queries.js`                            |

Node.js entries become implemented syllabus coverage only after the notification service is completed.

If your faculty specifically expects React class-component lifecycle methods or plain JavaScript, confirm whether modern React hooks and TypeScript are accepted before finalising those choices.

# **13. Security architecture and project limitations**

These are mandatory design rules, not optional enhancements.

| Risk                           | Our response                                                             |
| ------------------------------ | ------------------------------------------------------------------------ |
| Authentication vulnerabilities | Use established OAuth/OIDC libraries                                     |
| Forged consumer identity       | Validate authenticated application credentials                           |
| Cross-user data access         | Enforce ownership on backend requests                                    |
| Permission race conditions     | Conditional atomic updates and transactions                              |
| Token replay                   | Validate token context and protect authorisation requests against replay |
| Credential leakage             | Keep client secrets on trusted servers                                   |
| Excessive disclosure           | Provider-side field projection                                           |
| Arbitrary eligibility probing  | Approved fixed predicates                                                |
| Expired access                 | Validate expiration on every authorisation                               |
| Unavailable consent server     | Deny new protected disclosures                                           |

## **What we must never claim**

ConsentHub cannot guarantee that a consumer uses downloaded information only for its declared purpose. It cannot erase information already downloaded, force malicious data providers to cooperate or provide absolute anonymity.

It will enforce future disclosures through participating trusted providers. It is an academic prototype using fictional records, not a certified production privacy platform.

# **14. Development instructions for Codex**

We will develop using small implementation tasks instead of asking Codex to generate the entire application in one enormous prompt.

The following instructions should be placed in the repository's `AGENTS.md`.

# ConsentHub — Development Instructions

## Project objective

Build a modular consent-management and disclosure-control platform consisting of ConsentHub, UniVault and TalentPortal.

## Technology constraints

- React and TypeScript for the frontend.
- Java Spring Boot for backend services.
- MongoDB for persistence.
- Keycloak and established OAuth/OIDC libraries for identity.
- Do not introduce additional frameworks without documented justification.

## Architecture rules

- Follow package-by-feature organisation.
- Keep controllers thin and business logic in services.
- Keep policy rules independently testable.
- Separate original academic records from consent metadata.
- Enforce permissions on the server and at the data provider.
- Never treat frontend restrictions as security controls.
- Use synthetic records only.

## Coding rules

- Use descriptive variable, class and function names.
- Write modular, understandable code suitable for academic explanation.
- Document the purpose of important classes and functions.
- Avoid duplicated logic and unnecessary abstractions.
- Do not create empty files to simulate syllabus coverage.

## Security rules

- Never hardcode credentials.
- Use atomic conditional updates for usage limits.
- Deny access by default.
- Validate authenticated identity and resource ownership.
- Do not store sensitive academic data or tokens in audit logs.
- Do not claim security guarantees beyond the documented threat model.

## Academic requirements

Maintain SYLLABUS_MAP.md with links to actual implementations, relevant tests and explanations. Mark incomplete concepts as planned.

## Implementation workflow

1. Read the relevant task specification.
2. Review existing architecture and tests.
3. Implement only the assigned feature.
4. Add or update automated tests.
5. Execute the relevant verification commands.
6. Update technical documentation.
7. Report changed files, test outcomes and known limitations.

Do not proceed to unrelated phases or claim that tests passed without running them.

# **15. Faculty demonstration plan**

The entire final presentation should revolve around one convincing workflow.

### **Final live demonstration**

1. **Open three independent applications.**

   ConsentHub, UniVault and TalentPortal.
2. **Request academic verification.**

   TalentPortal requests the CGPA eligibility predicate.
3. **Approve the minimum required information.**

   Student grants verification without revealing exact CGPA.
4. **Perform the authorised request.**

   TalentPortal receives the eligibility result.
5. **Attempt unauthorised access.**

   Try requesting exact CGPA instead. UniVault rejects it.
6. **Demonstrate concurrency protection.**

   Send simultaneous requests against a separate single-use grant.
7. **Revoke an active permission.**

   Subsequent authorisation is denied.
8. **Inspect access history.**

   Show the recorded decisions and explain the corresponding source files.

## **Files to keep open during the viva**

| File                              | Why it matters                      |
| --------------------------------- | ----------------------------------- |
| `SYLLABUS_MAP.md`                 | Academic concept navigation         |
| `PolicyEngine.java`               | Our main technical contribution     |
| `AccessPolicy.java`               | Java interfaces and abstraction     |
| `AtomicUsageCounter.java`         | Concurrency correctness             |
| `ProviderEnforcementService.java` | Provider-side authorisation         |
| `EligibilityVerification.java`    | Minimum disclosure                  |
| `ConsentService.java`             | Consent-management workflow         |
| `SecurityConfig.java`             | Authentication and backend security |
| `ConsentDetails.tsx`              | React state and user interaction    |
| `ConcurrentAccessTest.java`       | Proof of correctness                |

# **16. Project priorities and definition of done**

### **ConsentHub development checklist**

0/22

**P0 — Essential working product**

Authentication and role-based access

Organisation and application registration

Consent requests, approval and rejection

Field-level permission enforcement

Expiration and revocation

Atomic usage-limit consumption

Independent UniVault and TalentPortal

Fixed eligibility verification

Basic audit history

Automated security and integration tests

**P1 — Full academic release**

Developer console and API documentation

Responsive React dashboard

Reproducible Docker environment

Benchmark report

Faculty demonstration scripts

Complete syllabus mapping and documentation

**P2 — Optional enhancements**

Node.js event-driven notifications

XML and DTD manifest import

Advanced access analytics

JavaScript integration SDK

Automated client provisioning

Dark mode

P0 must work before we attempt P1. Optional enhancements should not interfere with the reliability of the essential product.

# **17. Estimated resources**

| Parameter                    | Requirement                                 |
| ---------------------------- | ------------------------------------------- |
| Development platform         | Your existing Fedora laptop                 |
| Recommended RAM              | 16 GB                                       |
| Suggested free storage       | 10–20 GB                                    |
| Additional physical hardware | None                                        |
| Paid APIs                    | None required                               |
| AI model usage               | None required in the product                |
| Development duration         | 15 weeks                                    |
| Suggested weekly effort      | 6–8 hours                                   |
| Estimated total effort       | 90–120 hours for a tightly scoped prototype |
| Local development cost       | ₹0 in additional software fees              |

The time estimate is not a guarantee. Learning Spring Security, OAuth and concurrent database updates may require substantially more effort. Reduce optional features before compromising the core.

# **18. Resume entry**

After successful implementation and verification:

**ConsentHub — Fine-Grained Data Consent and Authorisation Platform**

*React, TypeScript, Java Spring Boot, MongoDB, OAuth 2.0, OpenID Connect, Docker*

- Developed a reusable consent-management platform enabling field-level, time-limited and revocable data access across independent applications.
- Implemented a modular policy engine and atomic usage-limit enforcement to prevent unauthorised and excessive disclosures under concurrent requests.
- Designed privacy-preserving eligibility verification that returns approved predicate results without exposing unnecessary academic information.
- Integrated independent data-provider and consumer applications using authenticated REST APIs.
- Implemented audit logging, automated security testing, performance benchmarks and reproducible deployment environments.

Only include bullets whose corresponding features are actually completed.

# **19. Final project specification**

# **ConsentHub v1.0**

Semester 4 · Full Stack Development

| Specification        | Final decision                                 |
| -------------------- | ---------------------------------------------- |
| Product              | Consent and disclosure infrastructure          |
| Domain               | Education and recruitment                      |
| Main applications    | ConsentHub, UniVault, TalentPortal             |
| Primary contribution | Fine-grained policy enforcement                |
| Frontend             | React and Bootstrap                            |
| Backend              | Spring Boot                                    |
| Database             | MongoDB                                        |
| Identity             | Keycloak                                       |
| Architecture         | Modular monolith with independent integrations |
| Development          | 12 implementation phases over 15 weeks         |
| Additional hardware  | None                                           |
| Distribution         | Open-source GitHub repository                  |

## **Where we begin**

The first thing we build is **not the dashboard**.

We build a small working vertical slice:

One authenticated student

One registered consumer

One protected provider resource

One consent grant

One successful authorised request

One rejected unauthorised request

One successful revocation

Once this works, we have proven the fundamental concept of ConsentHub. Everything else builds upon it.

**This is the final proposed architecture I would take forward into development.** It incorporates our faculty review, retains clear syllabus-to-code traceability and prioritises actual security logic over superficial features. The remaining decisions to confirm are your faculty's mandatory Node.js, XML and JavaScript requirements, team size and submission deadline.