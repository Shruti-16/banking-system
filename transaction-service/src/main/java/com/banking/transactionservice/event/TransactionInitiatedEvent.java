package com.banking.transactionservice.event;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record TransactionInitiatedEvent(
        String transactionId,
        String senderAccountNumber,
        String receiverAccountNumber,
        BigDecimal amount,
        String description
) {
}
