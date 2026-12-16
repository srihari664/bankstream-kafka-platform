# Kafka Connect pipeline skeleton

Status: planned; no reporting connector is installed or registered by this directory. The running foundation worker and its internal topics are configured separately in `../docker/compose.yaml`.

`connectors/reporting-sink.template.json` illustrates a potential Debezium JDBC sink shape but is deliberately incomplete and must not be registered. Plugin availability, JDBC driver and license, converters, source topic shape, target table mapping, keys, deletion semantics, error handling and credentials must be verified before use. `delete.enabled=false` is only a placeholder decision, not a completed reporting contract. Do not silently discard financial records. See the [Debezium 3.2 JDBC sink documentation](https://debezium.io/documentation/reference/3.2/connectors/jdbc.html).

Read-only inspection, when the local Connect profile is running:

```powershell
.\infrastructure\kafka-connect\scripts\inspect.ps1 -View worker
.\infrastructure\kafka-connect\scripts\inspect.ps1 -View plugins
.\infrastructure\kafka-connect\scripts\inspect.ps1 -View connectors
```

The script cannot create, update, pause, resume or delete connectors. Safe mutation tooling and integration tests remain future work; track them in `../../docs/progress.md`.
