package ru.qa.banking.product;

import org.junit.jupiter.api.Test;
import ru.qa.banking.card.CreditCard;
import ru.qa.banking.card.CurrencyDebitCard;
import ru.qa.banking.card.DebitCard;
import ru.qa.banking.deposit.Deposit;
import ru.qa.banking.exception.InvalidAmountException;
import ru.qa.banking.testdata.BankProductFactory;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ru.qa.banking.testdata.BankProductFactory.EUR;
import static ru.qa.banking.testdata.BankProductFactory.RUB;

class ConstructionValidationTest {

    @Test
    void blankNameRejected() {
        assertThatThrownBy(() -> new DebitCard("  ", RUB, new BigDecimal("1.00")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CurrencyDebitCard("", EUR, new BigDecimal("1.00")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CreditCard(null, RUB, BigDecimal.ZERO, new BigDecimal("10.00")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Deposit(" ", RUB, new BigDecimal("1.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void negativeInitialBalanceRejected() {
        BigDecimal neg = new BigDecimal("-0.01");
        assertThatThrownBy(() -> new DebitCard("D", RUB, neg)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CurrencyDebitCard("C", EUR, neg)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Deposit("Dep", RUB, neg)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void amountScaleRejected() {
        DebitCard card = BankProductFactory.debitSufficientBalance();
        assertThatThrownBy(() -> card.topUp(new BigDecimal("1.001"))).isInstanceOf(InvalidAmountException.class);
        assertThatThrownBy(() -> card.withdraw(new BigDecimal("0.001"))).isInstanceOf(InvalidAmountException.class);
    }

    @Test
    void initialBalanceScaleRejected() {
        assertThatThrownBy(() -> new DebitCard("D", RUB, new BigDecimal("10.001")))
                .isInstanceOf(InvalidAmountException.class);
    }
}
