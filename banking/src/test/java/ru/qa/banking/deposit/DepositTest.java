package ru.qa.banking.deposit;

import org.junit.jupiter.api.Test;
import ru.qa.banking.exception.DepositClosedException;
import ru.qa.banking.exception.InvalidAmountException;
import ru.qa.banking.testdata.BankProductFactory;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ru.qa.banking.testdata.BankProductFactory.RUB;

class DepositTest {

    @Test
    void topUpAndGetBalance() {
        Deposit deposit = BankProductFactory.openDeposit(new BigDecimal("1000.00"));

        deposit.topUp(new BigDecimal("200.00"));

        assertThat(deposit.getBalance()).isEqualByComparingTo("1200.00");
        assertThat(deposit.getCurrency()).isEqualTo(RUB);
        assertThat(deposit.getName()).isEqualTo("Test Deposit");
        assertThat(deposit.isClosed()).isFalse();
    }

    @Test
    void closeHappyPath() {
        Deposit deposit = BankProductFactory.openDeposit(new BigDecimal("100.00"));

        deposit.close();

        assertThat(deposit.isClosed()).isTrue();
        assertThat(deposit.getBalance()).isEqualByComparingTo("100.00");
    }

    @Test
    void closeIdempotent() {
        Deposit deposit = BankProductFactory.openDeposit(new BigDecimal("100.00"));

        deposit.close();
        deposit.close();

        assertThat(deposit.isClosed()).isTrue();
    }

    @Test
    void topUpAfterCloseRejected() {
        Deposit deposit = BankProductFactory.closedDeposit();
        BigDecimal before = deposit.getBalance();

        assertThatThrownBy(() -> deposit.topUp(new BigDecimal("10.00")))
                .isInstanceOf(DepositClosedException.class);
        assertThat(deposit.getBalance()).isEqualByComparingTo(before);
    }

    @Test
    void getBalanceAfterCloseAllowed() {
        Deposit deposit = BankProductFactory.closedDeposit();
        assertThat(deposit.getBalance()).isEqualByComparingTo("500.00");
    }

    @Test
    void invalidTopUp() {
        Deposit deposit = BankProductFactory.openDeposit(new BigDecimal("10.00"));
        assertThatThrownBy(() -> deposit.topUp(new BigDecimal("-5.00")))
                .isInstanceOf(InvalidAmountException.class);
    }

    @Test
    void invariantsAfterClose() {
        Deposit deposit = BankProductFactory.openDeposit(new BigDecimal("1.00"));
        deposit.close();

        assertThat(deposit.getName()).isEqualTo("Test Deposit");
        assertThat(deposit.getCurrency()).isEqualTo(RUB);
    }
}
