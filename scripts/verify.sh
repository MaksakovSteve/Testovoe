#!/usr/bin/env bash
# One-shot local verify: full tests + banking JaCoCo + weather Allure HTML.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

echo "==> ./gradlew test"
./gradlew test

echo
echo "==> JaCoCo report (banking)"
./gradlew :banking:jacocoTestReport

python3 - <<'PY'
from pathlib import Path
import xml.etree.ElementTree as ET
xml = Path("banking/build/reports/jacoco/test/jacocoTestReport.xml")
root = ET.parse(xml).getroot()
print("JaCoCo banking coverage:")
for c in root.findall("counter"):
    missed = int(c.get("missed"))
    covered = int(c.get("covered"))
    total = missed + covered
    pct = 100.0 * covered / total if total else 0.0
    print(f"  {c.get('type')}: {pct:.2f}% ({covered}/{total})")
print(f"  HTML: banking/build/reports/jacoco/test/html/index.html")
PY

echo
echo "==> Allure HTML (weather-api-tests)"
./gradlew :weather-api-tests:allureReport

echo
echo "Summary"
echo "  JaCoCo HTML:    $ROOT/banking/build/reports/jacoco/test/html/index.html"
echo "  Allure HTML:    $ROOT/weather-api-tests/build/reports/allure-report/allureReport/index.html"
echo "  Allure results: $ROOT/weather-api-tests/build/allure-results"
echo "DONE"
