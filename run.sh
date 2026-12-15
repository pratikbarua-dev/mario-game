#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
mkdir -p out
javac -d out $(find src -name "*.java")
exec java -cp out com.mario.Main
