# BankStream milestone tracker

The complete requirements and master test matrix are in `../BANKSTREAM_AGENT_BUILD_GUIDE.md`. Maven replaces Gradle throughout. Update this tracker after each completed step, including actual evidence and blockers; never treat skipped or blocked tests as passing.

## Setup
- [x] Create requested project directory structure.
- [x] Copy guide and add agent instructions with Maven override.
- [x] Create milestone tracker.
- [x] Inspect OS, JDK, Maven, Docker/Compose, Git, Python, memory and disk without exposing secrets.
- [ ] Verify and explain compatible versions with official evidence before milestone 01.

## Completion gate for every milestone
- [ ] Explain design, alternatives, files, risks and test plan before work.
- [ ] Record actual commands, exit codes, expected and actual results, and sanitized evidence; distinguish PASS, FAIL, BLOCKED and SKIPPED.
- [ ] Review security and failure recovery; record limitations, independent reproduction steps and teaching notes.
- [ ] Update README and this tracker, propose a commit and stop for review. No commit, remote, push, release, paid service or cloud provisioning without explicit permission.

## Skeleton-first structure pass

- [x] Add an isolated Maven module and design notes for the milestone 02 lab; Maven reactor validation passed.
- [x] Add clearly labelled purpose/status README files to existing service, shared, infrastructure, automation, observability, testing, documentation and CI directories so their intended placement is visible and retained by Git.
- [ ] Implement and validate the actual milestone features below. Directory README files are organizational skeletons only; they are not code, functional implementations or completed acceptance tests. Existing milestone checklist items remain unchanged.

## Current milestone overview

Status key: DONE = acceptance gate passed; IN PROGRESS = some work completed but gate not passed; NOT STARTED = milestone implementation has not begun. BLOCKED describes a specific unresolved task, not a passed result. Historical evidence below is chronological and can be superseded by later entries.

| Milestone | Status | Next work |
|---|---|---|
| 01 Foundation | IN PROGRESS | Finish compatibility evidence, profile restart checks, fresh-clone and acceptance checks. |
| 02 Kafka fundamentals | IN PROGRESS (skeleton) | Isolated lab module/design added; producer/consumer, topic configuration and delivery/replay tests remain pending. |
| 03 Payment and ledger | IN PROGRESS (skeleton) | Domain shapes and migration locations added; APIs, persistence, state transitions, idempotency and balanced posting remain unimplemented. |
| 04 CDC and outbox | IN PROGRESS (skeleton) | Outbox record and incomplete connector template added; atomic writes, replication and recovery remain pending. |
| 05 Kafka Connect pipelines | IN PROGRESS (skeleton) | Sink template and read-only inspection added; JDBC sink plugin discovered, but pipeline and recovery remain unverified. |
| 06 Schema Registry and Avro | IN PROGRESS (skeleton) | Five draft envelope schemas added; business payloads, Avro validation and compatibility gates remain pending. |
| 07 Kafka Streams | IN PROGRESS (skeleton) | Risk-domain types and basic test added; topology, windows and restoration remain pending. |
| 08 Reliability and financial correctness | NOT STARTED | Inbox, idempotency, retries, DLQ and crash tests. |
| 09 Administration and security | NOT STARTED | Three-broker resilience, TLS/SASL/ACL and failure drills. |
| 10 MirrorMaker 2 migration | NOT STARTED | Two-cluster replication, fenced cutover, reconciliation and rollback. |
| 11 Python automation | NOT STARTED | Inventory, bounded validation and reconciliation CLI. |
| 12 Observability and incidents | NOT STARTED | Metrics, dashboards, alerts and runbooks. |
| 13 Testing and resilience | NOT STARTED | Comprehensive suites and measured load/failure tests. |
| 14 CI/CD and Kubernetes | NOT STARTED | Secure Maven pipelines and local Kubernetes deployment. |
| 15 GCP laboratory | NOT STARTED (optional) | Cost-aware design and Terraform; no provisioning without permission. |
| 16 Release and portfolio | NOT STARTED | Audit, fresh-clone verification and release documentation. |

No numbered milestone has passed its full acceptance gate. The Connect/Registry services and empty Maven modules are foundation work, not completion of later milestones. Dependencies are sequential except optional milestone 15. Check off work only when completed and supported by evidence.

## 01 — Foundation

Status: IN PROGRESS (PARTIAL); no full acceptance gate passed.

Completed and verified:
- [x] Maven reactor, Java 21, Spring Boot parent, JUnit, JaCoCo configuration, Checkstyle and Spotless; installed-Maven `clean verify` passed one unit and one packaging smoke test. JaCoCo reporting on production code remains unverified.
- [x] Kafka KRaft, PostgreSQL and MySQL dev services passed initial health, database/Kafka smoke and restart-readiness checks.
- [x] Connect and Registry started healthy; basic REST, plugin discovery and internal-topic listing passed. No connector or business data flow was tested.
- [x] Private GitHub repository created; partial foundation commit `c037a3d` pushed. Later changes are not necessarily committed.

Still open:
- [x] Verify Maven wrapper Windows bootstrap and wrapper-based offline build in this workspace; earlier transient rename failure root cause remains unknown.
- [ ] Validate wrapper and full setup from a fresh clone.
- [ ] Complete image/worker compatibility review, profile-specific operations, port/resource/storage and security documentation; assess low C: disk capacity.
- [ ] Complete foundation acceptance tests, including independently reproducible startup, broker metadata, database connectivity, restart, failure evidence and actual test reports. Do not treat packaging smoke as external integration testing.
- [ ] Review remaining optional UI requirement and milestone completion gate; stop for review before milestone 02.
- [ ] Document officially verified, compatible pinned versions in `docs/adr/0001-versions.md`.
- [ ] Create Maven multi-module foundation, wrapper, dependency management, JUnit, JaCoCo, formatting and separate integration tests.
- [ ] Configure Compose profiles, health checks, Kafka KRaft, PostgreSQL, MySQL, Connect, registry and optional UI; document ports, listeners, volumes, resources and credentials.
- [ ] Provide start, stop, status and smoke scripts; implement no business logic.
- [ ] Test prerequisites, Maven projects and clean build, Compose configuration and dev startup, broker metadata, database connectivity, readiness, clean restart and fresh-clone instructions.
- [ ] Complete milestone gate.

## 02 — Kafka fundamentals

Status: IN PROGRESS (skeleton only). User requested a skeleton-first pass across milestones; full verification and acceptance gates remain open. The isolated `labs/kafka-fundamentals` Maven module includes a synthetic event record, intentionally non-operational producer/consumer entry points, configuration notes and an event unit test. No Kafka producer, consumer, topic setup or broker-backed test exists yet. `build.ps1 -o -pl labs/kafka-fundamentals -am test` exited 0 with one unit test passed; this does not verify Kafka behavior. `build.ps1 -o validate` exited 0 and included all seven reactor projects, including the new module. This validates the Maven structure and configured checks only, not Kafka behavior. The checklist below is preserved and remains unchecked until implemented and verified.
- [ ] Build isolated synthetic JSON PaymentEvent producer/consumer and configure topics, producer reliability and consumer groups/offsets.
- [ ] Demonstrate ordering, group distribution, rebalance, replay, duplicates and delivery guarantees.
- [ ] Test 100 known IDs, key mapping, lag/restart, replay and broker failure with JUnit and Kafka Testcontainers.
- [ ] Complete milestone gate.

## 03 — Payment and ledger microservices

Status: IN PROGRESS (skeleton only). Added payment and ledger domain records/enums, planned Liquibase directories and basic enum tests. No application entry points, HTTP APIs, validation, database schema, transitions, idempotency or ledger posting are implemented. The first test invocation exited 1 because PowerShell split the unquoted module list; rerunning `build.ps1 -o -pl 'services/payment-service,services/ledger-service' -am test` exited 0 with one basic unit test in each module. This is not financial correctness or integration evidence. Existing checklist items remain open.
- [ ] Build services, PostgreSQL migrations, validation, OpenAPI and synthetic fixtures.
- [ ] Implement payment idempotency, state transitions, asynchronous completion and locally atomic balanced double-entry ledger; document balance limits and compensation.
- [ ] Test validation, currency precision, key conflicts, concurrency, rollback, balance and invalid transitions.
- [ ] Complete milestone gate.

## 04 — Debezium CDC and transactional outbox

Status: IN PROGRESS (skeleton only). Added a non-persisted `OutboxEvent` domain shape, unit test and explicitly incomplete PostgreSQL connector template with placeholders; no connector was registered and no database or replication settings were changed. The template parses as JSON but is not validated for registration. `build.ps1 -o -pl services/payment-service -am test` exited 0 with two unit tests passed; this does not demonstrate atomic writes, CDC or delivery. Database migrations, field mapping, logical replication, credentials, connector registration and all acceptance checks remain open.
- [ ] Configure logical replication, Debezium, atomic payment/outbox writes and Outbox Event Router; isolate the earlier demo.
- [ ] Add PostgreSQL raw CDC and MySQL binlog labs, safe registration/retention, least privilege and snapshot, offset, WAL and tombstone documentation.
- [ ] Test insert/update/delete, rollback, committed events, connector/Kafka outages and restart; verify one financial effect after milestone 08.
- [ ] Complete milestone gate.

## 05 — Kafka Connect distributed source/sink

Status: IN PROGRESS (skeleton only). Added a deliberately incomplete Debezium JDBC reporting-sink template and read-only worker/plugin/connector inspection script under `infrastructure/kafka-connect`. JSON parsing passed; `inspect.ps1 -View plugins` and `-View connectors` exited 0 against the local worker. Plugin discovery reported `io.debezium.connector.jdbc.JdbcSinkConnector` version 3.2.4.Final and no registered connectors. Driver availability, connector validation, MySQL writes, keys, deletes, converters and recovery are unverified. No connector was registered and all existing milestone checklist items remain open.
- [ ] Configure distributed workers, persistent internal topics, pinned plugins and converters; document plugin licenses.
- [ ] Implement MySQL reporting sink with explicit transformation, keys, upsert/delete and visible errors; provide safe connector operations.
- [ ] Test replication, duplicates, invalid records, database outage, restart, offsets and row/key reconciliation.
- [ ] Complete milestone gate.

## 06 — Schema Registry and Avro

Status: IN PROGRESS (draft skeleton only). Added five minimal Avro JSON schema files containing identity and timestamp fields. All five parsed as JSON and had the expected draft shape; Avro parsing, registry registration, compatibility and serialization were not tested. Business payloads, subject strategy, outbox encoding and migration remain open; the checklist below is unchanged.
- [ ] Define required event contracts, subject strategy, serialization, outbox encoding and JSON-to-Avro migration.
- [ ] Demonstrate compatibility modes and add CI compatibility checks.
- [ ] Test schema evolution, reader/writer combinations, registry API, schema IDs and cross-cluster resolution.
- [ ] Complete milestone gate.

## 07 — Kafka Streams

Status: IN PROGRESS (skeleton only). Added risk rule identifiers and finding record, plus a basic enum test. `build.ps1 -o -pl services/risk-streams-service -am test` exited 0 with one unit test passed. There is no Kafka Streams topology, application, detection logic, event-time window or state store; all existing checklist items remain open.
- [ ] Build synthetic risk topology with stream-table enrichment, grouping, windows, event time, grace, stable keys and currency separation.
- [ ] Configure state stores, restoration and supported exactly-once processing; document side-effect and duplicate boundaries.
- [ ] Test joins, missing references, window boundaries, lateness, duplicates, restoration and broker-backed transactions.
- [ ] Complete milestone gate.

## 08 — Reliability, concurrency and financial correctness
- [ ] Implement transactional inbox/idempotent ledger processing and acknowledge offsets only after database commit.
- [ ] Add conflict-safe inserts, optimistic locking, bounded retry, DLQ, alerting, replay and crash failpoint; document ordering and guarantee boundaries.
- [ ] Test duplicates, crash/restart, outage, lock conflict, invalid events, DLQ replay, old events and concurrency; assert financial and offset invariants.
- [ ] Complete milestone gate.

## 09 — Kafka administration and security
- [ ] Add three-broker resilience profile, replication/ISR requirements and administration scripts.
- [ ] Add separate TLS/SASL/SCRAM/ACL lab without committing private keys; document capacity, rotation and ordering implications.
- [ ] Test broker/quorum failure, recovery, ISR, lag, group changes, partition increases, unauthorized access and controlled disk limits.
- [ ] Complete milestone gate.

## 10 — MirrorMaker 2 cluster migration
- [ ] Configure isolated clusters and applicable source, checkpoint and heartbeat connectors; document naming, ACL/config limits and offset translation.
- [ ] Inventory migration dependencies and generate continuous synthetic workload.
- [ ] Design and rehearse fenced cutover, partition boundaries, translated positions, validation and rollback; address Streams, Connect, registry and split-brain.
- [ ] Test replication, failures, schema resolution, duplicates, cutover and rollback; compare IDs, hashes, positions and financial totals; record measured RPO/RTO.
- [ ] Complete milestone gate.

## 11 — Python migration automation
- [ ] Build pinned CLI for inventory, preflight, generation, bounded reads, canonical hashes, duplicate detection and reconciliation.
- [ ] Add boundaries, deadlines, resumability, JSON/CSV reports, redaction and read-only defaults; require explicit confirmation for isolated state changes.
- [ ] Test matching and missing/extra/changed/duplicate/currency fixtures, unreadable partitions, timeouts and repeatability.
- [ ] Complete milestone gate.

## 12 — Observability and incidents
- [ ] Configure metrics, redacted structured logs, dashboards, synthetic SLOs and alert thresholds.
- [ ] Write incident runbooks for lag, outages, CDC/WAL, schemas, poison records, locking, DLQ and migration.
- [ ] Exercise load, outages, poison records, alerts, metrics and payment tracing; record real evidence only.
- [ ] Complete milestone gate.

## 13 — Testing and resilience
- [ ] Consolidate unit, integration, contract, API, end-to-end, concurrency, load and failure suites with isolated commands and cleanup.
- [ ] Execute applicable master test matrix cases with deterministic fixtures and expected/actual evidence.
- [ ] Measure load and recovery with hardware, throughput, latency, lag, resource use, correctness and limitations; do not fabricate results.
- [ ] Complete milestone gate.

## 14 — CI/CD and Kubernetes
- [ ] Create pinned, least-privilege GitHub and GitLab Maven pipelines with schema gates, scans, SBOM, artifact and deployment validation.
- [ ] Add Kubernetes manifests, resource/probe/network controls and optional supported Kafka operator lab.
- [ ] Test pipeline failure gates, scans, local rollout, readiness, pod recovery and compatible rollback/reconciliation.
- [ ] Complete milestone gate.

## 15 — GCP laboratory (optional)
- [ ] Design cost-aware architecture; verify compatibility and document budgets, IAM, networking, costs and teardown.
- [ ] Implement Terraform and run formatting, initialization and validation; plan only with authorized credentials.
- [ ] Only if explicitly approved, deploy, test and verify teardown and billing resources.
- [ ] Complete milestone gate.

## 16 — GitHub release and portfolio
- [ ] Audit functionality, security, reproducibility, documentation and history for secrets or proprietary material.
- [ ] Complete README, architecture, contracts, topics, schemas, runbooks, evidence, limitations, demo, interview notes and release notes.
- [ ] Verify fresh-clone startup, tests, reconciliation and teardown; check CI and links.
- [ ] Obtain explicit permission before push or release; do not claim production certification.
- [ ] Complete milestone gate.

## Evidence and findings
- 2026-12-16: Project structure, copied guide, instructions and tracker created. No build, infrastructure or milestone acceptance tests have been run.
- 2026-12-16: Environment inspection: Windows; Java 21.0.5; Maven 3.9.9; Docker 29.7.2, Compose 5.5.1 and server 29.7.2; Git 2.47.1; Python 3.13.1; approximately 15.9 GiB RAM and 290 GiB free on D:. Tools are installed on C: and are used read-only. The target is not a Git repository; `git status --short --branch` returned exit code 128 (not a repository). No hooks were changed.
- Milestone 01 status: BLOCKED pending confirmation that Docker Desktop image/volume storage and any temporary/cache paths can be kept inside the requested project directory. Docker reports Linux root `/var/lib/docker`, which does not establish its Windows backing-file location. No images were pulled or containers started. A Docker Desktop storage relocation would affect other projects and must not be made implicitly.
- Initial design: Maven reactor with project-local repository and temporary directories, JUnit, JaCoCo, formatting and separate integration tests; Compose with isolated profiles and localhost ports. Alternative: host-installed Maven versus wrapper; either still requires project-local cache/temp configuration. Risks: downloads, Docker backing storage, service compatibility and available resources. Planned validation: Maven reactor/build/unit/integration commands and Compose config/start/health/restart checks, only after storage is verified. Actual commands and status must be recorded when run.
- Official Spring Boot documentation lists 3.5.16 as a stable 3.x release: https://docs.spring.io/spring-boot/system-requirements.html. This does not establish support status or full Kafka/Connect/Registry compatibility; version selection remains open.
- Open: complete compatibility verification, project-local storage controls, milestone 01 implementation and acceptance tests. Empty directories are not preserved by Git without tracked content.
- 2026-12-16: Milestone 01 PARTIAL. Created Maven reactor for five service/shared modules, Java 21 JUnit smoke test, project-local Windows build launcher, `.gitignore`, partial version ADR and README. Boot 3.5.16, JaCoCo 0.8.13; no business logic. Maven wrapper, formatting, actual integration tests, Compose, scripts and full version compatibility are still outstanding, so the milestone checkboxes remain open.
- Build evidence: initial `build.ps1 clean verify` failed before Maven because `$home` conflicted with PowerShell's read-only variable; renamed it. Subsequent online run exceeded the tool's 30-second limit while downloading; an immediate offline attempt failed with missing plugin artifacts (exit 1). A later online run logged BUILD SUCCESS. Final `build.ps1 -o clean verify` exited 0: six reactor projects built, one JUnit test passed, zero failures/errors/skips. Failsafe reported no integration tests; JaCoCo has no production classes to report. Full reports and cache are under `.local` and module `target` directories; no container tests were run.
- Storage limitation: `build.ps1` redirects Maven repository, JVM home and temp to `.local` under the project. Existing Java/Maven installations and global system configuration are outside the project; the script cannot guarantee that Windows or third-party software never writes elsewhere. Docker Desktop storage remains unverified. No Docker storage setting or Git hook was changed.
- 2026-12-16: Added Maven Checkstyle Plugin 3.6.0 with a limited whitespace/import policy and a Failsafe packaging integration smoke test. `build.ps1 -o clean verify` exited 0: Checkstyle reported zero violations; one unit test and one packaging integration test passed with zero failures, errors or skips. This test verifies the built JAR, not external service integration. Reports are in `shared/event-contracts/target/surefire-reports` and `shared/event-contracts/target/failsafe-reports`. Checkstyle is not an automatic formatter; the wrapper and formatter remain outstanding.
- 2026-12-16: Docker backing disk found at `C:\Users\Admin\AppData\Local\Docker\wsl\disk\docker_data.vhdx`; running images would conflict with the strict project-only storage requirement. No settings, images or containers changed. Relocation affects shared Docker data and is not performed implicitly.
- Added Maven wrapper 3.3.4 / Maven 3.9.9 with pinned SHA-256; the distribution SHA-512 matches Apache's published archive checksum. Windows wrapper bootstrap failed twice with access denied when renaming the extracted temporary directory; wrapper remains BLOCKED and build.ps1 uses installed Maven. No system permissions or hooks were changed.
- Added Spotless 2.43.0 and Google Java Format 1.22.0. `build.ps1 spotless:apply` reported BUILD SUCCESS; `build.ps1 -o clean verify` exited 0 with Checkstyle clean, one unit test and one packaging smoke integration test passed. Service integration and JaCoCo coverage remain untested.
- 2026-12-16: User permitted use of existing Docker storage on C:. Added pinned Kafka 3.9.1 KRaft, PostgreSQL 17.5 and MySQL 8.4.5 dev profile with localhost ports, persistent named volumes and health checks, plus PowerShell start/stop/status/smoke commands. Connect/Registry and UI remain unimplemented; image compatibility is only partially documented.
- Evidence: Compose `up -d --wait --wait-timeout 240` eventually reported all three services healthy after image download. The first smoke attempt found a MySQL command quoting error; corrected it. `lab.ps1 smoke` then exited 0: Kafka topic listing returned successfully and both SQL queries returned 1. `docker compose restart` exited 0 and a subsequent `up -d --wait --wait-timeout 120` exited 0 with all three healthy. This verifies readiness after restart, not persisted business data or a fresh clone. Containers are left running for inspection; `lab.ps1 stop` preserves volumes. Earlier foreground invocations timed out due to the tool's 30-second limit; background logs are under `.local`.
- 2026-12-16: Debezium 3.2 documentation lists Kafka Connect 3.1+, PostgreSQL 17 and MySQL 8.4 as tested; Confluent 7.9 is mapped to Kafka 3.9. Added optional localhost-only Connect and Registry services. Compose configuration exited 0; startup exited 1 because the Debezium 3.2.7.Final image tag was not found. Quay's API confirmed an active 3.2 image; pinned its immutable manifest digest instead, with exact patch version still unverified. Registry is pinned to 7.9.4; startup and interoperability remain unverified. A second startup began pulling images, but after task resumption Docker Desktop's Linux engine was unavailable and the log ended during download without a recorded exit code. The current state of containers and images cannot be verified; API, plugin and health tests are BLOCKED until Docker is available. Wrapper bootstrap, fresh-clone verification and fuller failure tests remain open. No later milestone work.
- Git publication: initial GitHub authentication failed; after credentials were refreshed, private repository `srihari664/bankstream-kafka-platform` was created and partial foundation commit `c037a3d` was pushed to main. Skeleton commits `895953b` and `ef1b86f` were subsequently pushed; `ef1b86f` contains the milestone 04–07 skeletons.
- Next foundation step: `docker version` and Compose `ps -a` returned exit 1 because Docker Desktop's Linux engine named pipe was unavailable; a subsequent Docker version check also exited 1. Connect/Registry runtime verification is BLOCKED until Docker Desktop is started. Current container state is unknown.
- Wrapper investigation started: inspected `mvnw.cmd` installation and rename logic. A simple directory rename probe under `.local/rename-probe` passed; this does not reproduce or resolve the wrapper's earlier extracted-distribution rename failure. Wrapper remains BLOCKED pending a targeted reproduction and verified fix.
- Profile operations: `lab.ps1` now accepts `-Profile connect`, checks both REST endpoints during smoke, and includes both profiles on non-destructive stop. `lab.ps1 smoke -Profile connect` exited 0 against the running five-service lab. Stop/start behavior after this script change has not yet been retested.
- Wrapper retry: a fresh project-local `MAVEN_USER_HOME` bootstrapped Maven 3.9.9 with exit 0; `build.ps1` now uses `mvnw.cmd`. `build.ps1 -o clean verify` exited 0 with all six reactor modules successful. The earlier rename failure did not reproduce; its cause is unknown. Fresh-clone verification remains open.
- Docker/Connect verification: `docker compose --profile dev --profile connect up -d --wait --wait-timeout 240` completed with exit 0. Kafka, PostgreSQL, MySQL, Connect and Schema Registry reported healthy. Connect REST reported worker Kafka version 4.0.0; PostgreSQL and MySQL Debezium plugins reported 3.2.4.Final. `curl.exe` to `/connectors` and Registry `/subjects` both returned `[]` and exit 0. Kafka topic listing returned exit 0 and showed `_schemas` plus the three Connect internal topics. No connector was registered and no CDC or schema serialization was tested. Logs are in `.local/connect-resume*.log`. C: free space was approximately 5.3 GiB after image pulls; monitor capacity before further downloads.
