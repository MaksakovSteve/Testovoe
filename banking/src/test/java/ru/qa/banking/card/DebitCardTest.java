package ru.qa.banking.card;

import org.junit.jupiter.api.Test;
import ru.qa.banking.exception.InsufficientFundsException;
import ru.qa.banking.exception.InvalidAmountException;
import ru.qa.banking.testdata.BankProductFactory;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.stebz.StebzAAAMethods.Act;
import static org.stebz.StebzAAAMethods.Arrange;
import static org.stebz.StebzAAAMethods.Assert;
import static ru.qa.banking.testdata.BankProductFactory.RUB;

class DebitCardTest {

    @Test
    void topUpIncreasesBalance() {
        DebitCard card = Arrange("карта с балансом", BankProductFactory::debitSufficientBalance);

        Act("пополнение 250.50", () -> card.topUp(new BigDecimal("250.50")));

        Assert("баланс и реквизиты", () -> {
            assertThat(card.getBalance()).isEqualByComparingTo("1250.50");
            assertThat(card.getCurrency()).isEqualTo(RUB);
            assertThat(card.getName()).isEqualTo("Test Debit");
        });
    }

    @Test
    void withdrawHappyPath() {
        DebitCard card = Arrange("карта", BankProductFactory::debitSufficientBalance);

        Act("списание 400", () -> card.withdraw(new BigDecimal("400.00")));

        Assert("остаток 600", () -> assertThat(card.getBalance()).isEqualByComparingTo("600.00"));
    }

    @Test
    void getBalance() {
        DebitCard card = BankProductFactory.debitWithBalance(new BigDecimal("42.00"));
        assertThat(card.getBalance()).isEqualByComparingTo("42.00");
    }

    @Test
    void overdraftRejected() {
        DebitCard card = BankProductFactory.debitInsufficientBalance();
        BigDecimal before = card.getBalance();

        assertThatThrownBy(() -> card.withdraw(new BigDecimal("100.00")))
                .isInstanceOf(InsufficientFundsException.class);
        assertThat(card.getBalance()).isEqualByComparingTo(before);
    }

    @Test
    void invalidTopUpAmount() {
        DebitCard card = BankProductFactory.debitSufficientBalance();

        assertThatThrownBy(() -> card.topUp(BigDecimal.ZERO)).isInstanceOf(InvalidAmountException.class);
        assertThatThrownBy(() -> card.topUp(new BigDecimal("-1.00"))).isInstanceOf(InvalidAmountException.class);
    }

    @Test
    void invariantsPreserved() {
        DebitCard card = BankProductFactory.debitSufficientBalance();
        card.topUp(new BigDecimal("10.00"));
        card.withdraw(new BigDecimal("5.00"));

        assertThat(card.getName()).isEqualTo("Test Debit");
        assertThat(card.getCurrency()).isEqualTo(RUB);
    }
}
