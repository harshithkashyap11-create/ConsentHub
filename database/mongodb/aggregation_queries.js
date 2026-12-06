// Development reporting on metadata only. No academic records are in this database.
db.audit_events.aggregate([
  {$group: {_id: {application: "$consumerId", allowed: "$allowed"}, attempts: {$sum: 1}}},
  {$sort: {attempts: -1}}
])
