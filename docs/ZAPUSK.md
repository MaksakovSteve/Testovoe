# Как запускать

Нужны **JDK 17+** и интернет только на первую закачку зависимостей Gradle.  
API-ключ WeatherAPI **не нужен**.

## Из корня репозитория

```bash
# всё сразу: оба модуля + краткая сводка JaCoCo + Allure HTML
./scripts/verify.sh

# только тесты
./gradlew test

# задание 1
./gradlew :banking:test
./gradlew :banking:jacocoTestReport

# задание 2
./gradlew :weather-api-tests:test
./gradlew :weather-api-tests:allureReport
```

На Windows: `gradlew.bat` вместо `./gradlew`.

## Куда смотреть отчёты

| Что | Путь |
|-----|------|
| JaCoCo (банк) | `banking/build/reports/jacoco/test/html/index.html` |
| Allure results | `weather-api-tests/build/allure-results` |
| Allure HTML | `weather-api-tests/build/reports/allure-report/allureReport/index.html` |
| Surefire/Gradle XML | `*/build/test-results/test/` |

## Если что-то не взлетело

1. `chmod +x gradlew scripts/verify.sh` (Linux/macOS).
2. Java: `java -version` — 17 или новее.
3. Чистая пересборка: `./gradlew clean test`.
4. Прокси/фаервол — зависимости с Maven Central.

## Модуль ↔ задание

См. `docs/INSTRUKCIYA.md`.
