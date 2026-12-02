package ru.qa.banking.card;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/** Кредитная карта. См. ASSUMPTIONS.md про getDebt / interestRate. */
public class CreditCard extends AbstractCard {

    private final BigDecimal interestRate;

    public CreditCard(String name, Currency currency, BigDecimal initialBalance, BigDecimal interestRate) {
        super(name, currency, initialBalance);
        this.interestRate = requireNonNegativeRate(interestRate);
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    /** Долг = |баланс|, если баланс отрицательный, иначе 0. */
    public BigDecimal getDebt() {
        if (getBalance().signum() >= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.UNNECESSARY);
        }
        return getBalance().negate();
    }

    @Override
    protected void assertCanWithdraw(BigDecimal amount) {
        // у кредитки уход в минус допустим
    }

    private static BigDecimal requireNonNegativeRate(BigDecimal rate) {
        Objects.requireNonNull(rate, "interestRate");
        if (rate.signum() < 0) {
            throw new IllegalArgumentException("interestRate cannot be negative: " + rate);
        }
        return rate.setScale(2, RoundingMode.UNNECESSARY);
    }
}
