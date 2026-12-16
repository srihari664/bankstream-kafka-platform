# Draft Avro schemas

These five schemas contain only a minimal identity/timestamp envelope. They are draft skeletons, not complete event contracts, and are not registered or wired into serializers. Payment amounts, currency, ledger postings, failure details and risk payloads require explicit design and validation before use. UUID logical types are encoded as strings and timestamps as UTC epoch milliseconds. Do not generate or publish production events from these drafts.

Subject naming, JSON-to-Avro migration, outbox serialization, compatibility policies, old/new reader tests and cross-cluster schema ID handling remain open. See the [Avro specification](https://avro.apache.org/docs/1.12.0/specification/) and [Schema Registry evolution guidance](https://docs.confluent.io/platform/current/schema-registry/fundamentals/schema-evolution.html).
