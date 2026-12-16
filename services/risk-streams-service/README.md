# services/risk-streams-service

Status: planned skeleton; implementation and acceptance tests are not complete.

Milestone 07: Kafka Streams risk topology, windows, state stores and restoration. Only `RiskRule` and `RiskFinding` domain skeletons exist; no application, topology, thresholds, stream-table join, window, state store or broker integration is implemented. Planned synthetic INR examples are >50,000 per payment, >5 payments in five minutes and >100,000 per five-minute aggregate; rule boundaries, event-time and duplicate handling must be specified and tested. These examples are not compliance controls.

See `docs/progress.md` at the repository root for detailed tasks and evidence.
