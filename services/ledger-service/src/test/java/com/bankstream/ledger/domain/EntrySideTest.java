package com.bankstream.ledger.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EntrySideTest {
  @Test
  void exposesBothLedgerSides() {
    assertEquals(2, EntrySide.values().length);
    assertEquals(EntrySide.DEBIT, EntrySide.valueOf("DEBIT"));
    assertEquals(EntrySide.CREDIT, EntrySide.valueOf("CREDIT"));
  }
}
