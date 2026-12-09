#!/usr/bin/env bash
set -u

# Git Bash/MSYS не должен «исправлять» пути вида /apps/qa/target
export MSYS_NO_PATHCONV=1

NAME="qa-tests"

# Пересобираем образ с тестами, чтобы изменения кода попадали в контейнер
docker compose build tests || exit 1

docker compose up -d selenium-hub chrome firefox edge || exit 1

docker rm -f "$NAME" >/dev/null 2>&1
docker compose run --name "$NAME" tests
STATUS=$?

# забираем отчёты и скриншоты
rm -rf ./target
docker cp "$NAME:/apps/qa/target" ./target

docker rm -f "$NAME" >/dev/null 2>&1
docker compose down -v --remove-orphans

echo "Tests finished with exit code: $STATUS"
echo "Reports:     ./target/surefire-reports"
echo "Screenshots: ./target/screenshots"
exit $STATUS