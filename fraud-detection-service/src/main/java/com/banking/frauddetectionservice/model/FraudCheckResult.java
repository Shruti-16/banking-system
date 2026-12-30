package com.banking.frauddetectionservice.model;

import lombok.Builder;

@Builder
public record FraudCheckResult(
        boolean isFraudulent,
        String reason
) {
}
