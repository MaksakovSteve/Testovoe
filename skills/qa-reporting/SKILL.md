---
name: qa-reporting
description: >-
  Use when collecting test results, generating Allure/JaCoCo reports, writing
  acceptance or full-cycle summaries, packaging artifacts, or updating
  CI-friendly report outputs for the QA Java assignment. Triggers on Allure,
  JaCoCo, coverage, verify.sh, отчёт, сводка прогона, zip артефактов.
---

# QA Reporting (Allure + JaCoCo + сводки)

## Когда применять

- Нужен Allure HTML / results после BDD
- Нужно покрытие banking (JaCoCo)
- Пишешь `qa-full-cycle-report`, `test-run-summary`, acceptance checklist
- Пакуешь zip / экспортируешь виджеты в Project store
- Готовишь CI artifact без секретов WeatherAPI

## Жёсткие правила

1. Отчёты строятся из **локального** прогона (WireMock), не из live API.
2. В git/zip **не** класть `target/`, `.allure/`, сырые гигантские HTML-сайты целиком без нужды; в store — сжатые сводки + ключевые JSON/XML.
3. Сводка всегда содержит: команду, counts (pass/fail), пути к отчётам, время (Europe/Moscow).
4. Не подменять падение теста «зелёным» отчётом.

## One-shot прогон

```bash
cd qa-testovoe   # корень репозитория / распакованного zip
./scripts/verify.sh
```

Скрипт: `./gradlew test` → печать JaCoCo % → `allureReport`.

По модулям:

```bash
./gradlew :banking:test :banking:jacocoTestReport
# HTML: banking/build/reports/jacoco/test/html/index.html

./gradlew :weather-api-tests:test :weather-api-tests:allureReport
# results: weather-api-tests/build/allure-results
# HTML:    weather-api-tests/build/reports/allure-report/allureReport/index.html
```


## Что собрать в Project store

| Артефакт | Куда | Содержание |
|----------|------|------------|
| Allure widgets | `artifacts/allure/widgets/summary.json` (+ suites/behaviors) | passed/failed/total |
| JaCoCo | `artifacts/jacoco/{jacoco.xml,jacoco.csv,index.html}` | % instruction/line/branch |
| Сводка | `internal/test-run-summary.md` | машиночитаемо: команды + числа |
| Отчёт пользователю | `docs/qa-full-cycle-report.md` | RU: пирамида, DoD, риски |
| Zip исходников | `artifacts/qa-testovoe-java.zip` | без target/.git/.allure |

### Экспорт Allure (минимум)

```bash
ALLURE_SRC=weather-api-tests/build/reports/allure-report/allureReport
ALLURE_DST=artifacts/allure
mkdir -p "$ALLURE_DST/widgets" "$ALLURE_DST/data"
cp -f "$ALLURE_SRC/index.html" "$ALLURE_DST/" 2>/dev/null || true
cp -f "$ALLURE_SRC"/widgets/*.json "$ALLURE_DST/widgets/" 2>/dev/null || true
```

### Экспорт JaCoCo

```bash
JACOCO_SRC=banking/build/reports/jacoco/test/html
JACOCO_DST=artifacts/jacoco
mkdir -p "$JACOCO_DST"
cp -f banking/build/reports/jacoco/test/jacocoTestReport.xml "$JACOCO_DST/jacoco.xml" 2>/dev/null || true
cp -rf "$JACOCO_SRC"/* "$JACOCO_DST/" 2>/dev/null || true
```

### Парсинг покрытия

```bash
python3 - <<'PY'
import xml.etree.ElementTree as ET
root = ET.parse("banking/build/reports/jacoco/test/jacocoTestReport.xml").getroot()
for c in root.findall("counter"):
    m, cov = int(c.get("missed")), int(c.get("covered"))
    t = m + cov
    print(f"{c.get('type')}: {100*cov/t:.2f}% ({cov}/{t})")
PY
```


## Шаблон `internal/test-run-summary.md`

Фронтматтер агента (если пишет воркер):

```yaml
---
cursor:
  subagentId: "<worker-id>"
---
```

Обязательные секции: Commands · Pass counts · JaCoCo table · Allure paths/statistic · ссылка на user-facing отчёт.

## Allure содержание (ожидание)

- Сценарии Cucumber видны как тесты (plugin `AllureCucumber7Jvm`)
- Attachments: status, response-body; при fail — field-mismatches
- CI: upload `weather-api-tests/target/allure-results` (см. `.github/workflows/ci.yml`)
- Секрет API key **не нужен**

## Acceptance checklist (сверка с ТЗ)

Отмечай только после зелёного прогона:

- [ ] Банковская архитектура 4 продуктов + Open/Closed
- [ ] Unit-тесты банка
- [ ] WireMock only (нет live)
- [ ] ≥4 города + лог mismatch
- [ ] ≥4 API Errors
- [ ] Allure results/HTML
- [ ] (Опционально проекта) JaCoCo + full-cycle отчёт

## Анти-паттерны

- Коммитить скачанный Allure CLI (`.allure/`)
- Отчёт «успех» при красном surefire
- Класть в zip `target/`
- Требовать WeatherAPI key в CI

## Связанные артефакты

- Тесты: skill `qa-java-tests`
- Промпты: `docs/qa-prompt-iterations-ru.md` (итерация 5 = release gate)
- CI: `.github/workflows/ci.yml`
