package ru.qa.banking.card;

import org.junit.jupiter.api.Test;
import ru.qa.banking.exception.InsufficientFundsException;
import ru.qa.banking.testdata.BankProductFactory;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ru.qa.banking.testdata.BankProductFactory.EUR;
import static ru.qa.banking.testdata.BankProductFactory.USD;

class CurrencyDebitCardTest {

    @Test
    void happyPath() {
        CurrencyDebitCard card = BankProductFactory.currencyDebit(USD, new BigDecimal("200.00"));

        card.topUp(new BigDecimal("50.00"));
        card.withdraw(new BigDecimal("25.00"));

        assertThat(card.getBalance()).isEqualByComparingTo("225.00");
        assertThat(card.getCurrency()).isEqualTo(USD);
        assertThat(card.getName()).isEqualTo("FX Debit");
    }

    @Test
    void overdraftRejected() {
        CurrencyDebitCard card = BankProductFactory.currencyDebit(EUR, new BigDecimal("10.00"));

        assertThatThrownBy(() -> card.withdraw(new BigDecimal("10.01")))
                .isInstanceOf(InsufficientFundsException.class);
        assertThat(card.getBalance()).isEqualByComparingTo("10.00");
        assertThat(card.getCurrency()).isEqualTo(EUR);
    }

    @Test
    void withdrawExactBalance() {
        CurrencyDebitCard card = BankProductFactory.currencyDebit(USD, new BigDecimal("75.00"));

        card.withdraw(new BigDecimal("75.00"));

        assertThat(card.getBalance()).isEqualByComparingTo("0.00");
    }
}
