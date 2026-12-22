#!/usr/bin/env bash
set -euo pipefail
mkdir -p reports
case "$1" in
  sast)
    docker run --rm -v "$PWD/src/main:/src:ro" -w /src semgrep/semgrep:1.160.0 \
      semgrep scan --config p/java --metrics=off --error --strict --json . > reports/semgrep.json
    ;;
  sca)
    mvn -B -ntp org.cyclonedx:cyclonedx-maven-plugin:2.9.1:makeBom \
      -DincludeTestScope=true -DoutputFormat=json
    cp target/bom.json reports/
    docker run --rm -v "$PWD/target:/scan:ro" aquasec/trivy:0.70.0 \
      sbom --no-progress --severity HIGH,CRITICAL --exit-code 1 \
      --format json /scan/bom.json > reports/trivy.json
    ;;
  secrets)
    docker run --rm -v "$PWD/.git:/repo/.git:ro" -w /repo \
      -e GIT_CONFIG_COUNT=1 -e GIT_CONFIG_KEY_0=safe.directory -e GIT_CONFIG_VALUE_0=/repo \
      zricethezav/gitleaks:v8.30.0 git --redact=100 --no-banner --log-opts="--all" . \
      2>&1 | tee reports/gitleaks.txt
    ;;
  *) exit 2 ;;
esac
