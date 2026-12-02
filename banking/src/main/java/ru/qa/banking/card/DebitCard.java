package ru.qa.banking.card;

import java.math.BigDecimal;
import java.util.Currency;

/**
 * Standard debit card: top-up / withdraw / balance; no overdraft.
 */
public class DebitCard extends AbstractCard {

    public DebitCard(String name, Currency currency, BigDecimal initialBalance) {
        super(name, currency, initialBalance);
        if (initialBalance.signum() < 0) {
            throw new IllegalArgumentException("Debit card initial balance cannot be negative");
        }
    }

    @Override
    protected void assertCanWithdraw(BigDecimal amount) {
        rejectOverdraft(amount);
    }
}
