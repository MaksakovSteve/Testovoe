package ru.qa.banking.card;

import ru.qa.banking.exception.InsufficientFundsException;
import ru.qa.banking.product.AbstractBankProduct;

import java.math.BigDecimal;
import java.util.Currency;

/** Общая логика карт; политика списания — в assertCanWithdraw. */
public abstract class AbstractCard extends AbstractBankProduct implements Card {

    protected AbstractCard(String name, Currency currency, BigDecimal initialBalance) {
        super(name, currency, initialBalance);
    }

    @Override
    public void topUp(BigDecimal amount) {
        increaseBalance(amount);
    }

    @Override
    public void withdraw(BigDecimal amount) {
        requirePositiveAmount(amount);
        assertCanWithdraw(amount);
        decreaseBalance(amount);
    }

    protected abstract void assertCanWithdraw(BigDecimal amount);

    protected final void rejectOverdraft(BigDecimal amount) {
        if (getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds on '" + getName() + "': balance="
                            + getBalance() + ", requested=" + amount);
        }
    }
}
