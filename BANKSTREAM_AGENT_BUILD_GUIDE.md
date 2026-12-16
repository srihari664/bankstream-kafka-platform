# BankStream — Agent implementation and learning guide

**Repository:** `bankstream-kafka-platform`  
**Purpose:** Independent, production-oriented banking streaming and migration laboratory aligned to the IBM Kafka Engineer role.  
**Status:** Specification only; no implementation, test results, or production certification is implied.

## 0. Start here — instructions for the coding agent

Read this entire file before changing anything. Treat it as the project specification and agent operating contract. Save a copy as `AGENTS.md` at the repository root (or reference it from the existing AGENTS.md; do not overwrite existing instructions blindly). If using Claude Code, reference it from `CLAUDE.md` with `@AGENTS.md`. For Cline/Roo Code, explicitly attach this file to the first task and retain a pointer in the applicable project rules.

**First prompt to send the agent:**

> Read BANKSTREAM_AGENT_BUILD_GUIDE.md in full. Inspect the current workspace, OS, available JDK, Docker, Git, Python, memory and disk resources. Identify existing files and instructions without exposing secrets. Create a concise implementation plan and milestone tracker. Start only milestone 01 after explaining the proposed dependency versions, compatibility evidence, files and test commands. Do not implement later milestones, create remote repositories, push commits or provision cloud resources without my explicit permission. At the end of the milestone, run its tests, report actual results, teach me the implementation and stop for review.

**Operating rules**

- Act as a principal Java/Kafka engineer and reliability engineer. Implement one milestone at a time; prefer small reviewable changes, no speculative scaffolding.
- Use Java 21, a supported Spring Boot 3 release, Gradle Kotlin DSL and Wrapper, Kafka KRaft, Debezium, Kafka Connect, Kafka Streams, Avro and Schema Registry. Check current official compatibility matrices before selecting exact versions. Pin images, dependencies and CI actions; record choices in `docs/adr/0001-versions.md`. Do not blindly mix incompatible Kafka, Connect, converter and connector versions.
- PostgreSQL for transactional data, MySQL for reporting and a separate binlog CDC lab. Python for validation. Docker Compose locally; Kubernetes and GCP only after local tests pass.
- Use synthetic data only; no former employer code, configs, data, credentials or internal architecture. Do not claim this portfolio project was employment experience.
- Use immutable UUID event IDs, correlation IDs, UTC timestamps, explicit currencies and BigDecimal or integer minor units (never floating-point money). Validate currency precision; reconcile per currency.
- Use transactional outbox, idempotent consumers, bounded retry, DLQ, database constraints and optimistic locking. Distinguish Kafka transactional guarantees from external database side effects.
- Keep secrets outside Git; `.env.example` contains placeholders only. Bind lab ports to localhost where possible. Use least privilege. No destructive commands on non-lab systems. Never request broad GitHub access.
- Before each milestone: explain design, alternatives, files, risks and test plan. After each: run tests, capture actual commands, exit codes and sanitized logs, update README and progress, propose commit message, stop for approval.
- Never invent test output, benchmark numbers, coverage or screenshots. Record PASS/FAIL/BLOCKED/SKIPPED with reasons. If tools or resources are unavailable, state exactly what is blocked. Do not treat skipped tests as passing.
- No cloud provisioning, paid services, pushes, releases or destructive operations without explicit permission. Set budgets and teardown plan before cloud experiments.
- Use deterministic test data and eventual assertions with deadlines rather than arbitrary sleeps. Keep test profiles isolated; explicitly flag destructive reset commands.
- Maintain `docs/progress.md`: milestone, status, dependencies, actual evidence, open findings, next action. Resume by reading it and inspecting Git status, not regenerating completed work.

## 1. Target architecture and scope

```mermaid
flowchart TD
  P[Payment REST API] --> DB[(PostgreSQL payments + outbox)]
  DB --> D[Debezium source / Kafka Connect]
  D --> A[Kafka source cluster A]
  A --> L[Ledger consumer]
  L --> LD[(Ledger PostgreSQL)]
  A --> R[Kafka Streams risk engine]
  R --> RT[Risk events topic]
  A --> S[JDBC sink connector]
  S --> M[(MySQL reporting)]
  SR[Schema Registry] -. contracts .-> D
  SR -. contracts .-> L
  SR -. contracts .-> R
  A --> MM[MirrorMaker 2]
  MM --> B[Kafka target cluster B]
  A --> V[Python reconciliation]
  B --> V
  LD --> V
  M --> V
```

The lab simulates payment initiation, balanced ledger entries, CDC, reporting, risk detection and cluster migration. Prometheus/Grafana and structured logs cover operations. CI validates code, contracts and deployments. A notification service is optional, not on the critical path.

**Architecture decisions:** separate logical service databases and credentials; a shared local PostgreSQL instance is acceptable for the lightweight profile. Define ownership of topics and schemas. Payment creation returns an asynchronous acceptance response; ledger processing and completion state are separate steps. Risk rules are illustrative, not real compliance controls. Define explicit saga/state transitions and reconciliation rather than pretending cross-service ACID transactions exist.

**Profiles:** `dev` (single broker, core DBs/services), `connect` (Connect and registry), `resilience` (three brokers with controller quorum), `migration` (two distinct clusters and MM2), `observability` (metrics stack). Agent must document ports, resource estimates, startup order, health checks and exact commands. Never run every profile by default on a small laptop.

## 2. Repository layout

```text
bankstream-kafka-platform/
  AGENTS.md
  README.md
  LICENSE
  .gitignore
  .env.example
  settings.gradle.kts
  build.gradle.kts
  gradlew / gradlew.bat
  gradle/
  .github/workflows/
  .gitlab-ci.yml
  services/payment-service/
  services/ledger-service/
  services/risk-streams-service/
  services/notification-service/       # optional
  shared/event-contracts/
  shared/common-observability/
  infrastructure/docker/
  infrastructure/kafka/
  infrastructure/debezium/
  infrastructure/schema-registry/
  infrastructure/mirrormaker/
  infrastructure/kubernetes/
  infrastructure/terraform/
  automation/migration/
  automation/reconciliation/
  automation/data-generator/
  observability/prometheus/
  observability/grafana/
  tests/integration/
  tests/contract/
  tests/end-to-end/
  tests/performance/
  tests/failure-scenarios/
  docs/architecture/
  docs/adr/
  docs/runbooks/
  docs/test-results/
  docs/interview-preparation/
  docs/progress.md
```

Create directories only when needed. Use Gradle module paths consistently. Provide a root task interface (for example `check`, `integrationTest`, `contractTest`) and documented scripts for each lab. Examples below are proposed interfaces; the agent must implement them or document the actual equivalents before declaring a milestone complete. On Windows use `gradlew.bat`, `curl.exe` or PowerShell equivalents. Kafka CLI scripts may need to run inside the broker container; document exact service names.

## 3. Milestones — implementation prompts and independent tests

Copy the relevant milestone prompt into the agent, or instruct it to execute the named section. Dependencies are sequential unless explicitly stated. All acceptance targets are proposed, not measured.

### 01 — Foundation
**Agent prompt:** Create Gradle multi-module foundation with Java 21, supported Spring Boot 3, dependency catalog, wrapper, JUnit, JaCoCo, formatting and separate integration tests. Create Compose profiles and health checks for Kafka KRaft, PostgreSQL, MySQL, Connect, registry and optional UI. Pin compatible images, document listener mappings, volumes, resource requirements and local credentials. Provide start/stop/status/smoke scripts. Do not implement business logic yet.

**Test independently:** `java -version`, `docker version`, `docker compose version`, `./gradlew projects`, `./gradlew clean build`, `docker compose config`, `docker compose --profile dev up -d`, `docker compose ps`. Verify broker metadata, DB connectivity, readiness and clean restart. Ensure a fresh clone can start with only documented prerequisites.

**Evidence:** version ADR, actual build output, service health, ports and cleanup steps. **Commit:** `chore: initialize BankStream development infrastructure`.

### 02 — Kafka fundamentals
**Agent prompt:** Create producer and consumer for synthetic PaymentEvent. Explicitly create topics with keys, partitions, replication and retention. Configure acks, idempotence, compression, batching, consumer groups, offset commits, poll limits, auto.offset.reset. Demonstrate per-partition ordering, group distribution, independent groups, rebalances, replay and duplicates. Add JUnit and Kafka Testcontainers tests. Explain at-most-once, at-least-once and Kafka exactly-once scope. Use this initial JSON lab only; do not make it a second publishing path once the outbox is introduced.

**Test independently:** publish 100 known IDs; compare produced/consumed IDs. Verify same key maps consistently with unchanged partition configuration; inspect two consumers in one group and two separate groups; stop/restart a consumer and observe lag; reset an inactive disposable group and verify replay. Inspect producer failure when broker is down. Commands (adapt to actual listener/container):

```bash
kafka-topics.sh --bootstrap-server localhost:9092 --list
kafka-consumer-groups.sh --bootstrap-server localhost:9092 --all-groups --describe
```

**Evidence:** partition assignment, offsets, lag, test report. **Commit:** `feat: implement Kafka producer and consumer fundamentals`.

### 03 — Payment and ledger microservices
**Agent prompt:** Implement payment-service and ledger-service using Spring Boot, PostgreSQL, JPA/Hibernate, Liquibase, Bean Validation and OpenAPI. Implement payment initiation and status retrieval, idempotency keys, unique constraints, explicit states CREATED, PROCESSING, COMPLETED, FAILED, REVERSED and legal state transitions. Design double-entry ledger recording within a local atomic transaction, balancing debit and credit for each currency. Do not implement cross-currency FX settlement without explicit accounting rules. Define asynchronous completion event and ownership. Use synthetic account fixtures. Write unit, database integration and API tests; explain transaction boundaries and compensation.

Example request:

```http
POST /api/v1/payments
Content-Type: application/json
Idempotency-Key: payment-request-001

{"sourceAccountId":"ACC-1001","destinationAccountId":"ACC-1002","amount":"2500.00","currency":"INR"}
```

**Test independently:** valid request returns documented acceptance response (e.g. 202); negative amount, unsupported currency and invalid precision rejected; identical key/payload returns same payment; same key/different payload conflicts; concurrent requests do not violate invariants; failed transaction produces no partial ledger entries; each completed payment has balanced entries; invalid state transition fails. Document whether account balance checks are implemented and their limits.

**Commit:** `feat: implement payment and double-entry ledger services`.

### 04 — Debezium CDC and transactional outbox (priority)
**Agent prompt:** Configure PostgreSQL logical replication and Debezium PostgreSQL source connector. Insert payment and outbox event in the same DB transaction. Route outbox through Debezium Outbox Event Router. Replace any direct business-event publication from milestone 02; retain only isolated demos. Create separate raw CDC lab for INSERT/UPDATE/DELETE, plus MySQL binlog CDC lab. Demonstrate snapshots, streaming, connector offsets, restart, slots/publications, WAL retention, MySQL binlog retention and least-privilege users. Explain delete/tombstone behaviour and snapshot semantics. Add integration tests and connector registration scripts. Define safe outbox retention/cleanup; never delete records before required capture is confirmed.

```sql
SHOW wal_level;
SELECT slot_name, active, restart_lsn FROM pg_replication_slots;
SELECT * FROM pg_stat_replication;
```

```bash
curl http://localhost:8083/connectors
curl http://localhost:8083/connectors/payment-cdc/status
```

**Test independently:** insert/update/delete raw source row; verify operation and keys; rolled-back insert produces no committed change; commit yields outbox event; restart connector and verify resumption; stop Connect and observe retained WAL, then restart; stop Kafka and verify bounded recovery; replay same event and confirm one financial effect once milestone 08 is implemented. Never assume exactly one Kafka record after failure. Use controlled test volumes and cleanup instructions.

**Commit:** `feat: implement Debezium CDC and transactional outbox`.

### 05 — Kafka Connect distributed source/sink (priority)
**Agent prompt:** Configure distributed Connect workers, unique group IDs and persistent internal config/offset/status topics with profile-appropriate replication. Install pinned Debezium and compatible JDBC sink plugins; document license, plugin paths and converter configuration. Replicate selected raw CDC payment data to MySQL reporting with explicit primary-key/upsert/delete semantics. Use appropriate unwrap transformation or a shaped reporting topic; do not assume raw Debezium envelopes fit JDBC sink directly. Demonstrate SMTs, field filters, supported errors/DLQ and connector task distribution. Build safe registration/update/pause/resume/restart/status scripts. Avoid silently dropping financial records.

```bash
curl http://localhost:8083/connector-plugins
curl http://localhost:8083/connectors/reporting-sink/status
curl -X PUT http://localhost:8083/connectors/reporting-sink/pause
curl -X PUT http://localhost:8083/connectors/reporting-sink/resume
```

**Test independently:** source insert/update/delete reflected according to documented sink contract; duplicate delivery remains idempotent; invalid record handled or task fails visibly; database outage/recovery; Connect worker restart; inspect task status and internal offsets. Compare row counts and keys, not only connector RUNNING status. **Commit:** `feat: implement distributed Kafka Connect pipelines`.

### 06 — Schema Registry and Avro (priority)
**Agent prompt:** Define Avro contracts for PaymentCreated, PaymentCompleted, PaymentFailed, LedgerUpdated and RiskDetected. Specify subject naming strategy, serialization and converter compatibility, including how the outbox payload is encoded. Use compatible serializers/deserializers and a documented JSON-to-Avro transition (versioned topics if needed). Demonstrate BACKWARD, FORWARD, FULL and transitive compatibility. Implement CI compatibility checks before registration. Test old/new reader/writer combinations, schema ID resolution and cross-cluster schema migration. Do not assume topic replication copies registry metadata or that independently registered schema IDs match.

```bash
curl http://localhost:8081/subjects
curl http://localhost:8081/config
```

**Test independently:** under backward policy, add compatible field with default (accept), add required field without default (reject), change to incompatible type (reject), deserialize older valid events with newer reader. Verify actual registry compatibility API and CI failure. Test target cluster schema resolution before migration. **Commit:** `feat: add Avro event contracts and schema compatibility checks`.

### 07 — Kafka Streams (priority)
**Agent prompt:** Build risk-streams-service using KStream for payment events, KTable for risk/account reference data. Implement stream-table enrichment, filtering, grouping, time-window aggregation, state stores, repartition/changelog topics, event-time timestamp extraction and grace period. Use stable keys and co-partitioning. Demonstrate RocksDB state restoration and exactly_once_v2 where supported. Document scope and internal topic replication; isolate external side effects. Use TopologyTestDriver plus real broker integration tests. Create risk events and metrics. Use synthetic risk thresholds only: payment > INR 50,000, >5 transactions in 5 minutes, aggregate > INR 100,000 per 5 minutes; separate currencies and document rule semantics, including duplicate handling.

**Test independently:** known payment/reference records join correctly; missing reference handling; same/different keys; window boundaries and late/out-of-order events; currency separation; duplicate-event behaviour; state-store query and restart/restoration; broker-backed transactional processing. **Commit:** `feat: implement stateful Kafka Streams risk processing`.

### 08 — Reliability, concurrency and financial correctness (priority)
**Agent prompt:** Implement ledger idempotency using inbox/processed_events unique event ID and ledger writes in one local DB transaction. Ensure offsets acknowledged only after successful commit. Use conflict-safe insert semantics (avoid swallowing a constraint error that marks the transaction rollback-only). Use JPA @Version for concurrent updates with bounded retry in fresh transactions; distinguish transient vs permanent failures. Implement retry/backoff, DLQ, alerting and controlled replay. Document ordering effects of retry topics and how state transitions guard against out-of-order processing. Provide explicit failpoint to crash after DB commit before offset commit. Explain why producer idempotence does not solve duplicate database effects and why Kafka transactions do not automatically make external DB writes exactly-once.

**Test independently:** same event delivered twice; crash after commit before offset acknowledgement then restart; database outage; optimistic lock conflict; permanent invalid event; DLQ replay after repair; replay of older event; concurrent debit/credit operations. Assert one logical effect per event, balanced ledger, correct status and no offset advance on failed processing except explicitly recovered records. **Commit:** `feat: implement idempotent ledger processing and failure recovery`.

### 09 — Kafka administration and security (priority)
**Agent prompt:** Create three-broker KRaft resilience profile with suitable controller quorum, critical-topic replication factor 3, min.insync.replicas 2 and producer acks=all. Document internal topic replication and single-broker profile differences. Provide admin scripts for topic inspection, consumer lag, offsets, replica health, retention and compaction. Demonstrate leader election, ISR, broker restart, rebalances, partition increases and their ordering implications. Create separate secure profile using TLS, SASL/SCRAM and least-privilege ACLs; local test certs only, no private keys in Git. Explain disk/capacity planning and certificate rotation.

**Test independently:** stop one broker (verify leader/ISR/availability); stop two (verify configured write refusal when ISR/quorum requirements are not met; do not conflate the two); recover brokers and verify replicas; add consumer; inspect lag; increase partitions in disposable topic; reset inactive disposable group; unauthorized producer/consumer rejected; controlled disk-limit simulation. Record commands and metrics. **Commit:** `feat: add Kafka administration security and resilience labs`.

### 10 — MirrorMaker 2 cluster migration (highest priority)
**Agent prompt:** Create two isolated Kafka clusters with distinct IDs/listeners and source/target aliases. Deploy MirrorMaker 2 with MirrorSourceConnector, MirrorCheckpointConnector and MirrorHeartbeatConnector as applicable. Document topic naming policy, replication factor, config/ACL replication limitations, offset-sync location, checkpoints and consumer-group offset translation. Inventory topics, partition counts, schemas, consumers, retention, ACLs and clients. Generate continuous synthetic workload. Design controlled migration: preflight target, verify schemas/deserialization, replicate, fence source writes, drain to explicit per-partition boundary, validate replication and event reconciliation, stop target group before offset sync/translation, validate translated positions, switch clients, verify target operations. Avoid blind offset copying; offsets are partition/cluster-specific. Explicitly address Streams state/changelog migration or rebuild strategy, Connect offsets and registry migration separately. Document rollback and reconciliation of target writes; prevent split-brain and replication loops. Do not claim zero downtime/loss without measurement.

**Test independently:** start with small dataset then target 100,000 synthetic unique events if resources permit. Capture source/target unique IDs, payload hashes, unexpected IDs, duplicates, per-currency ledger totals, translated consumer positions and replication lag. Inject target downtime, network interruption, replication restart, missing topics, schema resolution failure and duplicate delivery. Perform cutover and rollback rehearsals. Record measured cutover duration, RPO/RTO definitions and observations. Pass only when expected unique events match, missing/unexpected events and payload mismatches are zero, duplicate financial effects zero, positions validated, and schemas/health checks pass. Duplicate Kafka records may exist; quantify separately. **Commit:** `feat: implement Kafka migration and controlled cutover with MirrorMaker 2`.

### 11 — Python migration automation (priority)
**Agent prompt:** Create Python package/CLI with supported Kafka and PostgreSQL clients, pinned dependencies and pytest. Implement inventory, preflight, synthetic generator, bounded source/target reads, event ID comparison, canonical decoded payload hashing, per-currency/status reconciliation, duplicate detection and ledger verification. Use partition-specific high-watermark boundaries, deadlines, resumable validation, deterministic canonicalization and explicit reports. Generate timestamped JSON/CSV including configuration, missing/unexpected IDs, mismatches and duplicate business effects. Nonzero exit for validation failure. Default read-only/dry-run; require explicit confirmation and isolated environment for state-changing cutover. Redact credentials. Test both unit and integration cases.

Proposed CLI (implement actual arguments and help):

```bash
python -m bankstream_ops inventory
python -m bankstream_ops preflight
python -m bankstream_ops generate --count 100000
python -m bankstream_ops validate-migration
python -m bankstream_ops reconcile
python -m pytest
```

**Test independently:** matching source/target fixture passes; one missing, one extra, changed payload, duplicate event, duplicate ledger effect and currency mismatch each fail independently; empty/unreadable partition and timeout fail safely; repeat validation gives consistent results for the same boundary. **Commit:** `feat: implement Python migration validation and reconciliation CLI`.

### 12 — Observability and incidents
**Agent prompt:** Configure Actuator, Micrometer, Prometheus, Grafana and Kafka JMX metrics. Use structured JSON logs with event/payment/correlation IDs and topic/partition/offset, but never log credentials or sensitive payloads. Dashboards: throughput, p95/p99 processing latency, lag, errors, rebalances, ISR/under-replicated partitions, connector task status, CDC lag, WAL retention, DLQ growth and replication lag. Avoid high-cardinality event IDs in metric labels. Define alert thresholds/evaluation windows and synthetic service-level objectives; label them as lab defaults. Runbooks for lag, broker outage, CDC stall, schema mismatch, poison records, DB locking, DLQ and migration failure. Optional OpenTelemetry/Datadog configuration with no paid-service dependency.

**Test independently:** generate steady load; stop consumer and observe lag increase; restart and measure recovery; stop connector and observe lag/WAL; inject poison record and inspect DLQ/alert; compare dashboard metrics to known event counts; verify logs trace a single payment across services. Export real dashboard screenshots and alert evidence only after execution. **Commit:** `feat: add streaming observability dashboards and incident runbooks`.

### 13 — Testing and resilience
**Agent prompt:** Consolidate independent unit, integration, contract, API, E2E, concurrency, load and failure tests. Use JUnit/Mockito, Testcontainers, TopologyTestDriver, Karate BDD, pytest, k6 and optional Toxiproxy. Provide commands to run each suite without requiring all profiles. Execute progressively increasing load, record hardware, data size, duration, throughput, latency percentiles, lag, CPU, memory, errors, correctness and recovery. No fake benchmarks. Add timeouts, deterministic fixtures, resource cleanup and test reports.

**Test independently:** execute every case in section 4; test fresh startup, continuous traffic, failure under load, restart and reconciliation. Separate component tests from full-stack tests. Record skipped/blocked cases. **Commit:** `test: add comprehensive streaming and migration resilience suites`.

### 14 — CI/CD and Kubernetes
**Agent prompt:** Create GitHub Actions and equivalent GitLab CI pipeline for checkout, Gradle dependency cache, build, unit/integration tests, schema gate, quality, dependency scan, container build, Trivy scan, SBOM, artifact publication and deployment validation. Pin workflow actions; minimal permissions, no secrets on untrusted PRs, no automatic paid deploys. Use versioned images. Create Kubernetes manifests for Deployments, Services, ConfigMaps, secret references, resources, probes, NetworkPolicies, disruption budgets where appropriate. Use supported Kafka operator for optional local cluster lab; test on kind/minikube first. Design rolling/canary rollout mindful of Kafka consumer groups, schema changes and external side effects. Document post-deploy smoke/reconciliation gate and rollback limits.

**Test independently:** CI passes clean build; deliberately failing unit test/schema check blocks pipeline; scanner results reviewed; local cluster rollout passes readiness; stop pod and verify recovery; inspect deployment status; incompatible configuration fails readiness; rollback compatible release and verify ledger/reconciliation. **Commit:** `ci: implement secure build pipelines and Kubernetes deployment`.

### 15 — GCP laboratory (optional until local completion)
**Agent prompt:** Design cost-aware GCP architecture using GKE, Google Cloud Managed Service for Apache Kafka or justified self-managed alternative, Cloud SQL PostgreSQL, Artifact Registry, IAM/workload identity, private networking and Secret Manager. Verify managed service compatibility with Connect, registry and migration requirements; deploy separate components if needed. Create Terraform modules and fmt/validate/plan checks. Explain quotas, regional availability, projected cost, budget alerts (not hard spending caps), credentials, security, teardown and limitations. Do not apply or provision without explicit permission. Keep all cloud claims separate from local test results.

**Test independently:** `terraform fmt -check`, `terraform init -backend=false`, `terraform validate`; plan with authorised credentials only; if approved for deployment, run connectivity/authentication, smoke and reconciliation tests, then verify teardown and billing resources. **Commit:** `infra: add GCP Terraform deployment and validation laboratory`.

### 16 — GitHub release and portfolio
**Agent prompt:** Audit functionality, security, reproducibility and documentation. Write README with actual startup/teardown commands, architecture, contracts, topics, DB schema, API samples, migration sequence, test suites, results, limitations and troubleshooting. Document ADRs, known risks, runbooks, actual screenshots and reports; create 5-minute demo and interview study notes. Remove secrets, build artifacts, private data and former employer references. Prepare v1.0.0 release notes and fresh-clone verification. Do not push/release without approval. Describe as production-oriented personal lab, not production-certified system.

**Test independently:** clone into clean directory, follow README only, start required profiles, run smoke/E2E/reconciliation tests, stop services. Scan repository and history for secrets; confirm CI, links and evidence. **Commit:** `docs: finalize BankStream portfolio release and engineering evidence`.

## 4. Master test matrix

For every case record: ID, prerequisite profile, command/test class, fixture/seed, expected result, actual result, status, sanitized evidence, cleanup and known limitations. The agent must implement actual test entry points; these IDs are specifications, not existing tests.

| ID | Component | Scenario / acceptance |
|---|---|---|
| KAF-001 | Producer | Publish expected IDs |
| KAF-002 | Producer | Broker unavailable; bounded error/recovery |
| KAF-003 | Consumer | Duplicate event; one business effect (after 08) |
| KAF-004 | Consumer | Rebalance and partition assignment |
| KAF-005 | Consumer | Replay inactive group offsets |
| CDC-001 | Debezium | Initial snapshot verified |
| CDC-002 | Debezium | Insert/update/delete operations |
| CDC-003 | Debezium | Rolled-back transaction not emitted |
| CDC-004 | Debezium | Restart and resume |
| CDC-005 | Debezium | WAL retention during outage and recovery |
| CDC-006 | MySQL | Binlog CDC and restart |
| CON-001 | Connect | Source-to-sink replication |
| CON-002 | Connect | Sink outage and recovery |
| CON-003 | Connect | Invalid record visible and recoverable |
| SCH-001 | Registry | Compatible change accepted |
| SCH-002 | Registry | Incompatible change rejected |
| SCH-003 | Registry | Target deserialization validated |
| STR-001 | Streams | Stream-table join |
| STR-002 | Streams | Window aggregation |
| STR-003 | Streams | Late/out-of-order event |
| STR-004 | Streams | State restoration |
| FIN-001 | Ledger | Duplicate debit prevention |
| FIN-002 | Ledger | Concurrent update |
| FIN-003 | Ledger | Crash after DB commit before offset commit |
| FIN-004 | API | Idempotency key conflict |
| FIN-005 | Ledger | Balanced per-currency entries |
| MIG-001 | MM2 | Topic replication |
| MIG-002 | MM2 | Offset translation |
| MIG-003 | Migration | Controlled cutover |
| MIG-004 | Migration | Interrupted replication |
| MIG-005 | Migration | Rollback without split-brain |
| REC-001 | Python | Missing/unexpected ID detected |
| REC-002 | Python | Payload mismatch detected |
| REC-003 | Python | Duplicate financial effect detected |
| SEC-001 | Kafka | Unauthorized access rejected |
| PERF-001 | Platform | Sustained load measured |
| PERF-002 | Platform | Failure under load measured |
| CI-001 | Pipeline | Failing test/schema gate blocks release |
| E2E-001 | Platform | Payment → outbox → Kafka → ledger/reporting → migration → reconciliation |

## 5. Reusable prompts for every milestone

### Independent code review
> Review the current milestone as a principal engineer responsible for correctness-critical financial streaming. Inspect transaction boundaries, race conditions, offset handling, duplicates, ordering, data loss, resource leaks, insecure configuration and missing failure tests. Give severity, actual file/line, reproducible scenario, impact and proposed fix. Distinguish observed defects from hypotheses. Do not edit until I approve.

### Teach me the actual implementation
> Walk me through the actual code from startup to end-to-end execution. Explain every significant configuration, class, method, dependency and transaction boundary; why we chose it, alternatives and failure consequences. Show commands to inspect the running system. Ask one scenario question at a time and assess my answer. Do not substitute generic theory for repository-specific facts.

### Independent QA
> Act as independent QA/resilience engineer. Design positive, negative, boundary, concurrency, restart and network-failure tests. Provide prerequisites, fixtures, commands, expected and actual results. Execute available tests, preserve evidence, report PASS/FAIL/BLOCKED/SKIPPED. Do not change the system merely to make a test pass; explain root cause first.

### Incident drill
> Simulate a realistic incident only inside the isolated BankStream lab. Choose Kafka/CDC/Connect/DB/schema/migration failure, show real symptoms and metrics without initially revealing root cause. Let me investigate step by step. Evaluate mitigation and recovery validation. Produce timeline, impact, root cause, corrective/preventive actions and evidence. Clean up fault injection afterward.

### Next milestone / resume work
> Read AGENTS.md, this guide, docs/progress.md and current Git status. Confirm preceding milestone's actual test evidence. If blocked, resolve or explain blocker; otherwise propose only the next milestone. Do not regenerate completed work. Stop after tests, teaching notes and proposed commit.

## 6. GitHub workflow

Create the repository yourself or explicitly authorise the agent to create it. Suggested name `bankstream-kafka-platform`; prefer private until secret review and a working baseline. Use repository-scoped credentials, not unrestricted tokens; never paste credentials into agent prompts. Keep main stable. One issue per numbered milestone (titles above), feature branches, small commits and pull requests. Review code before staging; avoid blind `git add .`.

```bash
git init
git branch -M main
git add AGENTS.md README.md .gitignore
git commit -m "docs: initialize BankStream project"
# Only after creating your empty remote and checking its URL:
git remote add origin https://github.com/srihari664/bankstream-kafka-platform.git
git push -u origin main
# Example milestone branch:
git switch -c feature/debezium-cdc
git status
git diff
./gradlew clean check
# Stage reviewed paths only:
git add <reviewed-paths>
git diff --cached
git commit -m "feat: implement Debezium CDC and transactional outbox"
git push -u origin feature/debezium-cdc
```

Open PR with issue reference, implementation summary, tests and actual results, risks, rollback instructions, screenshots if real, and review checklist. Require CI before merge where available. Agent must ask before pushes. Add branch protection where supported. Never commit `.env`, keys, database dumps, credentials, proprietary material or unredacted logs.

**Repository description (use only for features actually implemented):** Production-oriented banking event-streaming and Kafka migration laboratory using Java, Spring Boot, Kafka, Kafka Connect, Debezium CDC, Kafka Streams, Avro, Schema Registry, MirrorMaker 2, PostgreSQL and Python. Demonstrates transactional outbox, idempotent ledger processing, schema evolution, cluster migration, reconciliation, observability and failure testing with synthetic financial data. Kubernetes/GCP extensions documented separately.

**Topics:** apache-kafka, kafka-connect, debezium, cdc, kafka-streams, kafka-migration, mirrormaker2, schema-registry, java, spring-boot, microservices, banking, fintech, gcp, kubernetes, testcontainers, python. Apply only relevant topics for the current implementation.

## 7. Interview learning checklist

Explain with code and observed experiments, not memorised claims.

- Kafka: per-partition ordering; keys; replication/ISR; acks vs idempotence; delivery semantics; commit/replay; consumer groups; lag/rebalance; poll timeouts; retention vs compaction.
- CDC/Connect: PostgreSQL logical decoding and WAL; slots/publications; MySQL binlogs; snapshots vs streaming; workers/connectors/tasks; offsets and internal topics; source vs sink; SMTs; error handling; outbox vs direct dual-write.
- Migration: inventory; MM2 source/checkpoint/heartbeat connectors; offset sync/translation; topic naming; schema IDs and registry migration; live traffic; fencing, draining, cutover, rollback; data validation; RPO/RTO and measurable results; Streams state and Connect offsets.
- Streams/registry: KStream/KTable; joins; co-partitioning; repartition/changelog; state stores and restoration; event-time/windows/grace; EOS scope; Avro compatibility modes; subject strategies; schema evolution.
- Financial correctness: idempotency key; unique event ID/inbox; crash after DB commit; optimistic locking and fresh retry transaction; DLQ replay; double-entry balancing; currency precision; saga/state transitions.
- Operations: broker failure, poison message, lag, stalled CDC, WAL growth, alerting, dashboard interpretation, data reconciliation, performance evidence, CI gates, deployment/rollback, least privilege and cost controls.

**Five-minute demo:** show a synthetic payment API call; committed payment/outbox rows; captured Kafka event and schema; one ledger effect; risk and reporting output; target replication; Python validation; deliberately replay event and show no duplicate ledger effect. Explain measured results and limitations. If migration isn't yet implemented, describe it as planned rather than demoing invented output.

## 8. Suggested learning schedule

Intensive starting plan, not a delivery promise. Actual time depends on machine capacity, compatibility issues and debugging.

| Day | Focus | Hours (estimate) |
|---|---|---:|
| 1 | Foundation and Kafka fundamentals | 5 |
| 2 | Payment and ledger | 6 |
| 3 | CDC and outbox | 6 |
| 4 | Connect and schema registry | 6 |
| 5 | Streams | 6 |
| 6 | Idempotency/retry/DLQ | 5 |
| 7 | Administration | 5 |
| 8–9 | MM2 migration | 12 |
| 10 | Python validation | 5 |
| 11 | Observability | 5 |
| 12 | Resilience and performance | 6 |
| 13 | CI/CD and Kubernetes | 6 |
| 14 | GCP lab | 6 |
| 15 | Documentation and interview | 5 |

Total estimated initial effort: 84 hours. Interview priority: 02, 04–11 (with prerequisite 01 and 03); postpone cloud until local correctness is demonstrated.

## 9. Official references for agent verification

Use these documentation entry points to verify the exact selected version and configuration. Links are starting points, not proof that a specific version combination is compatible.

- Apache Kafka: https://kafka.apache.org/documentation/
- Kafka Streams: https://kafka.apache.org/documentation/streams/
- Spring Kafka: https://docs.spring.io/spring-kafka/reference/
- Debezium PostgreSQL: https://debezium.io/documentation/reference/stable/connectors/postgresql.html
- Debezium MySQL: https://debezium.io/documentation/reference/stable/connectors/mysql.html
- Outbox Event Router: https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html
- Schema compatibility: https://docs.confluent.io/platform/current/schema-registry/fundamentals/schema-evolution.html
- Testcontainers Kafka: https://java.testcontainers.org/modules/kafka/
- GitHub Gradle CI: https://docs.github.com/en/actions/tutorials/build-and-test-code/java-with-gradle
- GCP Kafka: https://docs.cloud.google.com/managed-service-for-apache-kafka/docs
- Kubernetes: https://kubernetes.io/docs/
- k6: https://grafana.com/docs/k6/latest/

## 10. Final delivery gate and progress report template

For each milestone produce:

```markdown
## Milestone NN — Name
Status: PASS / FAIL / BLOCKED / PARTIAL
Design and alternatives:
Files changed:
Pinned versions and official reference links:
Commands executed and exit codes:
Test ID | Expected | Actual | Status | Evidence
Security review:
Failure/recovery exercise:
Known limitations / unresolved findings:
How I can independently reproduce it:
Interview questions and actual code references:
Proposed commit:
Next milestone (awaiting approval):
```

Before v1.0.0, verify all critical acceptance tests, fresh-clone startup, secret scan, real evidence and documentation. Explicitly list any unimplemented, skipped or blocked features. No production-ready claim until real deployment constraints, security review, capacity, backup/restore, disaster recovery, compliance and operational ownership have been validated. The objective is a working, independently reproducible portfolio and learning lab, not a certified banking product.
