package com.bankstream.risk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RiskRuleTest {
  @Test
  void exposesThreeIllustrativeRules() {
    assertEquals(3, RiskRule.values().length);
    assertEquals(RiskRule.LARGE_PAYMENT, RiskRule.valueOf("LARGE_PAYMENT"));
  }
}
