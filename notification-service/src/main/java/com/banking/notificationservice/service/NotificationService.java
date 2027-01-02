package com.banking.notificationservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class NotificationService {

    @KafkaListener(topics = "transaction.otp.generated")
    public void consumeOtpGenerated(@Payload Map<String, Object> payload) {
        try {

            String accountNumber = payload.get("accountNumber").toString();
            String otp = payload.get("otp").toString();
            String transactionId = payload.get("transactionId").toString();
            String amount = payload.get("amount").toString();
            String reason = payload.get("reason").toString();

            sendAlert(accountNumber, "TRANSACTION VERIFICATION REQUIRED.",
                    String.format("Suspicious activity detected on your account." +
                            "Reason: %s " +
                            "A transaction of %s is pending for verification." +
                            "Your OTP is: %s. Valid for 5 minutes." +
                            "If this wasn't you, ignore this message.", reason, amount, otp));

        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "transaction.completed")
    public void consumeTransactionCompleted(@Payload Map<String, Object> payload) {
        try {
            String senderAccountNumber = payload.get("senderAccountNumber").toString();
            String receiverAccountNumber = payload.get("receiverAccountNumber").toString();
            String transactionId = payload.get("transactionId").toString();
            String amount = payload.get("amount").toString();

            //DEBIT ALERT
            sendAlert(senderAccountNumber, "TRANSACTION COMPLETED. DEBIT ALERT",
                    String.format("A debit of amount %s has been completed successfully from account %s." +
                            "Transaction ID: %s", amount, senderAccountNumber, transactionId));

            //CREDIT ALERT
            sendAlert(receiverAccountNumber, "TRANSACTION COMPLETED. CREDIT ALERT",
                    String.format("A credit of amount %s has been completed successfully to account %s." +
                            "Transaction ID: %s", amount, receiverAccountNumber, transactionId));

        } catch (Exception e) {
            log.error("Error sending transaction alerts: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "fraud.detected")
    public void consumeFraudDetected(@Payload Map<String, Object> payload) {
        try {
            String accountNumber = payload.get("accountNumber").toString();
            String transactionId = payload.get("transactionId").toString();
            String amount = payload.get("amount").toString();
            String reason = payload.get("reason").toString();

            sendAlert(accountNumber, "FRAUD ALERT",
                    String.format("Suspicious activity detected on your account." +
                            "Reason: %s " +
                            "A transaction of %s has been flagged as fraudulent, " +
                            "and your account %s has been blocked." +
                            "Transaction ID: %s. Please contact your bank immediately.", reason, amount, accountNumber, transactionId));

        } catch (Exception e) {
            log.error("Error sending fraud alert: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "transaction.refunded")
    public void consumeTransactionRefunded(@Payload Map<String, Object> payload) {
        try {
            String senderAccountNumber = payload.get("senderAccountNumber").toString();
            String transactionId = payload.get("transactionId").toString();
            String amount = payload.get("amount").toString();
            String reason = payload.get("reason").toString();

            sendAlert(senderAccountNumber, "REFUND PROCESSED",
                    String.format("Your transaction of %s was cancelled." +
                            "Reason: %s" +
                            "A refund of amount %s has been processed successfully to your account %s." +
                            "Transaction ID: %s", amount, amount, senderAccountNumber, transactionId));

        } catch (Exception e) {
            log.error("Error sending transaction refund alert: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "payment.completed")
    public void consumePaymentCompleted(@Payload Map<String, Object> payload) {
        try {
            String accountNumber = payload.get("accountNumber").toString();
            String transactionId = payload.get("transactionId").toString();
            String amount = payload.get("amount").toString();

            sendAlert(accountNumber, "PAYMENT COMPLETED SUCCESSFULLY.",
                    String.format("Payment of %s is completed." +
                            "Transaction ID: %s" +
                            "Razorpay ID: %s", amount, transactionId, payload.get("razorpayPaymentId")));

        } catch (Exception e) {
            log.error("Error sending payment alerts: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "payment.failed")
    public void consumePaymentFailed(@Payload Map<String, Object> payload) {
        try {
            String accountNumber = payload.get("accountNumber").toString();
            String transactionId = payload.get("transactionId").toString();
            String amount = payload.get("amount").toString();

            sendAlert(accountNumber, "PAYMENT FAILED.",
                    String.format("Payment of %s has failed." +
                                    "Please try again or contact support." +
                                    "Transaction ID: %s"
                            , amount, transactionId));

        } catch (Exception e) {
            log.error("Error sending payment failed alerts: {}", e.getMessage());
        }
    }

    private void sendAlert(String accountNumber, String subject, String message) {

        log.info("---------------------------------------------------------------------------");
        log.info("Account Number: {}", accountNumber);
        log.info("Subject: {}", subject);
        log.info("Message: {}", message);
        log.info("---------------------------------------------------------------------------");
    }
}
