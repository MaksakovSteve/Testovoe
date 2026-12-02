package ru.qa.banking.exception;

/**
 * Thrown when a debit-style product cannot cover a withdrawal (no overdraft).
 */
public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(String message) {
        super(message);
    }
}
