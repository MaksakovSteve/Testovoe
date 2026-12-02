package ru.qa.banking.deposit;

import ru.qa.banking.exception.DepositClosedException;
import ru.qa.banking.product.AbstractBankProduct;

import java.math.BigDecimal;
import java.util.Currency;

/** Вклад. После close пополнение запрещено (см. ASSUMPTIONS.md). */
public class Deposit extends AbstractBankProduct {

    private boolean closed;

    public Deposit(String name, Currency currency, BigDecimal initialBalance) {
        super(name, currency, initialBalance);
        if (initialBalance.signum() < 0) {
            throw new IllegalArgumentException("Deposit initial balance cannot be negative");
        }
        this.closed = false;
    }

    public void topUp(BigDecimal amount) {
        ensureOpen("topUp");
        increaseBalance(amount);
    }

    public void close() {
        closed = true;
    }

    public boolean isClosed() {
        return closed;
    }

    private void ensureOpen(String operation) {
        if (closed) {
            throw new DepositClosedException(
                    "Deposit '" + getName() + "' is closed; operation '" + operation + "' is not allowed");
        }
    }
}
