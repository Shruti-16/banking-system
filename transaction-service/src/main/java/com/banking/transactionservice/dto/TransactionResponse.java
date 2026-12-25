package com.banking.transactionservice.dto;

import com.banking.transactionservice.entity.TransactionStatus;
import com.banking.transactionservice.entity.TransactionType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
public record TransactionResponse(
        String id,
        String senderAccountNumber,
        String receiverAccountNumber,
        BigDecimal amount,
        TransactionType transactionType,
        TransactionStatus transactionStatus,
        String description,
        String failureReason,
        String referenceNumber,
        LocalDateTime createdAt,
        LocalDateTime completedAt
) {
}
