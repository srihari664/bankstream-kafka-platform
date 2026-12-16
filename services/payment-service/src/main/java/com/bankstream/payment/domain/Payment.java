package com.bankstream.payment.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

/** Domain shape only; validation, persistence and state transitions are not implemented. */
public record Payment(
    UUID id,
    UUID correlationId,
    String sourceAccountId,
    String destinationAccountId,
    BigDecimal amount,
    Currency currency,
    PaymentStatus status,
    Instant createdAt) {}
