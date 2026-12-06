# ConsentHub development instructions

Do not modify Brave or anything related to Brave, including its installation, profiles, data, settings, credentials, or running processes, under any circumstances.

When explicitly requested to “use the optimization workflow”, load ~/.codex/skills/optimization-workflow/SKILL.md for that task only.

Build a modular consent and disclosure-control prototype using React/TypeScript, Spring Boot, MongoDB and Keycloak. Keep academic records in the provider, never in ConsentHub. Use synthetic records only. Keep controllers thin, policies testable, and never rely on frontend checks for security. Deny by default; authenticate service identities and enforce resource ownership on the server. Do not hardcode credentials, include tokens or academic values in audit logs, or overstate guarantees. Enforce usage limits atomically and fail closed when authorization is unavailable. Update tests and documentation with changes, and keep SYLLABUS_MAP.md tied to real files. Commit after major verified changes.
