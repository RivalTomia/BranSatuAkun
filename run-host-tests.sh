#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
TOOLS="$HOME/workspace/tools/android-build"
export JAVA_HOME="$TOOLS/jdk"
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
"$JAVA_HOME/bin/javac" -encoding UTF-8 -cp "$TOOLS/sdk/platforms/android-34/android.jar" \
  -d "$OUT" \
  app/src/main/java/id/rifal/bransatuakun/Logic.java \
  app/src/main/java/id/rifal/bransatuakun/Backup.java \
  tests/HostTests.java
"$JAVA_HOME/bin/java" -cp "$OUT" HostTests
