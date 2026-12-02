package ru.qa.banking.testdata;

import ru.qa.banking.card.CreditCard;
import ru.qa.banking.card.CurrencyDebitCard;
import ru.qa.banking.card.DebitCard;
import ru.qa.banking.deposit.Deposit;

import java.math.BigDecimal;
import java.util.Currency;

/**
 * Fresh product instances per test — no shared mutable state.
 */
public final class BankProductFactory {

    public static final Currency RUB = Currency.getInstance("RUB");
    public static final Currency USD = Currency.getInstance("USD");
    public static final Currency EUR = Currency.getInstance("EUR");

    private BankProductFactory() {
    }

    public static DebitCard debitWithBalance(BigDecimal balance) {
        return new DebitCard("Test Debit", RUB, balance);
    }

    public static DebitCard debitSufficientBalance() {
        return debitWithBalance(new BigDecimal("1000.00"));
    }

    public static DebitCard debitInsufficientBalance() {
        return debitWithBalance(new BigDecimal("50.00"));
    }

    public static CurrencyDebitCard currencyDebit(Currency currency, BigDecimal balance) {
        return new CurrencyDebitCard("FX Debit", currency, balance);
    }

    public static CreditCard credit(BigDecimal balance, BigDecimal interestRate) {
        return new CreditCard("Test Credit", RUB, balance, interestRate);
    }

    public static CreditCard creditZeroBalance() {
        return credit(new BigDecimal("0.00"), new BigDecimal("19.90"));
    }

    public static Deposit openDeposit(BigDecimal balance) {
        return new Deposit("Test Deposit", RUB, balance);
    }

    public static Deposit closedDeposit() {
        Deposit deposit = openDeposit(new BigDecimal("500.00"));
        deposit.close();
        return deposit;
    }
}
