#!/usr/bin/env bash

set -euo pipefail

TEST_NUMBER=2

echo "Resultado del Programa 7 (Test ${TEST_NUMBER})."
java -jar target/program-7a-1.0-SNAPSHOT.jar --test "${TEST_NUMBER}"
