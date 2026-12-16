package com.bankstream.ledger.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

/** Domain shape only; atomic posting and balancing are not implemented. */
public record LedgerEntry(
    UUID id,
    UUID paymentId,
    String accountId,
    EntrySide side,
    BigDecimal amount,
    Currency currency,
    Instant recordedAt) {}
