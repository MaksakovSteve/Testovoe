---
name: qa-java-dev-monorepo
description: >-
  Use when scaffolding or changing the Java Gradle multi-module layout for the
  QA assignment: settings.gradle.kts, banking + weather-api-tests modules,
  Java 17, JaCoCo/Allure, verify.sh, README, .gitignore, CI, skills folder.
  Triggers on Gradle monorepo, build.gradle, scaffold, структура проекта.
---

# QA Java Dev — Gradle monorepo / каркас

## Когда применять

- Создаёшь проект с нуля (корень репозитория `qa-testovoe`)
- Правишь `settings.gradle.kts` / `build.gradle.kts`, CI, `scripts/verify.sh`
- Пакуешь zip исходников без `build/` / `.gradle/`

Домен → `qa-java-dev-banking` / `qa-java-dev-weather`.  
Тесты → `qa-java-tests`. Отчёты → `qa-reporting`.

## Жёсткие правила

1. Java release 17, encoding UTF-8.
2. Два модуля: `banking`, `weather-api-tests`.
3. `.gitignore`: `build/`, `.gradle/`, `target/`, `.allure/`, `allure-results/`.
4. Skills в `skills/<name>/SKILL.md`.
5. Zip: без `.git`, `build`, `.gradle`, `.allure`.

## Каркас

```
qa-testovoe/
  settings.gradle.kts
  build.gradle.kts
  gradlew / gradle/
  README.md
  STACK.md
  scripts/verify.sh
  .github/workflows/ci.yml
  skills/...
  banking/build.gradle.kts
  weather-api-tests/build.gradle.kts
```

## Команды

```bash
./gradlew test
./gradlew :banking:jacocoTestReport
./gradlew :weather-api-tests:allureReport
./scripts/verify.sh
```

## Анти-паттерны

- Один модуль «всё в одном»
- Коммит `.allure/` / `build/`
- Live WeatherAPI в обязательных тестах
