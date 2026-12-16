# BankStream Kafka Platform

A personal, production-oriented streaming laboratory using synthetic financial data. This is an incomplete foundation, not a production-certified banking system. Read `BANKSTREAM_AGENT_BUILD_GUIDE.md`, `AGENTS.md` and `docs/progress.md` before continuing.

## Current status

Milestone 01 is in progress. The Maven reactor contains empty service and shared modules; it does not yet implement payment processing. A single-broker local development profile is available. An optional Connect and Schema Registry profile is configured but its image startup and interoperability have not yet been verified.

## Windows build

Prerequisites: JDK 21 and Maven 3.9.9 on PATH. From the repository root in PowerShell, run:

```powershell
.\build.ps1 clean verify
```

The script directs Maven's local repository, JVM home and temporary files to `.local` inside this project. Maven and Java themselves remain installed outside the project. Build output goes into each module's `target` directory. Checkstyle enforces the small policy in `checkstyle.xml`; Spotless checks Java formatting during validation and `./build.ps1 spotless:apply` applies it. Surefire runs unit tests and Failsafe runs `*IT` tests during `verify`. The current integration smoke test checks the packaged artifact, not Kafka or databases. The JaCoCo report is generated only for modules with executable production classes. The Maven wrapper files are present but the Windows wrapper bootstrap is currently blocked by a temporary-directory rename permission error; `build.ps1` uses installed Maven. Fresh-clone verification is not yet provided. Docker Desktop's backing disk is on C: and is used with the user's permission.

## Local development infrastructure

From the repository root in PowerShell:

```powershell
.\infrastructure\docker\lab.ps1 start
.\infrastructure\docker\lab.ps1 status
.\infrastructure\docker\lab.ps1 smoke
.\infrastructure\docker\lab.ps1 stop
```

Start waits for health checks. Stop removes the lab containers and network but preserves named volumes. The profile uses approximately 3–5 GB RAM and several GB of Docker disk space depending on image layers and data; these are planning estimates, not measured limits. The broker listens on `localhost:19092` from the host and `kafka:29092` within Compose; PostgreSQL uses `localhost:15432`, and MySQL uses `localhost:13306`. Kafka is single-node plaintext with replication factor one. The database credentials in Compose are public synthetic lab defaults, not secrets or production settings. Do not expose these services to untrusted networks. Named volumes and image layers use Docker Desktop's existing storage on C:. Containers start independently and health checks report readiness; the smoke script tests Kafka topic listing and database queries.

To remove lab data permanently, first verify the project and volumes, then explicitly run `docker compose -f infrastructure/docker/compose.yaml --profile dev down --volumes`; this destroys all three BankStream named volumes. Normal `stop` does not delete data. No Connect, registry, schema, business workflow, or production reliability is implied.

