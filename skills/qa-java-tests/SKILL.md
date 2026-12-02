---
name: qa-java-tests
description: >-
  Use when writing, reviewing, or extending Java QA tests for this assignment:
  banking JUnit5 unit tests and/or WeatherAPI Cucumber+WireMock BDD. Triggers on
  unit tests, BDD scenarios, WireMock stubs, fixtures, factories, overdraft/debt
  edge cases, mismatch logging, or “добавь/почини тесты”.
---

# QA Java Tests (банковские + Weather)

## Когда применять

- Пишешь/чините unit-тесты модуля `banking`
- Пишешь/чините Cucumber + WireMock в `weather-api-tests`
- Добавляешь город, API Error, граничный кейс продукта
- Ревьюишь, «ловят ли тесты баги»

Не использовать для live-вызовов WeatherAPI или UI e2e (их нет в ТЗ).

## Жёсткие правила

1. **Стек:** Java 17, Maven, JUnit 5; погода — Cucumber 7 + WireMock + Rest Assured.
2. **Не выдумывай требования** сверх ТЗ; спорное → «Допущения» + тест, фиксирующий поведение.
3. **Weather HTTP только на WireMock** `baseUrl` (dynamicPort). Запрещены `api.weatherapi.com` и обязательный реальный API key.
4. **Изоляция:** свежие объекты/фикстуры на тест; без shared mutable singleton.
5. **Ассерты жёсткие:** лог расхождений дополняет падение, не заменяет его.

## Банк (`banking`)

### Контракт продуктов

| Тип | Обязательное |
|-----|----------------|
| Все | `name`, `currency`, `getBalance` |
| Карты | `topUp`, `withdraw`, `getBalance` |
| CreditCard | `interestRate`, `getDebt` |
| Deposit | `topUp`, `getBalance`, `close` |

### Поведение (принятые допущения проекта)

- Debit / CurrencyDebit: overdraft → `InsufficientFundsException`, баланс не меняется
- Credit: баланс может уходить в минус; `getDebt() = max(0, -balance)` (principal); ставка **не** начисляется в `getDebt`
- Deposit: после `close` мутации запрещены; `close` идемпотентен; `getBalance` читается
- Деньги: `BigDecimal`, scale ≤ 2

### Минимум тестов

- Happy path каждого публичного метода
- Overdraft debit/currency
- Debt + ставка на credit
- Close / topUp-after-close / idempotent close
- Инварианты name/currency
- Конструкция: blank name, negative initial (где запрещено), scale > 2

### Фабрики

Используй `BankProductFactory` (или расширь её). Не шарь один и тот же мутабельный продукт между тестами.

### Open/Closed check

Новый продукт = новый класс (+ интерфейс при необходимости), **без** правок существующих карт «флагами». `CurrencyDebitCard` — отдельный тип.

## Weather (`weather-api-tests`)

### Фикстуры (single source of truth)

```
src/test/resources/testdata/weather/positive/{city}.json   # stub body = expected
src/test/resources/testdata/weather/errors/{code}_*.json   # {status, error{code,message}}
```

Stub регистрируется из тех же файлов (`WireMockStubRegistrar` + `FixtureLoader`).

### Сравнение

- Политика: **subset** (все поля expected должны совпасть; лишние в actual OK)
- На mismatch: log **каждого** поля + Allure attachment + `AssertionError`

### Покрытие ТЗ

- ≥4 города (сейчас: Moscow, London, Tokyo, New York)
- ≥4 API Errors (1002, 2006, 1003, 1006) — status + body
- Unmatched → 404 stub (fail-fast, не live)

### Как добавить 5-й город

1. JSON в `testdata/weather/positive/`
2. Значение в `TestConfig.City`
3. Строка в Examples feature
4. Stub подтянется циклом по enum

### Как добавить 5-ю ошибку

1. JSON в `testdata/weather/errors/`
2. Значение в `TestConfig.ApiError`
3. Stub в `WireMockStubRegistrar`
4. Scenario + step в feature

## Команды

```bash
mvn test
mvn -pl banking test
mvn -pl weather-api-tests test
./scripts/verify.sh
```

## Анти-паттерны

- Soft-assert «проглотил» mismatch без fail
- Дублирование stub JSON и expected JSON разными файлами без связи
- `Thread.sleep`, фиксированный порт WireMock без нужды
- Тесты через reflection private-полей без причины
- Чинить красный прогон переходом на live API

## Связанные артефакты

- Итерации промптов: `docs/qa-prompt-iterations-ru.md`
- Отчётность: skill `qa-reporting`
- Архитектура: `internal/banking-architecture.md`, `internal/weather-api-automation.md`
