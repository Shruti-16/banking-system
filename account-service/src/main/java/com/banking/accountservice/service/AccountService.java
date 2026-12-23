package com.banking.accountservice.service;

import com.banking.accountservice.dto.AccountResponse;
import com.banking.accountservice.dto.CreateAccountRequest;
import com.banking.accountservice.entity.Account;
import com.banking.accountservice.entity.AccountStatus;
import com.banking.accountservice.entity.AccountType;
import com.banking.accountservice.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;

@Service
@Slf4j
@RequiredArgsConstructor
/**
 * Implements account creation and balance-management operations using the
 * account repository.
 */
public class AccountService {

    private final AccountRepository accountRepository;
    private static final SecureRandom random = new SecureRandom();

    /**
     * Creates a new bank account from the supplied account details.
     *
     * @param request the account information, including holder details and initial deposit
     * @return the response containing the newly created account information
     * @throws RuntimeException if an account already exists for the supplied email address
     */
    public AccountResponse createAccount(CreateAccountRequest request) {
        log.info("Creating account for customer: {}", request.email());

        if (accountRepository.existsByEmail(request.email())) {
            log.warn("Account already exists for customer: {}", request.email());
            throw new RuntimeException("Account already exists for email : " + request.email());
        }

        Account account = Account.builder()
                .accountHolderName(request.accountHolderName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .accountType(request.accountType())
                .accountStatus(AccountStatus.ACTIVE)
                .balance(request.initialDeposit())
                .accountNumber(generateAccountNumber())
                .dailyTransactionLimit(
                        request.accountType() == AccountType.SAVINGS
                                ? new BigDecimal("100000")
                                : new BigDecimal("500000")
                )
                .build();

        Account savedAccount = accountRepository.save(account);
        log.info("Account created successfully for customer: {}", savedAccount.getAccountNumber());

        return mapToAccountResponse(savedAccount);
    }

    /**
     * Generates a unique 12-digit account number.
     *
     * @return an account number that is not already in use
     */
    private String generateAccountNumber() {
        String accountNumber;

        do {
            long number = random.nextLong(1_000_000_000_000L);
            accountNumber = String.format("%012d", number);
        } while (accountRepository.existsByAccountNumber(accountNumber));

        return accountNumber;
    }

    /**
     * Maps a persisted account entity to its API response representation.
     *
     * @param savedAccount the account entity to convert
     * @return the account details exposed to API consumers
     */
    private AccountResponse mapToAccountResponse(Account savedAccount) {
        return AccountResponse.builder()
                .id(savedAccount.getId())
                .accountNumber(savedAccount.getAccountNumber())
                .accountHolderName(savedAccount.getAccountHolderName())
                .email(savedAccount.getEmail())
                .phoneNumber(savedAccount.getPhoneNumber())
                .accountType(savedAccount.getAccountType())
                .accountStatus(savedAccount.getAccountStatus())
                .balance(savedAccount.getBalance())
                .dailyTransactionLimit(savedAccount.getDailyTransactionLimit())
                .createdAt(savedAccount.getCreatedAt())
                .build();
    }

    /**
     * Retrieves an account by its unique account number.
     *
     * @param accountNumber the account number to look up
     * @return the account details
     * @throws RuntimeException if no account exists for the supplied account number
     */
    public AccountResponse getAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found with number: " + accountNumber));

        return mapToAccountResponse(account);
    }

    /**
     * Retrieves the current balance of an account.
     *
     * @param accountNumber the account number to look up
     * @return the account's current balance
     * @throws RuntimeException if no account exists for the supplied account number
     */
    public BigDecimal getBalance(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found with number: " + accountNumber));

        return account.getBalance();
    }

    /**
     * Changes an account status to blocked.
     *
     * @param accountNumber the account number to block
     * @throws RuntimeException if no account exists for the supplied account number
     */
    public void blockAccount(String accountNumber) {
        log.info("Blocking account with number: {}", accountNumber);
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found with number: " + accountNumber));

        account.setAccountStatus(AccountStatus.BLOCKED);
        accountRepository.save(account);
        log.info("Account with number: {} has been blocked", accountNumber);
    }

    /**
     * Deducts an amount from an active account after validating status and funds.
     *
     * @param accountNumber the account number from which to deduct funds
     * @param amount the positive or validated amount to deduct
     * @throws RuntimeException if the account is missing, inactive, or has insufficient funds
     */
    public void deductBalance(String accountNumber, BigDecimal amount) {
        log.info("Deducting balance {} from account with number: {}", amount, accountNumber);
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found with number: " + accountNumber));

        if (account.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("Account is not active" + accountNumber);
        }
        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds for account : " + accountNumber);
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);
        log.info("Balance deducted successfully for account with number: {}", accountNumber);
        log.info("New balance for account with number: {} is {}", accountNumber, account.getBalance());
    }

    /**
     * Credits an amount to an active account.
     *
     * @param accountNumber the account number to credit
     * @param amount the validated amount to add
     * @throws RuntimeException if the account is missing or inactive
     */
    public void creditBalance(String accountNumber, BigDecimal amount) {
        log.info("Crediting balance {} to account with number: {}", amount, accountNumber);
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found with number: " + accountNumber));

        if (account.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("Account is not active" + accountNumber);
        }

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
        log.info("Balance credited successfully for account with number: {}", accountNumber);
        log.info("New balance for account with number: {} is {}", accountNumber, account.getBalance());
    }
}
