#!/usr/bin/env bash
# One command for the live demo: start SonarQube, build, test, analyse, and let
# the quality gate decide the exit code.
#
#   ./scripts/run-local-demo.sh
#
# Exit code 0 = quality gate passed, non-zero = quality gate failed (which is
# exactly what would block the pull request in CI).
set -euo pipefail

cd "$(dirname "$0")/.."

export SONAR_HOST_URL="${SONAR_HOST_URL:-http://localhost:9000}"

echo "==> Starting SonarQube"
docker compose up -d

./scripts/wait-for-sonarqube.sh

echo "==> Provisioning analysis token"
SONAR_TOKEN="$(./scripts/provision-token.sh)"
export SONAR_TOKEN

echo "==> Configuring the quality gate"
./scripts/setup-quality-gate.sh

echo "==> Building, testing and analysing"
set +e
./mvnw -B verify sonar:sonar \
  -Dsonar.host.url="${SONAR_HOST_URL}" \
  -Dsonar.token="${SONAR_TOKEN}" \
  -Dsonar.qualitygate.wait=true
gate_status=$?
set -e

echo
if [ "$gate_status" -eq 0 ]; then
  echo "QUALITY GATE PASSED - this branch would be allowed to merge."
else
  echo "QUALITY GATE FAILED - CI would mark the pull request red and block the merge."
fi
echo "Full report: ${SONAR_HOST_URL}/dashboard?id=campus-event-booking"
exit "$gate_status"
