# Тестовое QA

Java 17 · Gradle · два модуля под два задания.

| Задание | Модуль | Содержимое |
|---------|--------|------------|
| 1. Банковские продукты | [`banking`](banking) | OOP-модель карт/вклада, unit-тесты, JaCoCo |
| 2. WeatherAPI | [`weather-api-tests`](weather-api-tests) | Cucumber + WireMock + Rest Assured + Allure |

Документация:

- [Инструкция (что где)](docs/INSTRUKCIYA.md)
- [Как запускать](docs/ZAPUSK.md)
- [Промпты](docs/PROMPTY.md)
- [Стек](STACK.md) · [Допущения](ASSUMPTIONS.md)

```bash
./scripts/verify.sh
```

Требования: JDK 17+. Live WeatherAPI не используется.
