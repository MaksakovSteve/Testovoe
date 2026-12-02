package ru.qa.banking.card;

import ru.qa.banking.product.BankProduct;

import java.math.BigDecimal;

public interface Card extends BankProduct {

    void topUp(BigDecimal amount);

    void withdraw(BigDecimal amount);
}
