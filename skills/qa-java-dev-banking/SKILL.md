---
name: qa-java-dev-banking
description: >-
  Use when designing or implementing the banking products domain model in Java
  for this QA assignment: CreditCard, DebitCard, CurrencyDebitCard, Deposit,
  Open/Closed architecture, BigDecimal money rules, debt/interest assumptions.
  Triggers on banking domain, OOP architecture, карты, вклад, getDebt, topUp.
---

# QA Java Dev — банковский домен

## Когда применять

- Проектируешь/пишешь классы в модуле `banking`
- Меняешь правила overdraft / debt / close
- Добавляешь новый банковский продукт
- Ревьюишь OOP / SOLID относительно ТЗ

Для **тестов** к домену — дополнительно `qa-java-tests`.  
Для **отчётов/JaCoCo** — `qa-reporting`.

## Жёсткие правила

1. Java 17, без Spring/БД/UI. Чистый домен + JUnit.
2. Пакеты: `ru.qa.banking.{product,card,deposit,exception}`.
3. Деньги: `BigDecimal`, scale ≤ 2; суммы строго > 0.
4. Не выдумывай поля/методы вне ТЗ; спорное → javadoc «Assumption» + тест.
5. Open/Closed: новый продукт = новый класс, без правок всех существующих карт.

## Целевая структура типов

```
BankProduct (name, currency, getBalance)
  ↑
AbstractBankProduct
  ├── Card (topUp, withdraw, getBalance)
  │     ↑ AbstractCard (policy hook assertCanWithdraw)
  │     ├── DebitCard              — no overdraft
  │     ├── CurrencyDebitCard      — отдельный тип (не флаг)
  │     └── CreditCard             — interestRate + getDebt
  └── Deposit                      — topUp, getBalance, close
```

Исключения: `InsufficientFundsException`, `DepositClosedException`, `InvalidAmountException`.

## Принятые допущения проекта

| Тема | Поведение |
|------|-----------|
| Debit overdraft | `InsufficientFundsException`, баланс не меняется |
| Credit debt | `getDebt() = max(0, -balance)` — principal only |
| interestRate | метаданные (годовой %), **не** начислять внутри `getDebt` |
| Closed deposit | мутации запрещены; `getBalance` OK; `close` идемпотентен |
| CurrencyDebitCard | отдельный класс для FX-расширений без правок DebitCard |

## Чеклист реализации

- [ ] Интерфейсы `BankProduct` / `Card` без god-class
- [ ] Общая валидация amount/name в abstract base
- [ ] Credit допускает отрицательный баланс
- [ ] Debit/Currency отклоняют overdraft одинаковой политикой
- [ ] Deposit.close + guard на topUp
- [ ] Нет Spring / static mutable registries

## Анти-паттерны

- Флаг `boolean currencyCard` на DebitCard вместо типа
- `double` для денег
- Начисление процентов «тихо» в `getDebt` без ТЗ и без теста
- Дублирование `topUp`/`withdraw` copy-paste в каждой карте без abstract/hook

## Связь

- Тесты: `qa-java-tests`
- Архитектурная заметка: `internal/banking-architecture.md`
- Промпты: итерации разработки банка в `docs/qa-prompt-iterations-ru.md`
