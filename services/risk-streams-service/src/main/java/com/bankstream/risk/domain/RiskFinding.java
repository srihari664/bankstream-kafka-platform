package com.bankstream.risk.domain;

import java.time.Instant;
import java.util.UUID;

/** Planned synthetic risk result; it is not produced by a Kafka Streams topology yet. */
public record RiskFinding(
    UUID eventId, UUID correlationId, UUID paymentId, RiskRule rule, Instant detectedAt) {}
