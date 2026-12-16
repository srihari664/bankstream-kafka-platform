package com.bankstream.lab.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SyntheticPaymentEventTest {
  @Test
  void retainsSyntheticValuesWithoutFloatingPointConversion() {
    var amount = new BigDecimal("2500.00");
    var event =
        new SyntheticPaymentEvent(
            UUID.fromString("00000000-0000-0000-0000-000000000001"),
            UUID.fromString("00000000-0000-0000-0000-000000000002"),
            Instant.parse("2026-01-01T00:00:00Z"),
            "account-001",
            amount,
            Currency.getInstance("INR"));
    assertEquals(amount, event.amount());
    assertEquals("INR", event.currency().getCurrencyCode());
  }
}
