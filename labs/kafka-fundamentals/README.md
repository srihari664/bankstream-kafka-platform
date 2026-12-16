# Kafka fundamentals lab

Status: skeleton only. This Maven module is isolated from the payment service and does not publish banking business events. It contains a synthetic event record, a unit test, and producer/consumer entry points that explicitly exit unsuccessfully until implemented. No Kafka producer, consumer or topic creation is implemented.

The planned lab uses deterministic synthetic JSON events with UUID event and correlation IDs, UTC timestamps, a stable key, explicit currency and decimal or integer minor-unit amounts. A disposable topic and consumer group will demonstrate key ordering, group assignment, replay and duplicate delivery. The implementation must configure bounded timeouts, manual offset handling and idempotent producer settings, and distinguish Kafka guarantees from external database side effects.

Before running it, implement and document explicit topic setup, producer and consumer commands, cleanup boundaries, unit and broker-backed tests. This isolated demo must not become a second business-event publication path after the transactional outbox is introduced in milestone 04. See `../../docs/progress.md` for current status and acceptance requirements.
