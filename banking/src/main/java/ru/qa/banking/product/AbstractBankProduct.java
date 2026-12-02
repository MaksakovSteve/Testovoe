package ru.qa.banking.product;

import ru.qa.banking.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/** Общие поля и проверки. Правила списания — у наследников. */
public abstract class AbstractBankProduct implements BankProduct {

    private final String name;
    private final Currency currency;
    private BigDecimal balance;

    protected AbstractBankProduct(String name, Currency currency, BigDecimal initialBalance) {
        this.name = requireNonBlank(name, "name");
        this.currency = Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(initialBalance, "initialBalance");
        if (initialBalance.scale() > 2) {
            throw new InvalidAmountException("Balance scale must be at most 2 decimal places");
        }
        this.balance = initialBalance.setScale(2, RoundingMode.UNNECESSARY);
    }

    @Override
    public final String getName() {
        return name;
    }

    @Override
    public final Currency getCurrency() {
        return currency;
    }

    @Override
    public final BigDecimal getBalance() {
        return balance;
    }

    protected final void setBalance(BigDecimal newBalance) {
        this.balance = Objects.requireNonNull(newBalance, "newBalance").setScale(2, RoundingMode.UNNECESSARY);
    }

    protected final void increaseBalance(BigDecimal amount) {
        requirePositiveAmount(amount);
        setBalance(balance.add(amount));
    }

    protected final void decreaseBalance(BigDecimal amount) {
        requirePositiveAmount(amount);
        setBalance(balance.subtract(amount));
    }

    protected static void requirePositiveAmount(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount");
        if (amount.signum() <= 0) {
            throw new InvalidAmountException("Amount must be positive, got: " + amount);
        }
        if (amount.scale() > 2) {
            throw new InvalidAmountException("Amount scale must be at most 2 decimal places");
        }
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
