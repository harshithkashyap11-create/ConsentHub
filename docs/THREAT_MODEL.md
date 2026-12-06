# Threat model

ConsentHub stores permissions and access metadata. UniVault stores original academic records and performs the final disclosure. TalentPortal can reach the provider API but cannot reach the provider or ConsentHub databases over the configured network.

| Risk | Prototype control |
| --- | --- |
| Token forgery or the wrong caller | Keycloak-signed JWTs, issuer and audience checks, role and authorized-client checks |
| Cross-user access | Student queries are scoped to the authenticated JWT subject. TalentPortal binds applications to the recruiter. |
| Scope expansion | Approval must stay inside the requested fields, duration and usage bounds. |
| Excessive disclosure | UniVault projects approved fields locally and evaluates fixed predicates. |
| Race between usage, revocation and disable | Conditional MongoDB updates and transactional decisions. Successful authorizations write against active grant and application records. |
| Replayed authorization | Unique provider, consumer and request identifier. A duplicate never returns a new allow. |
| Authorization unavailable | UniVault requires a successful allow decision before returning academic information. |
| Sensitive logs | Audit events contain IDs, decision and time. They omit tokens, secrets and academic values. |

The provider is trusted to authenticate the consumer and report its identity accurately. The local setup pre-links one fictional student. It does not implement self-service identity proof, transport security outside localhost, production database credentials, audit tamper resistance, or abuse controls such as rate limits. A participating consumer may misuse information it already received. Revocation affects decisions after the revocation is stored, while a previously authorized disclosure may complete.
