package com.banking.accountservice.entity;

/**
 * Represents the operational state of a bank account and determines whether
 * account transactions and other banking operations are allowed.
 */
public enum AccountStatus {
    ACTIVE,
    BLOCKED,
    CLOSED
}
