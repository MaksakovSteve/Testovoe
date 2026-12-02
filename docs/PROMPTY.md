# Промпты (итерации)

Копируй в Cursor по порядку. Сборка — **Gradle**, не Maven.

Карта модулей: задание 1 → `banking`, задание 2 → `weather-api-tests` (`docs/INSTRUKCIYA.md`).

---

## 0. Сделать всё целиком

```text
Собери тестовое QA на Java 17 / Gradle (два модуля).

1) banking — продукты: DebitCard, CurrencyDebitCard, CreditCard, Deposit.
   Параметры: currency, balance, name. Карты: topUp, withdraw, getBalance.
   Credit: interestRate + getDebt. Deposit: topUp, getBalance, close.
   Архитектура без правок всех классов при добавлении продукта.
   Unit-тесты (happy + edge) + JaCoCo.

2) weather-api-tests — Cucumber + WireMock + Rest Assured + Allure.
   ≥4 города, ≥4 API errors из docs. Без live API.
   При расхождении полей — лог по каждому + падение теста.

Спорное пиши в ASSUMPTIONS.md. Итог: ./gradlew test зелёный, docs/ZAPUSK.md актуален.
```

---

## D1. Только каркас

```text
Подними Gradle multi-project: banking + weather-api-tests, Java 17,
.gitignore (build/.gradle), README, scripts/verify.sh, простой CI.
Пока без полной доменки — маркеры/пустые тесты ок. Без live WeatherAPI.
```

---

## D2. Банк

```text
Реализуй модуль banking по ТЗ (карты + вклад). Допущения — в ASSUMPTIONS.md.
Unit-тесты happy/edge (overdraft, closed deposit, валидация конструктора).
./gradlew :banking:test и jacocoTestReport. weather не трогай.
```

---

## D3. Погода

```text
Модуль weather-api-tests: WireMock на dynamicPort, stubs из json-фикстур,
Rest Assured только на WireMock, Cucumber ≥4 города + ≥4 ошибки,
asserter с логом mismatch, Allure. ./gradlew :weather-api-tests:test.
```

---

## 1. Уточнить спецификацию

```text
Без правок кода. Таблица: неоднозначность → вопрос → допущение → влияние.
Разбери: getDebt/interestRate, overdraft debit, close deposit,
отдельный CurrencyDebitCard, subset JSON, выбор 4 error codes.
```

---

## 2. Ревью banking

```text
Проверь banking: расширяемость, исключения, ложные зелёные, дыры валидации,
расхождение ASSUMPTIONS vs код, дыры JaCoCo. Blocking почини.
./gradlew :banking:test.
```

---

## 3. Ревью weather

```text
Проверь: нет live host; фикстуры = single source; ≥4/≥4; mismatch log+fail;
dynamicPort; Allure attachments. Патч + ./gradlew :weather-api-tests:test.
```

---

## 4. Контракт ошибок API

```text
Сверь stubs с weatherapi error-codes. Если упрощение — явно в ASSUMPTIONS.
Поправь только реальное расхождение. Перегони weather-тесты.
```

---

## 5. Отчёты и zip

```text
./scripts/verify.sh. Обнови docs (запуск, инструкция).
Собери zip без build/.gradle/.git/.allure.
Чеклист ТЗ: банк + BDD + Allure + покрытие.
```

---

## 6. Sanity (опционально)

```text
Временно сломай stub temp_c и запрет overdraft у DebitCard —
убедись, что тесты падают, потом откат. Перечисли, кто поймал.
```

---

## Порядок

Разработка: **D1 → D2 → D3** (или сразу **0**).  
Дожим: **1 → 2 → 3 → 4 → 5** (+ **6** по желанию).
