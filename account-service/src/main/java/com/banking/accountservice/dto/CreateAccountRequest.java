package com.banking.accountservice.dto;

import com.banking.accountservice.entity.AccountType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * Contains the validated customer information required to create a bank account.
 *
 * @param accountHolderName the customer's full name
 * @param email the customer's valid email address
 * @param accountType the category of account to create
 * @param phoneNumber the customer's contact phone number
 * @param initialDeposit the positive amount deposited when the account is created
 */
public record CreateAccountRequest(
        @NotBlank(message = "Account holder name is required")
        String accountHolderName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotNull(message = "Account type is required")
        AccountType accountType,

        @NotBlank(message = "Phone number is required")
        String phoneNumber,

        @NotNull(message = "Initial deposit is required")
        @Positive(message = "Initial deposit must be positive")
        BigDecimal initialDeposit
) {
}

