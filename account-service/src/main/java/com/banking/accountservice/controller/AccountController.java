package com.banking.accountservice.controller;

import com.banking.accountservice.dto.AccountResponse;
import com.banking.accountservice.dto.CreateAccountRequest;
import com.banking.accountservice.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

/**
 * Exposes REST endpoints for creating and managing bank accounts and balances.
 */
@RestController
@RequestMapping("/api/v1/accounts")
@Slf4j
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    /**
     * Creates a new bank account.
     *
     * @param request the validated account creation details
     * @return the created account and HTTP status 201 (Created)
     */
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        log.info("Creating a new account");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(request));
    }

    /**
     * Retrieves an account by its unique account number.
     *
     * @param accountNumber the account number to look up
     * @return the account details
     */
    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable String accountNumber) {
        log.info("Fetching account with number: {}", accountNumber);

        return ResponseEntity.ok(accountService.getAccount(accountNumber));
    }

    /**
     * Retrieves the current balance for an account.
     *
     * @param accountNumber the unique account number
     * @return the account's current balance
     */
    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable String accountNumber) {
        log.info("Fetching balance for account with number: {}", accountNumber);

        return ResponseEntity.ok(accountService.getBalance(accountNumber));
    }

    /**
     * Blocks an account to prevent further transactions.
     *
     * @param accountNumber the unique account number
     * @return a success message
     */
    @PutMapping("/{accountNumber}/block")
    public ResponseEntity<String> blockAccount(@PathVariable String accountNumber) {
        log.info("Blocking account with number: {}", accountNumber);
        accountService.blockAccount(accountNumber);

        return ResponseEntity.ok("Account blocked successfully");
    }

    /**
     * Deducts an amount from an account balance.
     *
     * @param accountNumber the unique account number
     * @param amount the amount to deduct
     * @return a success message
     */
    @PutMapping("/{accountNumber}/deduct")
    public ResponseEntity<String> deductBalance(@PathVariable String accountNumber, @RequestParam BigDecimal amount) {
        log.info("Deducting balance for account with number: {}", accountNumber);
        accountService.deductBalance(accountNumber, amount);

        return ResponseEntity.ok("Balance deducted successfully");
    }

    /**
     * Credits an amount to an account balance.
     *
     * @param accountNumber the unique account number
     * @param amount the amount to credit
     * @return a success message
     */
    @PutMapping("/{accountNumber}/credit")
    public ResponseEntity<String> creditBalance(@PathVariable String accountNumber, @RequestParam BigDecimal amount) {
        log.info("Crediting balance for account with number: {}", accountNumber);
        accountService.creditBalance(accountNumber, amount);

        return ResponseEntity.ok("Balance credited successfully");
    }
}
