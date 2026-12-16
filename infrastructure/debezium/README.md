# infrastructure/debezium

Status: planned skeleton; implementation and acceptance tests are not complete.

Milestone 04: CDC connector configuration, outbox routing and operations. `connectors/postgres-outbox.template.json` is an intentionally incomplete reference template: do not register it. The payment database, outbox table, replication user, logical WAL, publication, slot lifecycle, payload encoding and field mappings do not exist yet. The Java outbox record is not persisted and is not an implementation of transactional outbox. First implement payment persistence and a migration, then verify table columns against the [Debezium 3.2 Event Router](https://debezium.io/documentation/reference/3.2/transformations/outbox-event-router.html) and [PostgreSQL connector](https://debezium.io/documentation/reference/3.2/connectors/postgresql.html) documentation. Use secrets outside Git; monitor retained WAL and never remove uncaptured events. No connector is registered by this skeleton.

See `docs/progress.md` at the repository root for detailed tasks and evidence.
