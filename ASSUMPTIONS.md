# Допущения (не из текста ТЗ)

Фиксируем явно, чтобы тесты были предсказуемыми.

1. **Debit / CurrencyDebit** — при недостатке средств `InsufficientFundsException`, баланс не меняется.
2. **CreditCard.getDebt()** — `max(0, -balance)` (тело долга). `interestRate` хранится как годовой %, в `getDebt` не начисляется.
3. **Deposit.close()** — идемпотентен; после закрытия `topUp` запрещён, `getBalance` разрешён.
4. **CurrencyDebitCard** — отдельный тип продукта (не boolean-флаг на DebitCard).
5. **Погода** — только WireMock; сравнение ответа с expected по политике subset (лишние поля actual ок); при расхождении — лог по полям и падение теста.
6. **Деньги** — `BigDecimal`, не больше 2 знаков после запятой.
