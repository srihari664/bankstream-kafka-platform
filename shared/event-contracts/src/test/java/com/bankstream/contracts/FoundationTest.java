package com.bankstream.contracts;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FoundationTest {
  @Test
  void runsOnJava21OrLater() {
    assertTrue(Runtime.version().feature() >= 21);
  }
}
