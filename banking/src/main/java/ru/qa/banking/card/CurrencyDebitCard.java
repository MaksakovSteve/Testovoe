package ru.qa.banking.card;

import java.math.BigDecimal;
import java.util.Currency;

/**
 * Валютная дебетовая — отдельный продукт по ТЗ.
 * Сейчас поведение списания как у обычной дебетовой (без овердрафта).
 */
public class CurrencyDebitCard extends AbstractCard {

    public CurrencyDebitCard(String name, Currency currency, BigDecimal initialBalance) {
        super(name, currency, initialBalance);
        if (initialBalance.signum() < 0) {
            throw new IllegalArgumentException("Currency debit card initial balance cannot be negative");
        }
    }

    @Override
    protected void assertCanWithdraw(BigDecimal amount) {
        rejectOverdraft(amount);
    }
}
