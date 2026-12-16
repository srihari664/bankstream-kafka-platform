package com.bankstream.lab.kafka;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

/** Synthetic event for the isolated Kafka lab, not a production payment contract. */
public record SyntheticPaymentEvent(
    UUID eventId,
    UUID correlationId,
    Instant occurredAt,
    String accountKey,
    BigDecimal amount,
    Currency currency) {}
