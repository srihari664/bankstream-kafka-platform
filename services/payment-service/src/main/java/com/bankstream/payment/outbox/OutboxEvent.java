package com.bankstream.payment.outbox;

import java.time.Instant;
import java.util.UUID;

/** Planned outbox shape; this record is not persisted or published. */
public record OutboxEvent(
    UUID id,
    UUID correlationId,
    String aggregateType,
    String aggregateId,
    String eventType,
    String jsonPayload,
    Instant occurredAt) {}
