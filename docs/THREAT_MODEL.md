# Threat model

ConsentHub stores consent metadata, not academic records. UniVault is responsible for obtaining an authenticated authorization decision before any protected disclosure; unavailability must deny disclosure. Requests must bind the subject, provider, consumer, approved fields and purpose. Authorization must atomically check active status, expiration, revocation, usage allowance and application status, and defend against replay. Authentication, ownership and isolation must be enforced server-side. Audit events must omit academic values, credentials and tokens.

The system cannot prevent subsequent misuse or deletion of data already disclosed, force a dishonest provider to enforce decisions, or guarantee anonymity. A disclosure authorized before revocation may complete afterward. This is an academic prototype, not a production-certified service. No actual security guarantee exists until the implementation and its tests establish it.
