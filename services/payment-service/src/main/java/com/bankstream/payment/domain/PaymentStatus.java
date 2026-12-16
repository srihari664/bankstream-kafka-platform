package com.bankstream.payment.domain;

/** Planned payment states; legal transitions are not implemented yet. */
public enum PaymentStatus {
  CREATED,
  PROCESSING,
  COMPLETED,
  FAILED,
  REVERSED
}
