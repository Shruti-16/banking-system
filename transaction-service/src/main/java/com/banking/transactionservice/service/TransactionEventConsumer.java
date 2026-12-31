package com.banking.transactionservice.service;

import com.banking.transactionservice.entity.Transaction;
import com.banking.transactionservice.entity.TransactionStatus;
import com.banking.transactionservice.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionEventConsumer {

    private final TransactionRepository transactionRepository;
    private final TransactionService transactionService;
    private final RedisTemplate<String, String> redisTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final long OTP_EXPIRY_MINUTES = 5;
    private static final String TRANSACTION_OTP_GENERATED_TOPIC = "transaction.otp.generated";
    private static final String CLEAN_TRANSACTIONS_TOPIC = "fraud.check.clean";

    @KafkaListener(topics = "verification.required" )
    public void consumeVerificationRequired(@Payload Map<String,Object> payload){
    public void consumeVerificationRequired(@Payload Map<String, Object> payload) {

        try {
            String transactionId = payload.get("transactionId").toString();
            String accountNumber = payload.get("accountNumber").toString();
            String reason = payload.get("reason").toString();

            log.info("Verification required - transaction: {}, reason: {}", transactionId, reason);

            Transaction transaction = transactionRepository.findById(transactionId)
                    .orElseThrow(() -> new RuntimeException("Transaction not found"));

            if (transaction.getTransactionStatus() != TransactionStatus.PROCESSING) {
                log.warn("Transaction {} not processing - skipping", transactionId);
                return;
            }

            String otp = String.format("%06d", (int) (Math.random() * 900000) + 100000);

            String otpKey = "verification:otp" + transactionId;
            redisTemplate.opsForValue().set(otpKey, otp, Duration.ofMinutes(OTP_EXPIRY_MINUTES));

            transaction.setTransactionStatus(TransactionStatus.PENDING_VERIFICATION);
            transactionRepository.save(transaction);

            log.info("OTP generated for transaction: {}, expires in {} min", transactionId, OTP_EXPIRY_MINUTES);

            Map<String, Object> otpEvent = Map.of("transactionId", transactionId,
                    "accountNumber", accountNumber,
                    "reason", reason,
                    "amount", payload.get("amount"),
                    "otp", otp);

            kafkaTemplate.send(TRANSACTION_OTP_GENERATED_TOPIC, transactionId, otpEvent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @KafkaListener(topics = CLEAN_TRANSACTIONS_TOPIC)
    public void consumeFraudCheckCleanResult(@Payload Map<String, Object> payload) {
        try {
            String transactionId = payload.get("transactionId").toString();
            transactionService.processCleanResult(transactionId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
