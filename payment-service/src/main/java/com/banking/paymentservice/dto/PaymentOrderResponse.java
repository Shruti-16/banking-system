package com.banking.paymentservice.dto;

import com.banking.paymentservice.entity.PaymentStatus;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record PaymentOrderResponse(
        String paymentId,
        String razorpayOrderId,
        BigDecimal amount,
        String currency,
        PaymentStatus paymentStatus,
        String razorpayKeyId
) {
}
