# BankStream Kafka Platform

A personal, production-oriented streaming laboratory using synthetic financial data. This is an incomplete foundation, not a production-certified banking system. Read `BANKSTREAM_AGENT_BUILD_GUIDE.md`, `AGENTS.md` and `docs/progress.md` before continuing.

## Current status

Milestone 01 is in progress. The Maven reactor contains empty service and shared modules; it does not yet implement payment processing. A single-broker local development profile is available. An optional Connect and Schema Registry profile has passed startup, health and basic REST checks; connector data flow and serialization are not yet verified.

## Project skeleton

The repository is organized into `services`, `shared`, `labs`, `infrastructure`, `automation`, `observability`, `tests`, and `docs`. Each planned component directory contains a short README explaining its intended responsibility. These files preserve the structure in Git but do not indicate that the corresponding feature is implemented. Track actual implementation and evidence in `docs/progress.md`.

## Windows build

Prerequisite: JDK 21 on PATH. The Maven wrapper downloads Maven 3.9.9 on first use. From the repository root in PowerShell, run:

```powershell
.\build.ps1 clean verify
```

The script directs Maven's local repository, wrapper distribution, JVM home and temporary files to `.local` inside this project. Java remains installed outside the project. Build output goes into each module's `target` directory. Checkstyle enforces the small policy in `checkstyle.xml`; Spotless checks Java formatting during validation and `./build.ps1 spotless:apply` applies it. Surefire runs unit tests and Failsafe runs `*IT` tests during `verify`. The current integration smoke test checks the packaged artifact, not Kafka or databases. The JaCoCo report is generated only for modules with executable production classes. The Windows wrapper successfully bootstrapped and built in this workspace; an earlier temporary-directory rename failure was not reproduced, and fresh-clone verification remains pending. Docker Desktop's backing disk is on C: and is used with the user's permission.

## Local development infrastructure

From the repository root in PowerShell:

```powershell
.\infrastructure\docker\lab.ps1 start
.\infrastructure\docker\lab.ps1 status
.\infrastructure\docker\lab.ps1 smoke
# Optional Connect and Schema Registry with the dev profile:
.\infrastructure\docker\lab.ps1 start -Profile connect
.\infrastructure\docker\lab.ps1 status -Profile connect
.\infrastructure\docker\lab.ps1 smoke -Profile connect
# Stop both profiles without deleting named volumes:
.\infrastructure\docker\lab.ps1 stop
```

Start waits for health checks. Stop removes the lab containers and network but preserves named volumes. The profile uses approximately 3–5 GB RAM and several GB of Docker disk space depending on image layers and data; these are planning estimates, not measured limits. The broker listens on `localhost:19092` from the host and `kafka:29092` within Compose; PostgreSQL uses `localhost:15432`, and MySQL uses `localhost:13306`. Kafka is single-node plaintext with replication factor one. The database credentials in Compose are public synthetic lab defaults, not secrets or production settings. Do not expose these services to untrusted networks. Named volumes and image layers use Docker Desktop's existing storage on C:. Containers start independently and health checks report readiness; the smoke script tests Kafka topic listing and database queries.

To remove lab data permanently, first verify the project and volumes, then explicitly run `docker compose -f infrastructure/docker/compose.yaml --profile dev down --volumes`; this destroys all three BankStream named volumes. Normal `stop` does not delete data. Connect and Registry have only basic startup and REST checks; no connector data flow, schema compatibility, business workflow, or production reliability is implied.

