package com.banking.accountservice.repository;

import com.banking.accountservice.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Provides persistence operations and account-specific lookup methods for
 * {@link Account} entities.
 */
public interface AccountRepository extends JpaRepository<Account, String> {
    /**
     * Checks whether an account is already associated with an email address.
     *
     * @param email the email address to check
     * @return {@code true} if an account exists for the email; otherwise {@code false}
     */
    boolean existsByEmail(String email);

    /**
     * Checks whether an account number is already in use.
     *
     * @param accountNumber the account number to check
     * @return {@code true} if the account number exists; otherwise {@code false}
     */
    boolean existsByAccountNumber(String accountNumber);

    /**
     * Finds an account by its unique account number.
     *
     * @param accountNumber the account number to look up
     * @return the matching account, or empty when no account exists
     */
    Optional<Account> findByAccountNumber(String accountNumber);
}
