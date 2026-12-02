# Что где лежит

Тестовое из двух частей. В репозитории два Gradle-модуля — по одному на задание.

| Задание | Модуль | Что внутри |
|---------|--------|------------|
| **1. Банковские продукты** | `banking` | OOP-модель: дебетовая / валютная дебетовая / кредитная карта, вклад. Unit-тесты + JaCoCo |
| **2. Автотесты WeatherAPI** | `weather-api-tests` | Cucumber (BDD), WireMock вместо live API, Rest Assured, Allure |

Корень (`settings.gradle.kts`, `build.gradle.kts`) — только сборка и общие версии. Домен банка и погода друг от друга не зависят.

## Задание 1 — банк

Код: `banking/src/main/java/ru/qa/banking/`

- общие вещи: `product/` (`BankProduct`, `AbstractBankProduct`)
- карты: `card/` (`DebitCard`, `CurrencyDebitCard`, `CreditCard`)
- вклад: `deposit/Deposit`
- свои исключения: `exception/`

Тесты: `banking/src/test/java/...`  
Покрытие: `./gradlew :banking:jacocoTestReport` → `banking/build/reports/jacoco/test/html/`

Что заложили, чего в ТЗ не было — в `ASSUMPTIONS.md` (долг кредитки, close вклада, overdraft).

## Задание 2 — погода

Фичи: `weather-api-tests/src/test/resources/features/`  
Фикстуры (и stubs, и expected): `.../testdata/weather/`  
Код: client, hooks WireMock, steps, asserter — `weather-api-tests/src/test/java/ru/qa/weather/`

Live WeatherAPI **не** дергаем. Только локальный WireMock.

Позитив: Moscow, London, Tokyo, New York.  
Негатив (коды из docs): 1002, 2006, 1003, 1006.

## Прочее

| Файл / папка | Зачем |
|--------------|--------|
| `docs/ZAPUSK.md` | как запускать и где отчёты |
| `docs/PROMPTY.md` | список промптов (итерации) |
| `STACK.md` | версии либ (ориентир adv-361) |
| `ASSUMPTIONS.md` | допущения |
| `scripts/verify.sh` | один скрипт: тесты + JaCoCo + Allure |
Как гонять — см. `docs/ZAPUSK.md`.

