package com.bankstream.payment.outbox;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OutboxEventTest {
  @Test
  void retainsEventAndCorrelationIdentifiers() {
    var eventId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    var correlationId = UUID.fromString("00000000-0000-0000-0000-000000000002");
    var event =
        new OutboxEvent(
            eventId,
            correlationId,
            "payment",
            "payment-001",
            "PaymentCreated",
            "{}",
            Instant.parse("2026-01-01T00:00:00Z"));
    assertEquals(eventId, event.id());
    assertEquals(correlationId, event.correlationId());
  }
}
