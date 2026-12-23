package com.banking.accountservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
/**
 * Consumes account-related Kafka events and applies the corresponding balance
 * or account-status changes through {@link AccountService}.
 */
public class AccountEventConsumer {

    private final AccountService accountService;

    /**
     * Handles a completed-transaction event by crediting the receiver's account.
     *
     * @param payload event data containing the receiver account number and amount
     */
    @KafkaListener(topics = "transaction.completed")
    public void consumeTransactionCompletedEvent(@Payload Map<String, Object> payload) {
        log.info("Received Transaction Completed Event: {}", payload);

        try {
            String receiverAccount = payload.get("receiverAccountNumber").toString();
            BigDecimal amount = new BigDecimal(payload.get("amount").toString());

            log.info("Crediting account {} with amount {}", receiverAccount, amount);
            accountService.creditBalance(receiverAccount, amount);

        } catch (Exception e) {
            log.error("Error occurred while crediting account : {}", e.getMessage());
        }
    }

    /**
     * Handles a fraud-detected event by blocking the affected account.
     *
     * @param payload event data containing the account number to block
     */
    @KafkaListener(topics = "fraud.detected")
    public void consumeFraudDetectedEvent(@Payload Map<String, Object> payload) {
        log.info("Received Fraud Detected Event: {}", payload);

        try {
            String accountNumber = payload.get("accountNumber").toString();

            log.info("Blocking the account {} due to fraud detected", accountNumber);
            accountService.blockAccount(accountNumber);

        } catch (Exception e) {
            log.error("Error occurred while blocking account : {}", e.getMessage());
        }
    }
}
