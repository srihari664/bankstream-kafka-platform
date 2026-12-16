# services/payment-service

Status: planned skeleton; implementation and acceptance tests are not complete.

Milestone 03: payment API, validation, idempotency, state transitions and transactional outbox integration. The domain record and status enum are structural only; there is no executable service, persistence, validation or transition enforcement yet. `src/main/resources/db/changelog` is reserved for future Liquibase migrations.

See `docs/progress.md` at the repository root for detailed tasks and evidence.
