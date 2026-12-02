---
name: qa-java-dev-weather
description: >-
  Use when implementing WeatherAPI test automation infrastructure in Java:
  WireMock lifecycle/stubs, Rest Assured client bound to WireMock only,
  Cucumber features/steps, fixture layout, subset response comparison.
  Triggers on WireMock, Cucumber, current weather, API Errors, stubs, fixtures.
---

# QA Java Dev — Weather / WireMock / BDD

## Когда применять

- Поднимаешь `weather-api-tests` с нуля или расширяешь stubs/client/steps
- Добавляешь город или API Error
- Чинишь drift фикстур / matching WireMock

Тест-правила и антифлак — также `qa-java-tests`.  
Allure/сводки — `qa-reporting`.

## Жёсткие правила

1. HTTP **только** на WireMock `baseUrl` (dynamicPort). Никогда `api.weatherapi.com` в обязательном path.
2. Ключ в stubs — тестовая константа (`test-api-key`), не секрет из env.
3. Один JSON fixture = stub body **и** expected (нет двух разъезжающихся копий).
4. Unmatched request → явный 404/fail-fast stub, не live fallback.
5. Нет `Thread.sleep`.

## Скелет модуля

```
weather-api-tests/
  src/test/java/ru/qa/weather/
    runner/CucumberTest.java
    hooks/WireMockHooks.java          # @BeforeAll/@AfterAll
    client/WeatherApiClient.java      # Rest Assured → baseUrl
    assertion/WeatherResponseAsserter.java
    steps/WeatherSteps.java
    config/TestConfig.java            # City / ApiError enums
    support/FixtureLoader.java
    support/WireMockStubRegistrar.java
  src/test/resources/
    features/*.feature
    testdata/weather/positive/{city}.json
    testdata/weather/errors/{code}_*.json
    allure.properties
```

## Контракт stubs (минимум)

**Позитив:** `GET /v1/current.json?key=test-api-key&q={City}` → 200 + fixture.

**Негатив (docs error-codes):**

| Code | HTTP | Смысл |
|------|------|-------|
| 1002 | 401 | key not provided |
| 2006 | 401 | invalid key |
| 1003 | 400 | q not provided |
| 1006 | 400 | location not found |

## Сравнение ответа

- Политика: **subset**
- Mismatch → log каждого поля + Allure attachment + AssertionError

## Чеклист реализации

- [ ] WireMock start/stop на suite
- [ ] Client без hardcode live host
- [ ] ≥4 positive + ≥4 negative scenarios
- [ ] AllureCucumber7Jvm в plugins
- [ ] Enum/config для городов и ошибок (не magic strings в steps)

## Анти-паттерны

- Отдельный `expected-moscow.json` и другой `stub-moscow.json` без связи
- Soft-assert без падения
- Фиксированный порт 8080 без причины
- Реальный API key в репозитории

## Связь

- Тесты: `qa-java-tests`
- Отчёты: `qa-reporting`
- Заметка: `internal/weather-api-automation.md`
