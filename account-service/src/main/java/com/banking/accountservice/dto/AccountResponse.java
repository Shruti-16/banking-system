package com.banking.accountservice.dto;

import com.banking.accountservice.entity.AccountStatus;
import com.banking.accountservice.entity.AccountType;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents the account information returned to API consumers.
 *
 * @param id the unique internal identifier of the account
 * @param accountNumber the 12-digit bank account number
 * @param accountHolderName the name of the account holder
 * @param email the account holder's email address
 * @param phoneNumber the account holder's phone number
 * @param accountType the category of the account
 * @param accountStatus the current operational status of the account
 * @param balance the current account balance
 * @param dailyTransactionLimit the maximum transaction amount allowed per day
 * @param createdAt the date and time when the account was created
 */
@Builder
public record AccountResponse(

        String id,
        String accountNumber,
        String accountHolderName,
        String email,
        String phoneNumber,
        AccountType accountType,
        AccountStatus accountStatus,
        BigDecimal balance,
        BigDecimal dailyTransactionLimit,
        LocalDateTime createdAt
) {
}
