package ru.qa.banking.exception;

/**
 * Thrown when a state-changing operation is attempted on a closed deposit.
 */
public class DepositClosedException extends RuntimeException {

    public DepositClosedException(String message) {
        super(message);
    }
}
