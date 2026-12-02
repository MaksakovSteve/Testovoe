# Стек (ориентир adv-361)

Сборка: **Gradle 8.12** (Kotlin DSL). Версии — в корневом `build.gradle.kts` (`extra`).

Используется в этом тестовом:

| Либа | Версия | Где |
|------|--------|-----|
| JUnit | 6.1.0 | banking, weather |
| AssertJ | 3.27.7 | banking, weather |
| Stebz | 1.13 | banking (AAA + allure) |
| Allure | 2.34.0 | оба модуля |
| AspectJ weaver | 1.9.25.1 | surefire javaagent |
| Lombok | 1.18.42 | banking (provided) |
| Datafaker | 2.4.3 | banking tests |
| REST Assured | 6.0.0 | weather |
| Jackson 2 | 2.22.2 | weather |
| json-path | 3.0.0 | weather |
| json-unit | 5.1.1 | weather |
| Awaitility | 4.3.0 | weather |
| SLF4J | 2.0.18 | оба |
| Cucumber | 7.22.1 | weather (ТЗ: BDD) |
| WireMock | 3.10.0 | weather (ТЗ: stubs) |

Есть в BOM курса, но в это задание не тянем (нет БД/UI/брокера):

PostgreSQL 42.7.5, HikariCP 7.0.2, Kafka clients 4.3.0, Playwright 1.60.0, Jackson 3 3.1.3, Selenide, Spring.
