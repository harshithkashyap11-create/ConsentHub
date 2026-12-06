// Run in the consenthub database with mongosh.
db.consent_requests.createIndex({subjectId: 1})
db.consents.createIndex({subjectId: 1})
db.audit_events.createIndex({subjectId: 1, at: -1})
db.applications.createIndex({organisationId: 1})
db.organisations.createIndex({owner: 1})
// access_decisions uses its unique built-in _id index for replay protection.
