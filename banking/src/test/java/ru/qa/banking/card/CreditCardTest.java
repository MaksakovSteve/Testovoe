package ru.qa.banking.card;

import org.junit.jupiter.api.Test;
import ru.qa.banking.exception.InvalidAmountException;
import ru.qa.banking.testdata.BankProductFactory;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ru.qa.banking.testdata.BankProductFactory.RUB;

class CreditCardTest {

    @Test
    void happyPathPositiveBalance() {
        CreditCard card = BankProductFactory.credit(new BigDecimal("500.00"), new BigDecimal("15.00"));

        card.topUp(new BigDecimal("100.00"));
        card.withdraw(new BigDecimal("50.00"));

        assertThat(card.getBalance()).isEqualByComparingTo("550.00");
        assertThat(card.getDebt()).isEqualByComparingTo("0.00");
        assertThat(card.getInterestRate()).isEqualByComparingTo("15.00");
        assertThat(card.getCurrency()).isEqualTo(RUB);
    }

    @Test
    void overdraftCreatesDebt() {
        CreditCard card = BankProductFactory.creditZeroBalance();

        card.withdraw(new BigDecimal("300.00"));

        assertThat(card.getBalance()).isEqualByComparingTo("-300.00");
        assertThat(card.getDebt()).isEqualByComparingTo("300.00");
        // rate — метаданные, getDebt процент не начисляет
        assertThat(card.getInterestRate()).isEqualByComparingTo("19.90");
    }

    @Test
    void debtZeroWhenNoOverdraft() {
        CreditCard card = BankProductFactory.credit(new BigDecimal("10.00"), new BigDecimal("12.00"));
        assertThat(card.getDebt()).isEqualByComparingTo("0.00");
    }

    @Test
    void topUpReducesDebt() {
        CreditCard card = BankProductFactory.creditZeroBalance();
        card.withdraw(new BigDecimal("200.00"));

        card.topUp(new BigDecimal("50.00"));

        assertThat(card.getBalance()).isEqualByComparingTo("-150.00");
        assertThat(card.getDebt()).isEqualByComparingTo("150.00");
    }

    @Test
    void rateAndIdentityInvariants() {
        CreditCard card = BankProductFactory.credit(new BigDecimal("0.00"), new BigDecimal("21.50"));
        card.withdraw(new BigDecimal("1.00"));
        card.topUp(new BigDecimal("0.50"));

        assertThat(card.getInterestRate()).isEqualByComparingTo("21.50");
        assertThat(card.getName()).isEqualTo("Test Credit");
        assertThat(card.getCurrency()).isEqualTo(RUB);
    }

    @Test
    void negativeRateRejected() {
        assertThatThrownBy(() -> new CreditCard("Bad", RUB, BigDecimal.ZERO, new BigDecimal("-1.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void invalidWithdraw() {
        CreditCard card = BankProductFactory.creditZeroBalance();
        assertThatThrownBy(() -> card.withdraw(BigDecimal.ZERO)).isInstanceOf(InvalidAmountException.class);
    }
}
