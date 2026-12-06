# Architecture

```mermaid
sequenceDiagram
    actor Recruiter
    actor Student
    participant TalentPortal
    participant ConsentHub
    participant UniVault
    Recruiter->>TalentPortal: Request academic eligibility
    TalentPortal->>ConsentHub: Create request using OAuth client credentials
    Student->>ConsentHub: Approve selected fields and limits after OIDC sign-in
    Recruiter->>TalentPortal: Check eligibility
    TalentPortal->>UniVault: Request disclosure as an authenticated consumer
    UniVault->>ConsentHub: Authorize using its provider credentials
    ConsentHub-->>UniVault: Record decision and atomically consume one use
    UniVault-->>TalentPortal: Return only authorized fields
    Student->>ConsentHub: Inspect access attempts and revoke remaining permissions
```

Keycloak issues human tokens to a public browser client using Authorization Code with PKCE. The frontend keeps access tokens in memory. Separate confidential Keycloak clients authenticate the integrations. Spring validates the issuer, signature, token dates and API audience. Controllers check Keycloak realm roles and the authorized client, and student reads and changes match the JWT subject.

The three Spring processes use one packaged codebase with distinct application modes. Each exposes only its own routes and has a separate MongoDB process on a private Compose network. UniVault alone stores the synthetic record. TalentPortal stores ownership of the recruiter application and its request ID. ConsentHub stores permissions and access metadata. The React app uses three routes to present these services through one local origin.

The MongoDB replica set lets ConsentHub commit a decision, audit event and usage decrement together. The counter matches grant identity, permitted fields, purpose and active status in its update filter, and checks expiry using database time. The unique decision key binds the provider, consumer and request ID. Replay receives a denial rather than a previous allow. On a successful access the transaction also writes against active application entries, so it conflicts with a concurrent disable. UniVault returns no data if it cannot obtain an allow response.

The prototype supports one pre-linked fictional student, one internship workflow, limited or unlimited use and fixed academic fields. Integration client provisioning is a separate administrator task. See the [threat model](THREAT_MODEL.md) for operational limits.
