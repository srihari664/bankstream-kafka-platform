package com.bankstream.payment.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PaymentStatusTest {
  @Test
  void exposesSpecifiedStates() {
    assertEquals(5, PaymentStatus.values().length);
    assertEquals(PaymentStatus.CREATED, PaymentStatus.valueOf("CREATED"));
  }
}
