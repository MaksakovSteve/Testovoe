package ru.qa.banking.exception;

/**
 * Thrown for non-positive amounts or invalid monetary scale.
 */
public class InvalidAmountException extends RuntimeException {

    public InvalidAmountException(String message) {
        super(message);
    }
}
