#!/usr/bin/env bash
# Usage: ./run.sh [day]
# Compiles, downloads the day's input if needed, scaffolds the day if needed, and runs it.
set -euo pipefail
cd "$(dirname "$0")"

mvn -q -DskipTests compile
exec java -cp target/classes aoc.Main "$@"
