# services/ledger-service

Status: planned skeleton; implementation and acceptance tests are not complete.

Milestones 03 and 08: double-entry ledger, inbox idempotency, concurrency and recovery. The entry record and side enum are structural only; there is no executable service, database schema, atomic posting or balance enforcement yet. `src/main/resources/db/changelog` is reserved for future Liquibase migrations.

See `docs/progress.md` at the repository root for detailed tasks and evidence.
