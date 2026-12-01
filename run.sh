#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p bin
javac -encoding UTF-8 -cp "lib/*" -d bin src/*.java src/modelo/*.java src/modelo/historico/*.java src/ui/*.java
exec java -cp "bin:lib/*" InstagramAnalyzerMain "$@"
